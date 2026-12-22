import { z } from "zod";

/** Requests: limits keep prompts small and bound the cost of one credit. */
export const generateRequest = z.object({
  ingredients: z.array(z.string().trim().min(1).max(60)).min(1).max(20),
  diets: z.array(z.string().max(30)).max(5).default([]),
  cuisine: z.string().trim().max(40).nullish(),
  mealType: z.string().trim().max(40).nullish(),
  maxMinutes: z.number().int().min(5).max(240).nullish(),
  difficulty: z.enum(["easy", "medium", "hard"]).nullish(),
  servings: z.number().int().min(1).max(12).default(2),
  instructions: z.string().trim().max(300).nullish(),
});
export type GenerateRequest = z.infer<typeof generateRequest>;

export const chatRequest = z.object({
  messages: z
    .array(z.object({ role: z.enum(["user", "assistant"]), text: z.string().trim().min(1).max(2000) }))
    .min(1)
    .max(12)
    .refine((messages) => messages.at(-1)?.role === "user", "The last message must be from the user"),
  recipe: z
    .object({
      title: z.string().max(200),
      ingredients: z.array(z.string().max(200)).max(40),
      steps: z.array(z.string().max(2000)).max(60),
      currentStep: z.number().int().min(1).nullish(),
    })
    .nullish(),
});
export type ChatRequest = z.infer<typeof chatRequest>;

/** Model output: enforced by the provider's structured output and validated again on arrival. */
export const recipeOutput = z.object({
  isCookable: z.boolean().describe("False when the ingredients are not food or no safe recipe is possible"),
  title: z.string(),
  description: z.string().describe("One appetising sentence"),
  minutes: z.number().int().describe("Total time in minutes"),
  servings: z.number().int(),
  difficulty: z.enum(["easy", "medium", "hard"]),
  ingredients: z.array(z.object({ name: z.string(), quantity: z.string().describe("Amount with unit, e.g. 200 g") })),
  steps: z.array(z.string()).describe("Ordered steps, without numbering"),
});
export type RecipeOutput = z.infer<typeof recipeOutput>;

export const recognitionOutput = z.object({
  ingredients: z.array(z.object({ name: z.string(), confident: z.boolean() })),
});
export type RecognitionOutput = z.infer<typeof recognitionOutput>;

export const chatOutput = z.object({
  reply: z.string().describe("Plain text, no Markdown"),
  suggestions: z.array(z.string()).describe("Two or three short follow-up questions the user could ask"),
});
export type ChatOutput = z.infer<typeof chatOutput>;
