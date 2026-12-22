package com.hannes.stubs.phone.core

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Encrypted local persistence (Android equivalent of iOS `KeychainStore.swift`).
 * Stores friend app token + origin, personal playlist URL, spoiler preference, and reminders.
 */
class StubsStore(context: Context) {

    private val prefs: SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "stubs_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }.getOrElse {
        context.getSharedPreferences("stubs_prefs_fallback", Context.MODE_PRIVATE)
    }

    var playlistUrl: String?
        get() = prefs.getString(KEY_PLAYLIST_URL, null)
        set(value) = prefs.edit().putString(KEY_PLAYLIST_URL, value).apply()

    var friendToken: String?
        get() = prefs.getString(KEY_FRIEND_TOKEN, null)?.takeIf { FriendLinkParser.validAppToken(it) }
        set(value) = prefs.edit()
            .putString(KEY_FRIEND_TOKEN, value?.takeIf { FriendLinkParser.validAppToken(it) })
            .apply()

    var friendOrigin: String?
        get() = prefs.getString(KEY_FRIEND_ORIGIN, null)?.let { FriendLinkParser.workerOrigin(it) }
        set(value) = prefs.edit()
            .putString(KEY_FRIEND_ORIGIN, value?.let { FriendLinkParser.workerOrigin(it) })
            .apply()

    /** Active playlist URL: friend's `/p/<token>/mygames.m3u` when signed in with an app link, else personal playlist URL. */
    val activePlaylistUrl: String?
        get() {
            val tok = friendToken
            val orig = friendOrigin
            if (tok != null && orig != null) return FriendLinkParser.friendPlaylistUrl(orig, tok)
            return playlistUrl
        }

    val isFriendSession: Boolean
        get() = friendToken != null && friendOrigin != null

    var displayName: String?
        get() = prefs.getString(KEY_DISPLAY_NAME, null)
        set(value) = prefs.edit().putString(KEY_DISPLAY_NAME, value).apply()

    var hideSpoilers: Boolean
        get() = prefs.getBoolean(KEY_HIDE_SPOILERS, false)
        set(value) = prefs.edit().putBoolean(KEY_HIDE_SPOILERS, value).apply()

    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDED, value).apply()

    var remindedIds: Set<String>
        get() = prefs.getStringSet(KEY_REMINDED_IDS, emptySet()).orEmpty()
        set(value) = prefs.edit().putStringSet(KEY_REMINDED_IDS, value).apply()

    fun saveFriendSignIn(origin: String, token: String) {
        prefs.edit()
            .putString(KEY_FRIEND_ORIGIN, origin)
            .putString(KEY_FRIEND_TOKEN, token)
            .remove(KEY_PLAYLIST_URL)
            .remove(KEY_FRIEND_ID)          // a join writes them again right after; another sign-in has no settings link
            .remove(KEY_FRIEND_SIG)
            .putBoolean(KEY_ONBOARDED, true)
            .apply()
    }

    /** The id and signature of the friend's private settings link (`/me/<id>/<sig>`), kept from the join. */
    fun saveFriendIdentity(id: String, sig: String) {
        prefs.edit().putString(KEY_FRIEND_ID, id).putString(KEY_FRIEND_SIG, sig).apply()
    }

    /** `https://<worker>/me/<id>/<sig>`: where a friend adds a watch source, or null (joined by link only). */
    val settingsLink: String?
        get() {
            val id = prefs.getString(KEY_FRIEND_ID, null)?.takeIf { it.matches(Regex("[A-Za-z0-9]{32}")) } ?: return null
            val sig = prefs.getString(KEY_FRIEND_SIG, null)?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{22}")) } ?: return null
            val origin = friendOrigin ?: return null
            return "$origin/me/$id/$sig"
        }

    fun savePersonalPlaylist(url: String) {
        prefs.edit()
            .putString(KEY_PLAYLIST_URL, url)
            .remove(KEY_FRIEND_TOKEN)
            .remove(KEY_FRIEND_ORIGIN)
            .putBoolean(KEY_ONBOARDED, true)
            .apply()
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_PLAYLIST_URL)
            .remove(KEY_FRIEND_TOKEN)
            .remove(KEY_FRIEND_ORIGIN)
            .remove(KEY_FRIEND_ID)
            .remove(KEY_FRIEND_SIG)
            .remove(KEY_DISPLAY_NAME)
            .putBoolean(KEY_ONBOARDED, false)
            .apply()
    }

    companion object {
        private const val KEY_PLAYLIST_URL = "playlist_url"
        private const val KEY_FRIEND_TOKEN = "friend_token"
        private const val KEY_FRIEND_ORIGIN = "friend_origin"
        private const val KEY_FRIEND_ID = "friend_id"
        private const val KEY_FRIEND_SIG = "friend_sig"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_HIDE_SPOILERS = "hide_spoilers"
        private const val KEY_ONBOARDED = "onboarded"
        private const val KEY_REMINDED_IDS = "reminded_ids"
    }
}
