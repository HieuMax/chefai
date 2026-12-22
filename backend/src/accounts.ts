import { randomUUID } from "node:crypto";
import { config } from "./config.ts";
import { ApiError } from "./errors.ts";
import { store } from "./store.ts";

export interface Subscription {
  productId: string;
  expiresAt: number;
  autoRenewing: boolean;
}

/** One document per user: the single source of truth for entitlement, AI credits and ad rewards. */
interface Account {
  /** UTC day the counters below belong to; they reset when the day changes. */
  day: string;
  used: number;
  bonus: number;
  rewards: number;
  subscription: Subscription | null;
  claims: Record<string, "PENDING" | "GRANTED">;
}

export interface UsageStatus {
  tier: "FREE" | "PREMIUM";
  used: number;
  limit: number;
  remaining: number;
  resetAt: number;
  subscription: Subscription | null;
  reward: { credits: number; remainingToday: number };
}

const DAY_MS = 86_400_000;
const today = (now: number) => new Date(now).toISOString().slice(0, 10);
const path = (uid: string) => `ai_accounts/${uid}`;

/** Applies the daily reset and subscription expiry, so callers always see the current state. */
function current(account: Account | null, now: number): Account {
  const day = today(now);
  const subscription = account?.subscription && account.subscription.expiresAt > now ? account.subscription : null;
  if (!account || account.day !== day) {
    return { day, used: 0, bonus: 0, rewards: 0, subscription, claims: {} };
  }
  return { ...account, subscription };
}

function statusOf(account: Account, now: number): UsageStatus {
  const premium = account.subscription !== null;
  const limit = (premium ? config.premiumDailyCredits : config.freeDailyCredits) + account.bonus;
  return {
    tier: premium ? "PREMIUM" : "FREE",
    used: account.used,
    limit,
    remaining: Math.max(0, limit - account.used),
    resetAt: (Math.floor(now / DAY_MS) + 1) * DAY_MS,
    subscription: account.subscription,
    // Rewarded ads support the Free tier only (F16 §3.4).
    reward: {
      credits: config.rewardCredits,
      remainingToday: premium ? 0 : Math.max(0, config.maxRewardsPerDay - account.rewards),
    },
  };
}

function updateAccount<R>(uid: string, change: (account: Account, now: number) => R): Promise<R> {
  const now = Date.now();
  return store.update<Account, R>(path(uid), (stored) => {
    const next = current(stored, now);
    const result = change(next, now);
    return { next, result };
  });
}

export const getUsage = (uid: string): Promise<UsageStatus> => updateAccount(uid, statusOf);

/**
 * Runs one AI operation for one credit. The credit is reserved before the provider is called, so
 * parallel requests cannot exceed the limit, and returned when the operation fails.
 */
export async function withAiCredit<T>(uid: string, operation: () => Promise<T>): Promise<{ result: T; usage: UsageStatus }> {
  const reserved = await updateAccount(uid, (account, now) => {
    const status = statusOf(account, now);
    if (status.remaining === 0) {
      throw status.tier === "PREMIUM"
        ? new ApiError(429, "FAIR_USE_LIMITED", "Daily fair-use limit reached")
        : new ApiError(429, "QUOTA_EXHAUSTED", "No AI credits left today");
    }
    account.used += 1;
    return { day: account.day, usage: statusOf(account, now) };
  });
  try {
    return { result: await operation(), usage: reserved.usage };
  } catch (error) {
    await updateAccount(uid, (account) => {
      if (account.day === reserved.day && account.used > 0) account.used -= 1;
    });
    throw error;
  }
}

export const setSubscription = (uid: string, subscription: Subscription): Promise<UsageStatus> =>
  updateAccount(uid, (account, now) => {
    account.subscription = subscription;
    return statusOf(current(account, now), now);
  });

/** Opened before the ad is shown; its id travels through AdMob as SSV custom data. */
export const createRewardClaim = (uid: string): Promise<string> => {
  const claimId = randomUUID();
  return updateAccount(uid, (account, now) => {
    if (statusOf(account, now).reward.remainingToday === 0) {
      throw new ApiError(409, "REWARD_LIMIT_REACHED", "No ad rewards left today");
    }
    account.claims[claimId] = "PENDING";
    return claimId;
  });
};

/** Idempotent: a claim adds credits once, however often AdMob or the app repeats the call. */
export const grantRewardClaim = (uid: string, claimId: string): Promise<void> =>
  updateAccount(uid, (account) => {
    const claim = account.claims[claimId];
    if (!claim) throw new ApiError(404, "NOT_FOUND", "Unknown reward claim");
    if (claim === "GRANTED") return;
    // Several claims may be opened in parallel, so the limit is enforced again here.
    if (account.rewards >= config.maxRewardsPerDay) {
      throw new ApiError(409, "REWARD_LIMIT_REACHED", "No ad rewards left today");
    }
    account.claims[claimId] = "GRANTED";
    account.rewards += 1;
    account.bonus += config.rewardCredits;
  });

export const getRewardClaim = (uid: string, claimId: string) =>
  updateAccount(uid, (account, now) => {
    const status = account.claims[claimId];
    if (!status) throw new ApiError(404, "NOT_FOUND", "Unknown reward claim");
    return { status, usage: statusOf(account, now) };
  });
