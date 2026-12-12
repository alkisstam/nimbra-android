package com.riangle.nimbra.engine

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.riangle.nimbra.core.SecretException
import java.io.File
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** The secret store on a real Keystore, in a folder of its own (never the app's secrets). */
@RunWith(AndroidJUnit4::class)
class KeystoreSecretStoreTest {
    private lateinit var folder: File
    private lateinit var store: KeystoreSecretStore

    @Before fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        folder = File(context.cacheDir, "secret-store-test").apply { deleteRecursively(); mkdirs() }
        store = KeystoreSecretStore(folder)
    }

    @After fun tearDown() {
        folder.deleteRecursively()
    }

    @Test fun keepsAndReadsASecret() {
        store.set("nimbra", "acct:1", "refresh-token".toByteArray())
        assertArrayEquals("refresh-token".toByteArray(), store.get("nimbra", "acct:1"))
    }

    @Test fun neverWritesTheSecretOrItsNamePlainly() {
        store.set("nimbra", "ana@example.com", "hunter2".toByteArray())
        val file = folder.listFiles()!!.single()
        assertFalse(file.name.contains("example"))
        assertFalse(String(file.readBytes(), Charsets.ISO_8859_1).contains("hunter2"))
    }

    @Test fun aMissingItemIsNotFound() {
        try {
            store.get("nimbra", "nobody")
            fail("expected NotFound")
        } catch (_: SecretException.NotFound) {
        }
    }

    @Test fun oneItemsFileCantStandForAnothers() {
        store.set("nimbra", "a", "one".toByteArray())
        store.set("nimbra", "b", "two".toByteArray())
        val (a, b) = folder.listFiles()!!.sortedBy { it.lastModified() }
        a.writeBytes(b.readBytes())
        try {
            store.get("nimbra", "a")
            fail("expected Unavailable")
        } catch (error: SecretException.Unavailable) {
            assertTrue(error.reason.isNotEmpty())
        }
    }

    @Test fun deletes() {
        store.set("nimbra", "acct:1", byteArrayOf(1, 2, 3))
        store.delete("nimbra", "acct:1")
        try {
            store.get("nimbra", "acct:1")
            fail("expected NotFound")
        } catch (_: SecretException.NotFound) {
        }
    }
}
