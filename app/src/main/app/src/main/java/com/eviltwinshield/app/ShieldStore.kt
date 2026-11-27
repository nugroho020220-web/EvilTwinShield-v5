package com.eviltwinshield.app

import android.content.Context

object ShieldStore {

    private const val PREFS = "evil_twin_shield"
    private const val TRUSTED = "trusted_bssids"

    fun addTrustedBssid(context: Context, bssid: String) {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val list = getTrustedBssids(context).toMutableSet()
        list.add(bssid.uppercase())

        prefs.edit()
            .putStringSet(TRUSTED, list)
            .apply()
    }

    fun getTrustedBssids(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        return prefs.getStringSet(TRUSTED, emptySet())
            ?.toSet() ?: emptySet()
    }
}
