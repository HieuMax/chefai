package com.chefai.cooking.domain.model.common

/** Expected failures the UI explains in its own words; technical details never reach the user. */
enum class AppErrorKind {
    OFFLINE,
    SERVICE_UNAVAILABLE,
    INVALID_INPUT,

    /** A Free user has no AI credits left today. */
    QUOTA_EXHAUSTED,

    /** A Premium user reached the daily fair-use limit; must not look like the Free limit (F15 §7.5). */
    FAIR_USE_LIMITED,
    REWARD_LIMIT_REACHED,
    PURCHASE_INVALID,
    PURCHASE_OWNED_BY_OTHER_ACCOUNT,
}

class AppException(val kind: AppErrorKind, cause: Throwable? = null) : Exception(kind.name, cause)

/** Failures outside the known kinds are presented as a temporary service problem. */
val Throwable.errorKind: AppErrorKind
    get() = (this as? AppException)?.kind ?: AppErrorKind.SERVICE_UNAVAILABLE
