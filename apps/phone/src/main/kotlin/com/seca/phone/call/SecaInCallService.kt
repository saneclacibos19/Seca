package com.seca.phone.call

import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.CallEndpoint
import android.telecom.InCallService

/**
 * Android's telephony hands every call here once Seca Phone is the default
 * phone app. Telecom still does the ringing, the vibration and the audio;
 * this shows who is calling and forwards the buttons.
 */
class SecaInCallService : InCallService() {

    override fun onCreate() {
        super.onCreate()
        CallSession.attach(this)
    }

    override fun onDestroy() {
        CallSession.detach(this)
        super.onDestroy()
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallSession.add(call)
        val manager = getSystemService(NotificationManager::class.java)
        val ringing = call.details.state == Call.STATE_RINGING
        // A ringing call is announced by its notification, which fills the screen when the
        // phone is locked. Without notifications or without that full screen, the call screen
        // opens right away: a call must never go unseen. The one exception is a call the owner
        // asked to be told about as a notification while the phone is in use — there the
        // notification is the announcement, and opening the screen anyway would be exactly the
        // interruption that choice was about. Outgoing calls always open it.
        val announced = ringing && manager?.areNotificationsEnabled() == true &&
            (manager.fullScreenAllowed() || IncomingCallSettings(this).headsUpNow())
        if (!announced) openScreen()
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        CallSession.remove(call)
    }

    /** Android asks for the call screen, for instance from the call chip in the status bar. */
    override fun onBringToForeground(showDialpad: Boolean) {
        super.onBringToForeground(showDialpad)
        openScreen()
    }

    override fun onMuteStateChanged(isMuted: Boolean) {
        super.onMuteStateChanged(isMuted)
        CallSession.onMuted(isMuted)
    }

    override fun onCallEndpointChanged(callEndpoint: CallEndpoint) {
        super.onCallEndpointChanged(callEndpoint)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) CallSession.onEndpoint(callEndpoint)
    }

    override fun onAvailableCallEndpointsChanged(availableEndpoints: List<CallEndpoint>) {
        super.onAvailableCallEndpointsChanged(availableEndpoints)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) CallSession.onEndpoints(availableEndpoints)
    }

    /** Before Android 14, where the sound goes and whether it is muted arrive as one audio state. */
    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun onCallAudioStateChanged(audioState: CallAudioState) {
        super.onCallAudioStateChanged(audioState)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) CallSession.onAudioState(audioState)
    }

    private fun openScreen() {
        startActivity(Intent(this, InCallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
