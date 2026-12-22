export type ErrorCode =
  | "UNAUTHORIZED"
  | "INVALID_INPUT"
  | "NOT_FOUND"
  | "QUOTA_EXHAUSTED"
  | "FAIR_USE_LIMITED"
  | "REWARD_LIMIT_REACHED"
  | "PURCHASE_INVALID"
  | "PURCHASE_OWNED_BY_OTHER_ACCOUNT"
  | "AI_UNAVAILABLE"
  | "INTERNAL_ERROR";

/** An expected failure with a stable code the app maps to its own message. */
export class ApiError extends Error {
  readonly status: number;
  readonly code: ErrorCode;

  constructor(status: number, code: ErrorCode, message: string) {
    super(message);
    this.status = status;
    this.code = code;
  }
}
