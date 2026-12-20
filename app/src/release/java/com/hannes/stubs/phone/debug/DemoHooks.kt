package com.hannes.stubs.phone.debug

import android.content.Context

/** Release no-op stub — zero demo data ships in release builds. */
object DemoHooks {
    val isAvailable: Boolean = false
    fun loadDemoBundle(context: Context): DemoBundle? = null
}
