import express from "express";
import type { NextFunction, Request, Response } from "express";
import { z } from "zod";
import { createRewardClaim, getRewardClaim, getUsage, grantRewardClaim, withAiCredit } from "./accounts.ts";
import { aiName, answerCook, generateRecipe, recognizeIngredients } from "./ai/chef.ts";
import { chatRequest, generateRequest } from "./ai/schemas.ts";
import { authenticate } from "./auth.ts";
import { config } from "./config.ts";
import { ApiError } from "./errors.ts";
import { verifyPurchase } from "./purchases.ts";
import { verifySsvQuery } from "./ssv.ts";
import { storeName } from "./store.ts";

const app = express();
app.disable("x-powered-by");

app.get("/health", (_req, res) => {
  res.json({ status: "ok", ai: aiName, store: storeName, demoMode: config.demoMode });
});

/** Called by AdMob, not by the app: authenticated by its signature instead of a user token. */
app.get("/api/v1/rewards/ssv", async (req, res) => {
  const signed = await verifySsvQuery(req.originalUrl.split("?")[1] ?? "");
  if (!signed) throw new ApiError(403, "UNAUTHORIZED", "Invalid signature");
  const uid = signed.get("user_id");
  const claimId = signed.get("custom_data");
  // AdMob's console sends a signed test call without user data; it only needs a 200.
  if (uid && claimId) await grantRewardClaim(uid, claimId);
  res.sendStatus(200);
});

const api = express.Router();
api.use(authenticate);
api.use(express.json({ limit: "200kb" }));
const uidOf = (res: Response): string => res.locals.uid as string;

api.get("/usage", async (_req, res) => {
  res.json(await getUsage(uidOf(res)));
});

api.post("/recipes/generate", async (req, res) => {
  const body = generateRequest.parse(req.body);
  const { result, usage } = await withAiCredit(uidOf(res), () => generateRecipe(body));
  res.json({ recipe: result, usage });
});

api.post(
  "/ingredients/recognize",
  express.raw({ type: ["image/jpeg", "image/png"], limit: "4mb" }),
  async (req, res) => {
    const mediaType = req.is(["image/jpeg", "image/png"]);
    if (!mediaType || !Buffer.isBuffer(req.body) || req.body.length === 0) {
      throw new ApiError(400, "INVALID_INPUT", "Send a JPEG or PNG image");
    }
    const image = { mediaType: mediaType as "image/jpeg" | "image/png", base64: req.body.toString("base64") };
    const { result, usage } = await withAiCredit(uidOf(res), () => recognizeIngredients(image));
    res.json({ ingredients: result.ingredients, usage });
  },
);

api.post("/cooking-assistant/messages", async (req, res) => {
  const body = chatRequest.parse(req.body);
  const { result, usage } = await withAiCredit(uidOf(res), () => answerCook(body));
  res.json({ ...result, usage });
});

api.post("/subscriptions/verify", async (req, res) => {
  const { purchaseToken } = z.object({ purchaseToken: z.string().min(1).max(2000) }).parse(req.body);
  res.json(await verifyPurchase(uidOf(res), purchaseToken));
});

api.post("/rewards/claims", async (_req, res) => {
  const uid = uidOf(res);
  res.status(201).json({ claimId: await createRewardClaim(uid), userId: uid });
});

/** The app polls this after an ad. Outside demo mode only the AdMob callback can grant the reward. */
api.get("/rewards/claims/:id", async (req, res) => {
  if (config.demoMode) await grantRewardClaim(uidOf(res), req.params.id);
  res.json(await getRewardClaim(uidOf(res), req.params.id));
});

app.use("/api/v1", api);

app.use((error: unknown, _req: Request, res: Response, _next: NextFunction) => {
  if (error instanceof ApiError) {
    res.status(error.status).json({ error: { code: error.code, message: error.message } });
    return;
  }
  // body-parser marks its own errors (malformed JSON, too large) with a 4xx status.
  const status = error instanceof z.ZodError ? 400 : (error as { status?: number }).status;
  if (status && status >= 400 && status < 500) {
    res.status(status).json({ error: { code: "INVALID_INPUT", message: "Invalid request" } });
    return;
  }
  console.error(error);
  res.status(500).json({ error: { code: "INTERNAL_ERROR", message: "Something went wrong" } });
});

app.listen(config.port, (error) => {
  // Express reports a failed start (e.g. the port is in use) here instead of throwing.
  if (error) throw error;
  console.log(`ChefAI backend on :${config.port} (ai: ${aiName}, store: ${storeName}, demo mode: ${config.demoMode})`);
});
