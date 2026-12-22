package com.chefai.cooking.data.source.remote.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Entry point to Firebase. Everything is null when the build has no google-services.json. */
@Singleton
class FirebaseServices @Inject constructor(@ApplicationContext context: Context) {
    val isAvailable: Boolean = FirebaseApp.getApps(context).isNotEmpty()

    val auth: FirebaseAuth? by lazy { ifAvailable { FirebaseAuth.getInstance() } }
    val firestore: FirebaseFirestore? by lazy { ifAvailable { FirebaseFirestore.getInstance() } }
    val analytics: FirebaseAnalytics? by lazy { ifAvailable { FirebaseAnalytics.getInstance(context) } }
    val crashlytics: FirebaseCrashlytics? by lazy { ifAvailable { FirebaseCrashlytics.getInstance() } }
    val remoteConfig: FirebaseRemoteConfig? by lazy { ifAvailable { FirebaseRemoteConfig.getInstance() } }

    private fun <T> ifAvailable(create: () -> T): T? = if (isAvailable) create() else null
}
