package com.riangle.nimbra.engine

import com.riangle.nimbra.core.NimbraException

/**
 * What the app shows for a failed engine call, as the iOS app's `MailError`: signed out,
 * offline, not found, the secret store, a sign-in this build has no client id for, and the
 * engine's own words for the rest. Never carries a secret.
 */
sealed class MailError : Exception() {
    /** The sign-in is gone (revoked, expired, a changed password); null for a new address. */
    data class SignedOut(val accountId: String?) : MailError()
    data object Offline : MailError()
    data object NotFound : MailError()
    /** The mail service asked to slow down, and kept asking. Nothing was changed. */
    data object Busy : MailError()
    /** The secret store refused (the Android Keystore). */
    data object SecretStore : MailError()
    /** This build has no client id for the provider. */
    data object NotConfigured : MailError()
    data class Failed(val reason: String) : MailError()

    companion object {
        fun from(error: Throwable): MailError = when (error) {
            is MailError -> error
            is NimbraException.SignedOut -> SignedOut(error.accountId)
            is NimbraException.Offline -> Offline
            is NimbraException.NotFound -> NotFound
            is NimbraException.Busy -> Busy
            is NimbraException.Keychain -> SecretStore
            is NimbraException.Failed -> Failed(error.reason)
            is NimbraException.Invalid -> Failed(error.reason)
            else -> Failed(error.message.orEmpty())
        }
    }
}
