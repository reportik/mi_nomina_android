package com.iteknia.minomina.utils

import com.iteknia.minomina.MiNomina

object Constants {

    const val MAX_CACHE_STALE = 60 * 60 * 24 * 28 // 4 weeks

    val PACKAGE_NAME = MiNomina.context.packageName
    val SHARED_PREFERENCES = PACKAGE_NAME + "iteknia_minomina.pref"
    const val PREFERENCE_FIREBASE_TOKEN_REGISTERED = "registeredFBToken"

}