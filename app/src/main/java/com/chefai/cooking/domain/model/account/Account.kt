package com.chefai.cooking.domain.model.account

sealed interface Account {
    /** No permanent account. Data stays on this device. */
    data object Guest : Account

    data class SignedIn(
        val uid: String,
        val displayName: String?,
        val email: String?,
    ) : Account
}
