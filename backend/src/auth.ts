import type { NextFunction, Request, Response } from "express";
import { getAuth } from "firebase-admin/auth";
import { config } from "./config.ts";
import { ApiError } from "./errors.ts";
import { firebaseApp } from "./firebase.ts";

const DEV_TOKEN = /^dev:([A-Za-z0-9-]{8,64})$/;

/** Sets `res.locals.uid` from a verified Firebase ID token; a uid sent by the client is never trusted. */
export async function authenticate(req: Request, res: Response, next: NextFunction): Promise<void> {
  const token = /^Bearer (.+)$/.exec(req.headers.authorization ?? "")?.[1];
  if (!token) throw new ApiError(401, "UNAUTHORIZED", "Missing bearer token");

  const devId = config.demoMode ? DEV_TOKEN.exec(token)?.[1] : undefined;
  res.locals.uid = devId ? `dev-${devId}` : await verifyFirebaseToken(token);
  next();
}

async function verifyFirebaseToken(token: string): Promise<string> {
  const app = firebaseApp();
  if (!app) throw new ApiError(401, "UNAUTHORIZED", "Firebase is not configured on the server");
  try {
    return (await getAuth(app).verifyIdToken(token)).uid;
  } catch {
    throw new ApiError(401, "UNAUTHORIZED", "Invalid or expired token");
  }
}
