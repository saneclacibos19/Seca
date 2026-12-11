package com.seca.core.contacts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Which shape a face is cut to (#25).
 *
 * One shape is picked, once, and it cuts every face in every Seca app: the contact list, a
 * call, a conversation, their notifications. A shape picked for one person outranks it. Getting
 * that order wrong is invisible in the code and obvious on the phone, so it is held down here.
 */
class SharedProfilesShapesTest {

    private val everyoneIsCircle = SharedProfiles(avatarShape = "Circle")
    private val theirOwn = SharedProfiles(shapes = mapOf("Camille" to "Cookie"))

    @Test
    fun `the one shape picked is the one every face is cut to`() {
        assertEquals("Circle", everyoneIsCircle.shapeNameFor("Camille"))
        assertEquals("Circle", everyoneIsCircle.shapeNameFor(""))
    }

    @Test
    fun `a person's own shape outranks the one picked for everybody`() {
        val profiles = theirOwn.copy(avatarShape = "Circle")

        assertEquals("Cookie", profiles.shapeNameFor("Camille"))
        // Somebody nobody picked a shape for still takes everybody's.
        assertEquals("Circle", profiles.shapeNameFor("Dominique"))
    }

    @Test
    fun `nobody has a shape until one is picked`() {
        assertNull(SharedProfiles().shapeNameFor("Camille"))
        assertNull(theirOwn.shapeNameFor("Dominique"))
    }
}
