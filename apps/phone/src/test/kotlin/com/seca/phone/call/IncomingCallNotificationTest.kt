package com.seca.phone.call

import android.app.Application
import android.app.KeyguardManager
import android.app.Notification
import android.app.Person
import android.app.NotificationManager
import android.os.PowerManager
import android.telecom.Call
import android.telecom.TelecomManager
import androidx.test.core.app.ApplicationProvider
import com.seca.core.model.Profile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The notification of a ringing call, in the two modes the settings offer.
 *
 * What the whole choice comes down to is one field: a notification with a full-screen intent
 * takes the screen, and one without it does not. So that is what this holds down — a call in
 * the notification mode has no full-screen intent at all, carries the caller's name, their
 * number and the two buttons, and opens the call screen only when it is tapped.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IncomingCallNotificationTest {

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val manager = context.getSystemService(NotificationManager::class.java)

    /** A call with nobody on the other end of the object: only its number and state are read. */
    private fun aCall(): Call = Call::class.java.getDeclaredConstructor().apply { isAccessible = true }.newInstance()

    private fun ringing(number: String, caller: String? = null) = CallView(
        call = aCall(),
        state = Call.STATE_RINGING,
        number = number,
        presentation = TelecomManager.PRESENTATION_ALLOWED,
        networkName = null,
        incoming = true,
        connectTime = 0,
        canHold = false,
        canMerge = false,
        canSwap = false,
        isConferencePart = false,
        wifi = false,
        hd = false,
        disconnectLabel = null,
        accountLabel = null,
        accountsToChoose = emptyList(),
        caller = caller?.let {
            Caller(
                contactId = 1,
                lookupKey = "1",
                name = it,
                photoUri = null,
                numberLabel = "Mobile",
                profile = Profile("principal", "Principal"),
                tone = 0,
            )
        },
    )

    private fun unlocked() {
        shadowOf(context.getSystemService(KeyguardManager::class.java)).setKeyguardLocked(false)
        shadowOf(context.getSystemService(PowerManager::class.java)).setIsInteractive(true)
    }

    private fun posted(): Notification = manager.activeNotifications.single().notification

    @Test
    fun `a call in the notification mode never takes the screen`() {
        IncomingCallSettings(context).display = IncomingCallDisplay.HeadsUp
        CallNotifications.screenVisible(false)
        unlocked()

        CallNotifications.update(context, listOf(ringing("06 12 34 56 78", "Camille")), service = null)

        val notification = posted()
        assertNull("a full-screen intent is the whole of what takes the screen", notification.fullScreenIntent)
        assertEquals("answer and decline, on the notification itself", 2, notification.actions.size)
        assertTrue(
            "who is calling, first",
            notification.extras.getString(Notification.EXTRA_TITLE).orEmpty().contains("Camille"),
        )
        assertTrue(
            "and the number under it, which a notification has no other place for",
            notification.extras.getString(Notification.EXTRA_TEXT).orEmpty().contains("06 12 34 56 78"),
        )
    }

    @Test
    fun `a caller the phone cannot name is not written out twice`() {
        IncomingCallSettings(context).display = IncomingCallDisplay.HeadsUp
        CallNotifications.screenVisible(false)
        unlocked()

        CallNotifications.update(context, listOf(ringing("06 12 34 56 78")), service = null)

        val text = posted().extras.getString(Notification.EXTRA_TEXT).orEmpty()
        assertTrue("the title is the number for somebody unknown", text != "06 12 34 56 78")
        assertTrue("and something is still said under it: $text", text.isNotEmpty())
    }

    @Test
    fun `tapping the notification opens the call screen`() {
        IncomingCallSettings(context).display = IncomingCallDisplay.HeadsUp
        CallNotifications.screenVisible(false)
        unlocked()

        CallNotifications.update(context, listOf(ringing("06 12 34 56 78", "Camille")), service = null)

        val content = posted().contentIntent
        assertNotNull("a notification nobody can open is a dead end", content)
        assertTrue(
            "the call screen, which is where a call is answered and controlled",
            content!!.isActivity,
        )
    }

    @Test
    fun `the full-screen mode is a call style with the screen behind it`() {
        shadowOf(context.getSystemService(KeyguardManager::class.java)).setKeyguardLocked(false)
        shadowOf(context.getSystemService(PowerManager::class.java)).setIsInteractive(true)

        val notification = CallNotifications.incoming(context, ringing("06 12 34 56 78", "Camille"), fillsScreen = true)

        assertNotNull("the full screen is what the full-screen mode is", notification.fullScreenIntent)
        assertEquals("the two buttons come with the style itself", 2, notification.actions?.size)
        assertTrue(
            "and the style is Android's own call one, which is what draws an incoming call as a call",
            notification.extras.getString(Notification.EXTRA_TEMPLATE).orEmpty().endsWith("CallStyle"),
        )
    }

    @Test
    fun `the avatar refreshes when the network supplies a name for the same number`() {
        val call = ringing("06 12 34 56 78")
        val before = CallNotifications.incoming(context, call, fillsScreen = false)
        val after = CallNotifications.incoming(context, call.copy(networkName = "Camille"), fillsScreen = false)

        assertNotSame(before.getLargeIcon(), after.getLargeIcon())
    }

    @Test
    fun `the two buttons of the notification are a decline and an answer`() {
        val notification = CallNotifications.incoming(context, ringing("06 12 34 56 78", "Camille"), fillsScreen = false)

        val actions = notification.actions.orEmpty()
        assertEquals("one to decline and one to answer", 2, actions.size)
        val decline = shadowOf(actions[0].actionIntent)
        val answer = shadowOf(actions[1].actionIntent)
        assertTrue("declining needs no screen, so it is a broadcast", decline.isBroadcast)
        assertTrue("answering opens the call screen, which then answers", answer.isActivity)
    }
}
