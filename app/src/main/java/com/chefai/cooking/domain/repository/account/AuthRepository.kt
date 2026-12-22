package com.chefai.cooking.domain.repository.account

import com.chefai.cooking.domain.model.account.Account
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val account: StateFlow<Account>

    /** False when the build has no Firebase project, so sign-in must not be offered. */
    val isSignInAvailable: Boolean

    /** Upgrades the anonymous user, keeping its uid, or signs in to the existing account. */
    suspend fun signInWithGoogle(googleIdToken: String): Result<Account.SignedIn>

    suspend fun signOut()
}
