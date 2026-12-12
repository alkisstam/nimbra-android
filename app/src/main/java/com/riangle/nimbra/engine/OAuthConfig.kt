package com.riangle.nimbra.engine

import com.riangle.nimbra.BuildConfig
import com.riangle.nimbra.core.EngineConfig

/** Google or Microsoft: the providers that sign in on their own pages. */
enum class OAuthProvider { Google, Microsoft }

/**
 * The OAuth client ids this build was made with (local.properties, through BuildConfig),
 * checked for shape, and each provider's redirect. Public values: an Android client has no
 * secret. Empty leaves that sign-in saying it isn't set up in this build.
 */
data class OAuthConfig(
    val googleClientId: String?,
    val microsoftClientId: String?,
    val googleRedirectScheme: String,
) {
    val engineConfig: EngineConfig
        get() = EngineConfig(
            googleClientId = googleClientId,
            googleClientSecret = null,
            microsoftClientId = microsoftClientId,
            push = false,
        )

    /** Where the provider's page sends the browser back, or null when it isn't set up. */
    fun redirect(provider: OAuthProvider): OAuthRedirect? = when (provider) {
        OAuthProvider.Google -> googleClientId?.let {
            OAuthRedirect(googleRedirectScheme, "$googleRedirectScheme:/oauth2redirect")
        }
        // The redirect the iOS app registers with Microsoft, so one app registration serves both.
        OAuthProvider.Microsoft -> microsoftClientId?.let {
            OAuthRedirect(MICROSOFT_SCHEME, "$MICROSOFT_SCHEME://auth")
        }
    }

    companion object {
        const val MICROSOFT_SCHEME = "msauth.com.riangle.nimbra"
        private const val GOOGLE_SUFFIX = ".apps.googleusercontent.com"
        private val microsoftId = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

        val bundled: OAuthConfig = make(
            google = BuildConfig.GOOGLE_CLIENT_ID,
            microsoft = BuildConfig.MICROSOFT_CLIENT_ID,
            googleScheme = BuildConfig.GOOGLE_REDIRECT_SCHEME,
        )

        fun make(google: String, microsoft: String, googleScheme: String) = OAuthConfig(
            googleClientId = google.trim().takeIf { it.endsWith(GOOGLE_SUFFIX) && it.length > GOOGLE_SUFFIX.length },
            microsoftClientId = microsoft.trim().takeIf { microsoftId.matches(it) },
            googleRedirectScheme = googleScheme,
        )
    }
}

/** A sign-in's redirect: the scheme the app catches, and the address the provider is told. */
data class OAuthRedirect(val scheme: String, val uri: String)
