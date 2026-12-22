import type { ChatOutput, GenerateRequest, RecipeOutput, RecognitionOutput } from "./schemas.ts";

/** Canned answers for demos without an AI key or a network connection. Labelled as samples in the app. */
export function sampleRecipe(request: GenerateRequest): RecipeOutput {
  const [main = "Vegetable", ...others] = request.ingredients.map((name) => name[0]!.toUpperCase() + name.slice(1));
  const minutes = Math.min(request.maxMinutes ?? 25, 25);
  return {
    isCookable: true,
    title: `One-Pan ${main}${others[0] ? ` with ${others[0]}` : ""}`,
    description: "Sample recipe: a quick one-pan dish built from the ingredients you have.",
    minutes,
    servings: request.servings,
    difficulty: request.difficulty ?? "easy",
    ingredients: [
      ...[main, ...others].map((name) => ({ name, quantity: `${100 * request.servings} g` })),
      { name: "Olive oil", quantity: "1 tbsp" },
      { name: "Salt and pepper", quantity: "to taste" },
    ],
    steps: [
      `Wash and prepare the ${[main, ...others].join(", ").toLowerCase()}, then cut everything into even pieces.`,
      "Heat the olive oil in a wide pan over medium heat.",
      `Add the ${main.toLowerCase()} first and cook until it is done all the way through, stirring now and then.`,
      "Add the remaining ingredients and cook until tender.",
      "Season with salt and pepper, taste, and serve hot.",
    ],
  };
}

export const sampleRecognition = (): RecognitionOutput => ({
  ingredients: [
    { name: "tomato", confident: true },
    { name: "egg", confident: true },
    { name: "onion", confident: true },
    { name: "basil", confident: false },
  ],
});

export const sampleChat = (recipeTitle: string | undefined): ChatOutput => ({
  reply:
    `Sample answer${recipeTitle ? ` about ${recipeTitle}` : ""}: keep the heat at medium, taste as you go, and add ` +
    "salt in small amounts. Connect an AI key on the server to get real answers.",
  suggestions: ["What can I use instead of olive oil?", "How do I store leftovers?"],
});
