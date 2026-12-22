import { applicationDefault, getApps, initializeApp } from "firebase-admin/app";
import type { App } from "firebase-admin/app";
import { config } from "./config.ts";

/** True with a service account, or on Cloud Run where credentials are ambient. */
export const hasServerCredentials = Boolean(process.env.GOOGLE_APPLICATION_CREDENTIALS || process.env.K_SERVICE);

/** Verifying ID tokens needs only the project id; Firestore also needs server credentials. */
export function firebaseApp(): App | null {
  const existing = getApps()[0];
  if (existing) return existing;
  if (!config.firebaseProjectId) return null;
  return initializeApp({
    projectId: config.firebaseProjectId,
    ...(hasServerCredentials ? { credential: applicationDefault() } : {}),
  });
}
