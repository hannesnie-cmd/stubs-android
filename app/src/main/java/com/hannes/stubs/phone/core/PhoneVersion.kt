package com.hannes.stubs.phone.core

import org.json.JSONObject

/** `/phone/version.json`: {"version_code": N, "version_name": "1.0.N", "apk": "/phone/stubs.apk"}. */
data class PhoneVersion(val code: Int, val name: String, val apkUrl: String) {
    fun isNewerThan(installedCode: Int): Boolean = code > installedCode

    companion object {
        fun parse(text: String, origin: String): PhoneVersion? = runCatching {
            val o = JSONObject(text)
            val code = o.getInt("version_code")
            val apk = o.optString("apk").ifBlank { "/phone/stubs.apk" }
            // only a path on the same Worker: never a link to somewhere else
            if (code < 1 || !apk.startsWith("/")) null
            else PhoneVersion(code, o.optString("version_name"), origin.trimEnd('/') + apk)
        }.getOrNull()
    }
}
