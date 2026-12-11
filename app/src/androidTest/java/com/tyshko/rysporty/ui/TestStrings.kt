package com.tyshko.rysporty.ui

import androidx.annotation.StringRes
import androidx.test.platform.app.InstrumentationRegistry

/** Texts are taken from resources so tests don't break when wording changes. */
fun str(@StringRes id: Int, vararg args: Any): String =
    InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)
