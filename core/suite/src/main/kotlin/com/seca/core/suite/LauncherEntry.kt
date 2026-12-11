package com.seca.core.suite

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.edit

/**
 * Which launcher entry an app shows: its name, and the colour of its icon.
 *
 * Neither can be changed while the app runs, so each is a set of aliases of the same activity and
 * exactly one of them is enabled: two names times the hues `seca.launcher.icons` generates, which
 * is where [HUES] and [DEFAULT] come from. `MainActivity` itself is never disabled: notifications
 * and the sibling apps start it by name, and a disabled component cannot be started at all.
 *
 * An app can only touch its own components, so the choice is kept here and each app applies it to
 * itself — the one that is changed does so at once, and tells the others, which do the same.
 */
object LauncherEntry {

    fun plain(context: Context): Boolean = notes(context).getBoolean(KEY_PLAIN, false)

    /** Remembers the name and applies it to this app's own launcher entry. */
    fun apply(context: Context, plain: Boolean) {
        notes(context).edit { putBoolean(KEY_PLAIN, plain) }
        sync(context)
    }

    /**
     * Remembers the hue of the icon — the palette's — and applies it.
     *
     * True when it is a different hue than the one on show: a caller that has to tell the other
     * apps about it only needs to when something actually changed.
     */
    fun applyHue(context: Context, hue: Float): Boolean {
        val index = (hue.mod(360f) / STEP).toInt().mod(HUES)
        if (notes(context).contains(KEY_HUE) && notes(context).getInt(KEY_HUE, DEFAULT) == index) return false
        notes(context).edit { putInt(KEY_HUE, index) }
        sync(context)
        return true
    }

    /**
     * Enables the entry that matches and disables the others it could be.
     *
     * Enabled first, disabled second. The other way round there is an instant with no launcher
     * entry at all, and a launcher that reads the list in that instant loses the icon until
     * something else makes it look again.
     */
    private fun sync(context: Context) {
        val notes = notes(context)
        val plain = notes.getBoolean(KEY_PLAIN, false)
        val hue = notes.getInt(KEY_HUE, DEFAULT)
        val target = name(plain, hue)
        // Whatever was on show before, and the name that was not chosen at this hue.
        val previous = notes.getString(KEY_CURRENT, null) ?: name(plain = false, hue = DEFAULT)
        if (target == previous && notes.contains(KEY_CURRENT)) return
        // Nothing is put away unless the new entry is really on: an alias that is not in this
        // build would otherwise leave the app with no launcher entry at all.
        if (!setEnabled(context, target, enabled = true)) return
        listOf(previous, name(!plain, hue))
            .filter { it != target }
            .distinct()
            .forEach { setEnabled(context, it, enabled = false) }
        notes.edit { putString(KEY_CURRENT, target) }
    }

    private fun name(plain: Boolean, hue: Int) = if (plain) ".LauncherPlain$hue" else ".LauncherSeca$hue"

    private fun setEnabled(context: Context, alias: String, enabled: Boolean): Boolean {
        val component = ComponentName(context.packageName, "${context.packageName}$alias")
        val state = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        return runCatching {
            context.packageManager.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
        }.isSuccess
    }

    private fun notes(context: Context) =
        context.getSharedPreferences("suite-names", Context.MODE_PRIVATE)

    /** How many hues the generated aliases cover, and how far apart they sit. */
    private const val HUES = 24
    private const val STEP = 360f / HUES

    /** The one the build enables, so an app that has never run still has an icon. */
    private const val DEFAULT = 12

    private const val KEY_PLAIN = "plain"
    private const val KEY_HUE = "hue"
    private const val KEY_CURRENT = "current"
}
