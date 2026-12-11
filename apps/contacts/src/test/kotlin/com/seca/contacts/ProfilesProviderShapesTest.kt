package com.seca.contacts

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.seca.core.contacts.SharedProfilesClient
import com.seca.core.contacts.SharedProfilesContract
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowContentResolver
import org.robolectric.annotation.Config

/**
 * The shape of the faces, from the app that writes it to the apps that read it (#25).
 *
 * The two sides are two processes and one row of columns, so what is worth holding down is that
 * the one shape picked in the settings comes back in the other apps, and that clearing it leaves
 * nobody with a shape rather than with one nobody picked.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ProfilesProviderShapesTest {

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val provider = Robolectric.buildContentProvider(ProfilesProvider::class.java).create().get()
    private val client = SharedProfilesClient(context.contentResolver)

    @Before
    fun registerProvider() {
        ShadowContentResolver.registerProviderInternal(SharedProfilesContract.AUTHORITY, provider)
    }

    @Test
    fun `the shape picked once comes back in every app`() = runBlocking {
        client.setAvatarShape("Flower")

        val profiles = client.load()

        assertEquals("Flower", profiles.avatarShape)
        // What the apps actually ask for: the face of somebody with no shape of their own.
        assertEquals("Flower", profiles.shapeNameFor("Camille"))
    }

    @Test
    fun `a shape cleared leaves nobody with one`() = runBlocking {
        client.setAvatarShape("Circle")

        client.setAvatarShape(null)

        val profiles = client.load()
        assertNull(profiles.avatarShape)
        assertNull(profiles.shapeNameFor("Camille"))
    }
}
