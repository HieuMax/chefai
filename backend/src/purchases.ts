import { createHash } from "node:crypto";
import { GoogleAuth } from "google-auth-library";
import { setSubscription } from "./accounts.ts";
import type { Subscription, UsageStatus } from "./accounts.ts";
import { config } from "./config.ts";
import { ApiError } from "./errors.ts";
import { store } from "./store.ts";

const ENTITLED_STATES = [
  "SUBSCRIPTION_STATE_ACTIVE",
  "SUBSCRIPTION_STATE_IN_GRACE_PERIOD",
  // Cancelled only stops renewal: access continues until expiryTime.
  "SUBSCRIPTION_STATE_CANCELED",
];

/** Verifies a purchase and makes it the user's entitlement. Safe to repeat with the same token. */
export async function verifyPurchase(uid: string, purchaseToken: string): Promise<UsageStatus> {
  const subscription =
    config.demoMode && purchaseToken.startsWith("test-store:")
      ? testStoreSubscription(purchaseToken)
      : await playSubscription(purchaseToken);

  // The token is a credential, so only its hash is stored. The first account to present it owns it.
  const hash = createHash("sha256").update(purchaseToken).digest("hex");
  await store.update<{ uid: string }, void>(`purchases/${hash}`, (current) => {
    if (current && current.uid !== uid) {
      throw new ApiError(409, "PURCHASE_OWNED_BY_OTHER_ACCOUNT", "This subscription belongs to another ChefAI account");
    }
    return { next: { uid }, result: undefined };
  });
  return setSubscription(uid, subscription);
}

interface PlaySubscription {
  subscriptionState?: string;
  lineItems?: { productId?: string; expiryTime?: string; autoRenewingPlan?: { autoRenewEnabled?: boolean } }[];
}

let playAuth: GoogleAuth | undefined;

/** Google Play Developer API, purchases.subscriptionsv2.get. */
async function playSubscription(token: string): Promise<Subscription> {
  playAuth ??= new GoogleAuth({ scopes: "https://www.googleapis.com/auth/androidpublisher" });
  const client = await playAuth.getClient();
  const url =
    `https://androidpublisher.googleapis.com/androidpublisher/v3/applications/${config.packageName}` +
    `/purchases/subscriptionsv2/tokens/${encodeURIComponent(token)}`;
  const response = await client.request<PlaySubscription>({ url, validateStatus: () => true });
  if (response.status === 400 || response.status === 404 || response.status === 410) {
    throw new ApiError(422, "PURCHASE_INVALID", "Google Play does not recognise this purchase");
  }
  if (response.status !== 200) throw new Error(`Google Play verification failed with HTTP ${response.status}`);

  const item = response.data.lineItems?.find((line) => config.productIds.includes(line.productId ?? ""));
  const expiresAt = Date.parse(item?.expiryTime ?? "");
  const entitled = ENTITLED_STATES.includes(response.data.subscriptionState ?? "");
  if (!item?.productId || !entitled || !(expiresAt > Date.now())) {
    throw new ApiError(422, "PURCHASE_INVALID", "This subscription is not active");
  }
  return { productId: item.productId, expiresAt, autoRenewing: item.autoRenewingPlan?.autoRenewEnabled ?? false };
}

/** Demo tokens look like `test-store:<productId>:<purchase time>:<random>`. */
function testStoreSubscription(token: string): Subscription {
  const [, productId = "", purchasedAt = ""] = token.split(":");
  const days = productId.endsWith("yearly") ? 365 : 30;
  const expiresAt = Number(purchasedAt) + days * 86_400_000;
  if (!config.productIds.includes(productId) || !(expiresAt > Date.now())) {
    throw new ApiError(422, "PURCHASE_INVALID", "This test purchase is not active");
  }
  return { productId, expiresAt, autoRenewing: true };
}
