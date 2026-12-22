package com.chefai.cooking.data.repository.account

import com.chefai.cooking.data.repository.monetization.UsageRepositoryImpl
import com.chefai.cooking.data.source.remote.apiCall
import com.chefai.cooking.data.source.remote.firebase.FirebaseServices
import com.chefai.cooking.domain.model.account.Account
import com.chefai.cooking.domain.repository.account.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebase: FirebaseServices,
    private val usageRepository: UsageRepositoryImpl,
) : AuthRepository {

    private val _account = MutableStateFlow(firebase.auth?.currentUser.toAccount())
    override val account: StateFlow<Account> = _account.asStateFlow()

    override val isSignInAvailable: Boolean get() = firebase.isAvailable

    init {
        firebase.auth?.addAuthStateListener { _account.value = it.currentUser.toAccount() }
    }

    override suspend fun signInWithGoogle(googleIdToken: String): Result<Account.SignedIn> = apiCall {
        val auth = checkNotNull(firebase.auth)
        val user = auth.linkOrSignIn(googleIdToken)
        usageRepository.clear()
        // Linking keeps the same user, which does not trigger the state listener.
        (user.toAccount() as Account.SignedIn).also { _account.value = it }
    }

    /** Linking keeps the guest's uid, and with it their credits and subscription. */
    private suspend fun FirebaseAuth.linkOrSignIn(googleIdToken: String): FirebaseUser? {
        val credential = GoogleAuthProvider.getCredential(googleIdToken, null)
        val guest = currentUser?.takeIf { it.isAnonymous }
            ?: return signInWithCredential(credential).await().user
        return try {
            guest.linkWithCredential(credential).await().user
        } catch (e: FirebaseAuthUserCollisionException) {
            // This Google account already has a ChefAI account: switch to it.
            signInWithCredential(e.updatedCredential ?: credential).await().user
        }
    }

    override suspend fun signOut() {
        firebase.auth?.signOut()
        usageRepository.clear()
    }

    private fun FirebaseUser?.toAccount(): Account =
        if (this == null || isAnonymous) {
            Account.Guest
        } else {
            // A linked user keeps an empty profile; the name then comes from the Google provider.
            val name = displayName ?: providerData.firstNotNullOfOrNull { it.displayName }
            Account.SignedIn(uid = uid, displayName = name, email = email)
        }
}
