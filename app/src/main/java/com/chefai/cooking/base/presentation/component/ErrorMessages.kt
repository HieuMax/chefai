package com.chefai.cooking.base.presentation.component

import androidx.annotation.StringRes
import com.chefai.cooking.R
import com.chefai.cooking.domain.model.common.AppErrorKind

@StringRes
fun AppErrorKind.messageRes(): Int = when (this) {
    AppErrorKind.OFFLINE -> R.string.error_offline
    AppErrorKind.SERVICE_UNAVAILABLE -> R.string.error_service
    AppErrorKind.INVALID_INPUT -> R.string.error_invalid_input
    AppErrorKind.QUOTA_EXHAUSTED -> R.string.error_quota
    AppErrorKind.FAIR_USE_LIMITED -> R.string.error_fair_use
    AppErrorKind.REWARD_LIMIT_REACHED -> R.string.error_reward_limit
    AppErrorKind.PURCHASE_INVALID -> R.string.error_purchase_invalid
    AppErrorKind.PURCHASE_OWNED_BY_OTHER_ACCOUNT -> R.string.error_purchase_other_account
}
