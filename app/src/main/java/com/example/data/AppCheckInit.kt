package com.example.data

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun isFirebaseReady(context: Context): Boolean = try {
    if (FirebaseApp.getApps(context).isNotEmpty()) {
        true
    } else {
        FirebaseApp.initializeApp(context) != null
    }
} catch (_: Exception) {
    false
}

fun safeFirebaseAuth(context: Context): FirebaseAuth? = try {
    if (isFirebaseReady(context)) Firebase.auth else null
} catch (_: Exception) {
    null
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (!isFirebaseReady(context)) {
            Log.w(TAG, "Firebase not configured in this build; skipping App Check setup.")
            return
        }

        val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
        if (!debugToken.isNullOrEmpty()) {
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val prefs = context.getSharedPreferences(
                "$DEBUG_STORE_PREFIX$persistenceKey",
                Context.MODE_PRIVATE
            )
            // Synchronous commit() is required before installing DebugAppCheckProviderFactory.
            prefs.edit()
                .putString(DEBUG_SECRET_KEY, debugToken)
                .commit()
            Log.d(TAG, "App Check debug secret configured successfully.")
        }

        val useDebugProvider = !debugToken.isNullOrEmpty() || BuildConfig.DEBUG
        if (useDebugProvider) {
            if (debugToken.isNullOrEmpty()) {
                Log.w(TAG, "No debug token found in Intent extra.")
            }
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
            return
        }

        val resId = context.resources.getIdentifier(
            RECAPTCHA_SITE_KEY_RES,
            "string",
            context.packageName
        ).let { if (it == 0) com.example.R.string.recaptcha_site_key else it }
        val siteKey = if (resId != 0) {
            try {
                context.getString(resId).trim()
            } catch (_: Exception) {
                ""
            }
        } else {
            ""
        }

        if (siteKey.isNotEmpty() && siteKey != "recaptcha-site-key-pending-publish") {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                RecaptchaAppCheckProviderFactory.getInstance(siteKey)
            )
            Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
        } else {
            Log.e(TAG, "recaptcha_site_key resource missing, blank, or pending publish.")
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
