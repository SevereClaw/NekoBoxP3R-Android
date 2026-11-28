package io.nekohasekai.sagernet.utils

import android.content.Context
import android.view.Menu
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore

/**
 * NekoBoxP3R: simple mode (on by default, like on the desktop).
 * Hides everything an ordinary user does not need; Settings → "Advanced settings" brings it all back.
 */
object P3RSimpleMode {

    const val KEY_ADVANCED = "p3rAdvanced"
    const val KEY_HELP = "p3rHelp"

    /** The only settings shown in simple mode. */
    private val SIMPLE_SETTINGS = setOf(
        KEY_ADVANCED,
        KEY_HELP,
        Key.PERSIST_ACROSS_REBOOT, // connect on start
        Key.APP_THEME,
        Key.SERVICE_MODE,
        Key.PROXY_APPS,
        Key.BYPASS_LAN,
    )

    val advanced: Boolean get() = DataStore.p3rAdvanced

    fun applyToSettings(fragment: PreferenceFragmentCompat) {
        fragment.findPreference<androidx.preference.Preference>(Key.BYPASS_LAN)?.apply {
            if (summary.isNullOrEmpty()) setSummary(R.string.p3r_bypass_lan_summary)
        }
        if (advanced) return
        hideIn(fragment.preferenceScreen)
    }

    // returns true when something inside stays visible
    private fun hideIn(group: PreferenceGroup): Boolean {
        var anyVisible = false
        for (i in 0 until group.preferenceCount) {
            val pref = group.getPreference(i)
            if (pref is PreferenceGroup) {
                val visible = hideIn(pref)
                if (!visible) pref.isVisible = false
                anyVisible = anyVisible || visible
            } else if (pref.key in SIMPLE_SETTINGS) {
                anyVisible = anyVisible || pref.isVisible
            } else {
                pref.isVisible = false
            }
        }
        return anyVisible
    }

    /** "+" and "⋮" menus on the server list. */
    fun applyToProfileMenu(menu: Menu) {
        val adv = advanced
        menu.findItem(R.id.action_add)?.subMenu?.let { sub ->
            for (i in 0 until sub.size()) {
                val item = sub.getItem(i)
                // "Manual settings" with the list of protocols
                if (item.hasSubMenu()) item.isVisible = adv
            }
        }
        for (id in intArrayOf(
            R.id.action_clear_traffic_statistics,
            R.id.action_remove_duplicate,
            R.id.action_connection_tcp_ping,
            R.id.action_connection_test_clear_results,
            R.id.action_connection_test_delete_unavailable,
        )) {
            menu.findItem(id)?.isVisible = adv
        }
    }

    /** Side menu. */
    fun applyToDrawer(menu: Menu, clashApi: Boolean) {
        val adv = advanced
        menu.findItem(R.id.nav_logcat)?.isVisible = adv
        menu.findItem(R.id.nav_tools)?.isVisible = adv
        menu.findItem(R.id.nav_faq)?.isVisible = adv
        menu.findItem(R.id.nav_tuiguang)?.isVisible = false
        menu.findItem(R.id.nav_traffic)?.isVisible = adv && clashApi
    }

    fun showHelp(context: Context) {
        MaterialAlertDialogBuilder(context)
            .setTitle(R.string.p3r_help_title)
            .setMessage(R.string.p3r_help_text)
            .setPositiveButton(R.string.p3r_help_ok, null)
            .show()
    }
}
