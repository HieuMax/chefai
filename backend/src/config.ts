const int = (name: string, fallback: number): number => {
  const raw = process.env[name];
  if (!raw) return fallback;
  const value = Number(raw);
  if (!Number.isInteger(value) || value < 0) throw new Error(`${name} must be a non-negative integer`);
  return value;
};

/**
 * Demo mode accepts dev identities, test-store purchases and client-confirmed ad rewards, so the
 * whole app can be shown without cloud accounts. It must never run in production.
 */
const demoMode = process.env.DEMO_MODE === "true";
if (demoMode && process.env.NODE_ENV === "production") {
  throw new Error("DEMO_MODE must not be enabled in production");
}

export const config = {
  demoMode,
  port: int("PORT", 8080),
  firebaseProjectId: process.env.FIREBASE_PROJECT_ID || undefined,
  packageName: process.env.ANDROID_PACKAGE_NAME || "com.chefai.cooking",
  freeDailyCredits: int("FREE_DAILY_CREDITS", 5),
  premiumDailyCredits: int("PREMIUM_DAILY_CREDITS", 100),
  rewardCredits: int("REWARD_CREDITS", 2),
  maxRewardsPerDay: int("MAX_REWARDS_PER_DAY", 3),
  productIds: ["chefai_premium_monthly", "chefai_premium_yearly"] as readonly string[],
};
