package com.riangle.nimbra.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OAuthConfigTest {
    private val scheme = "com.googleusercontent.apps.123-abc"

    @Test fun redirectsWhenSetUp() {
        val config = OAuthConfig.make("123-abc.apps.googleusercontent.com", "0f1e2d3c-4b5a-6978-8796-a5b4c3d2e1f0", scheme)
        assertEquals("$scheme:/oauth2redirect", config.redirect(OAuthProvider.Google)?.uri)
        assertEquals("msauth.com.riangle.nimbra://auth", config.redirect(OAuthProvider.Microsoft)?.uri)
    }

    @Test fun refusesIdsOfTheWrongShape() {
        val config = OAuthConfig.make("not-a-client", "nope", scheme)
        assertNull(config.redirect(OAuthProvider.Google))
        assertNull(config.redirect(OAuthProvider.Microsoft))
        assertNull(config.engineConfig.googleClientId)
    }

    @Test fun emptyIsNotSetUp() {
        assertNull(OAuthConfig.make("", "", scheme).redirect(OAuthProvider.Google))
    }
}
