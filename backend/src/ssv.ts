import { createVerify } from "node:crypto";

const KEYS_URL = "https://www.gstatic.com/admob/reward/verifier-keys.json";
const KEYS_MAX_AGE_MS = 24 * 60 * 60 * 1000;

let cache: { keys: Map<string, string>; loadedAt: number } | undefined;

async function publicKey(keyId: string): Promise<string | undefined> {
  if (!cache || Date.now() - cache.loadedAt > KEYS_MAX_AGE_MS) {
    const response = await fetch(KEYS_URL);
    if (!response.ok) throw new Error(`AdMob key server returned HTTP ${response.status}`);
    const body = (await response.json()) as { keys: { keyId: number; pem: string }[] };
    cache = { keys: new Map(body.keys.map((key) => [String(key.keyId), key.pem])), loadedAt: Date.now() };
  }
  return cache.keys.get(keyId);
}

/**
 * Verifies an AdMob server-side verification callback. The signed content is the raw query string
 * up to `&signature=`; `signature` and `key_id` are always the last two parameters.
 */
export async function verifySsvQuery(
  rawQuery: string,
  findKey: (keyId: string) => Promise<string | undefined> = publicKey,
): Promise<URLSearchParams | null> {
  const end = rawQuery.indexOf("&signature=");
  if (end < 0) return null;
  const params = new URLSearchParams(rawQuery);
  const key = await findKey(params.get("key_id") ?? "");
  if (!key) return null;
  // AdMob signs the decoded content (its reference verifier uses URI.getQuery()).
  let content: string;
  try {
    content = decodeURIComponent(rawQuery.slice(0, end));
  } catch {
    return null;
  }
  const valid = createVerify("SHA256")
    .update(content)
    .verify(key, Buffer.from(params.get("signature") ?? "", "base64url"));
  // Only what was signed may be used by the caller.
  return valid ? new URLSearchParams(rawQuery.slice(0, end)) : null;
}
