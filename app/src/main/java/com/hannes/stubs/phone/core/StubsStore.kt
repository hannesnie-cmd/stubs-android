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

    var alwaysOnEnabled: Boolean
        get() = prefs.getBoolean(KEY_ALWAYS_ON_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_ALWAYS_ON_ENABLED, value).apply()

    var alwaysOnOfferDismissed: Boolean
        get() = prefs.getBoolean(KEY_ALWAYS_ON_DISMISSED, false)
        set(value) = prefs.edit().putBoolean(KEY_ALWAYS_ON_DISMISSED, value).apply()

    var watchedTvChannels: List<String>
        get() = prefs.getString(KEY_WATCHED_TV, "").orEmpty().split(",").filter { it.isNotBlank() }.take(3)
        set(value) = prefs.edit().putString(KEY_WATCHED_TV, value.take(3).joinToString(",")).apply()

    var lastTvLang: String?
        get() = prefs.getString(KEY_LAST_TV_LANG, null)?.takeIf { it.isNotBlank() }
        set(value) = prefs.edit().putString(KEY_LAST_TV_LANG, value).apply()

    var watchedHighlightIds: Set<String>
        get() = prefs.getStringSet(KEY_WATCHED_HIGHLIGHTS, emptySet()).orEmpty()
        set(value) = prefs.edit().putStringSet(KEY_WATCHED_HIGHLIGHTS, value).apply()

    var reminderChoices: ReminderChoices
        get() {
            val raw = prefs.getString(KEY_REMINDER_CHOICES, null)
            return if (raw != null) ReminderChoices.fromJson(raw)
            else ReminderPlanner.migrateLegacy(remindedIds, ReminderChoices())
        }
        set(value) = prefs.edit().putString(KEY_REMINDER_CHOICES, value.toJson()).apply()

    var playerShowStats: Boolean
        get() = prefs.getBoolean(KEY_PLAYER_STATS, false)
        set(value) = prefs.edit().putBoolean(KEY_PLAYER_STATS, value).apply()

    var addonLinksJson: String?
        get() = prefs.getString(KEY_ADDON_LINKS, null)
        set(value) = prefs.edit().putString(KEY_ADDON_LINKS, value).apply()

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
        private const val KEY_ALWAYS_ON_ENABLED = "always_on_enabled"
        private const val KEY_ALWAYS_ON_DISMISSED = "always_on_dismissed"
        private const val KEY_WATCHED_TV = "watched_tv_channels"
        private const val KEY_LAST_TV_LANG = "last_tv_lang"
        private const val KEY_WATCHED_HIGHLIGHTS = "watched_highlights"
        private const val KEY_REMINDER_CHOICES = "reminder_choices_json"
        private const val KEY_PLAYER_STATS = "player_show_stats"
        private const val KEY_ADDON_LINKS = "addon_links_json"
    }
}
