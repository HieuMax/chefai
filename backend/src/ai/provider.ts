import Anthropic from "@anthropic-ai/sdk";
import { zodOutputFormat } from "@anthropic-ai/sdk/helpers/zod";
import { z } from "zod";

export interface StructuredPrompt<S extends z.ZodType> {
  system: string;
  prompt: string;
  image?: { mediaType: "image/jpeg" | "image/png"; base64: string };
  schema: S;
}

/** One structured-output call. Swapping the model vendor only means adding another implementation. */
export interface AiProvider {
  readonly name: string;
  generate<S extends z.ZodType>(request: StructuredPrompt<S>): Promise<z.infer<S>>;
}

const TIMEOUT_MS = 50_000;

export class ClaudeProvider implements AiProvider {
  readonly name: string;
  private readonly model: string;
  private readonly client = new Anthropic({ timeout: TIMEOUT_MS, maxRetries: 0 });

  constructor(model = "claude-opus-5-6") {
    this.model = model;
    this.name = `claude (${model})`;
  }

  async generate<S extends z.ZodType>({ system, prompt, image, schema }: StructuredPrompt<S>): Promise<z.infer<S>> {
    const response = await this.client.messages.parse({
      model: this.model,
      max_tokens: 16_000,
      system,
      messages: [
        {
          role: "user",
          content: [
            ...(image
              ? [
                  {
                    type: "image" as const,
                    source: { type: "base64" as const, media_type: image.mediaType, data: image.base64 },
                  },
                ]
              : []),
            { type: "text" as const, text: prompt },
          ],
        },
      ],
      // Low effort: these are short, interactive requests where waiting costs more than depth gains.
      output_config: { effort: "low", format: zodOutputFormat(schema) },
    });
    if (response.stop_reason !== "end_turn") throw new Error(`Claude stopped with ${response.stop_reason}`);
    return schema.parse(response.parsed_output);
  }
}

interface Interaction {
  status?: string;
  steps?: { type: string; content?: { type: string; text?: string }[] }[];
}

/** Gemini Interactions API over REST. Flash-Lite answers in seconds; larger models took over 30 s in tests. */
export class GeminiProvider implements AiProvider {
  readonly name: string;
  private readonly apiKey: string;
  private readonly model: string;

  constructor(apiKey: string, model = "gemini-3.5-flash-lite") {
    this.apiKey = apiKey;
    this.model = model;
    this.name = `gemini (${model})`;
  }

  async generate<S extends z.ZodType>({ system, prompt, image, schema }: StructuredPrompt<S>): Promise<z.infer<S>> {
    const { $schema: _, ...jsonSchema } = z.toJSONSchema(schema);
    const response = await fetch("https://generativelanguage.googleapis.com/v1beta/interactions", {
      method: "POST",
      headers: {
        "x-goog-api-key": this.apiKey,
        "Content-Type": "application/json",
        "Api-Revision": "2026-05-20",
      },
      body: JSON.stringify({
        model: this.model,
        system_instruction: system,
        input: [
          { type: "text", text: prompt },
          ...(image ? [{ type: "image", data: image.base64, mime_type: image.mediaType }] : []),
        ],
        response_format: { type: "text", mime_type: "application/json", schema: jsonSchema },
        // Users' prompts and photos are not kept by the provider (F10 §6.4).
        store: false,
      }),
      signal: AbortSignal.timeout(TIMEOUT_MS),
    });
    if (!response.ok) throw new Error(`Gemini returned HTTP ${response.status}: ${(await response.text()).slice(0, 300)}`);
    const interaction = (await response.json()) as Interaction;
    const text = (interaction.steps ?? [])
      .filter((step) => step.type === "model_output")
      .flatMap((step) => step.content ?? [])
      .map((part) => part.text ?? "")
      .join("");
    return schema.parse(JSON.parse(text));
  }
}

/** The configured provider, or null when only canned samples are available. */
export function createProvider(): AiProvider | null {
  const { AI_PROVIDER, AI_MODEL, GEMINI_API_KEY, ANTHROPIC_API_KEY } = process.env;
  const model = AI_MODEL || undefined;
  const choice = AI_PROVIDER || (GEMINI_API_KEY ? "gemini" : ANTHROPIC_API_KEY ? "claude" : "sample");
  switch (choice) {
    case "claude":
      return new ClaudeProvider(model);
    case "gemini":
      if (!GEMINI_API_KEY) throw new Error("AI_PROVIDER=gemini needs GEMINI_API_KEY");
      return new GeminiProvider(GEMINI_API_KEY, model);
    case "sample":
      return null;
    default:
      throw new Error(`Unknown AI_PROVIDER "${choice}"`);
  }
}
