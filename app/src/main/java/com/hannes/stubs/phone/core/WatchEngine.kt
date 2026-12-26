package com.hannes.stubs.phone.core

data class PickerRow(
    val index: Int,
    val name: String,
    val quality: String?,
    val playing: Boolean,
    val isPublic: Boolean = false,
)

data class PickerGroup(
    val code: String?,
    val label: String,
    val rows: List<PickerRow>,
) {
    val playing: Boolean get() = rows.any { it.playing }
}

fun reportUrl(playlistUrl: String): String = playlistBase(playlistUrl) + "report"
fun wrongUrl(playlistUrl: String): String = playlistBase(playlistUrl) + "wrong"

object WatchEngine {
    const val FALLBACK_FIRST_FRAME_MS: Long = Reconnect.FIRST_FRAME_TIMEOUT_MS
    const val FALLBACK_STALL_MS: Long = Reconnect.STALL_TIMEOUT_MS

    fun watchOptions(game: Game, addonOptions: List<Channel> = emptyList()): List<Channel> {
        val iptv = game.playable()
        val freePlay = game.free.mapNotNull { it.asPlay() }
        val plays = deduplicatedChannels((iptv + addonOptions + freePlay + game.publicPlayers).filter { it.url.isNotEmpty() })
        val handoffs = game.free.mapNotNull { it.asHandoff() }
        return plays + handoffs
    }

    fun fallbackTarget(options: List<Channel>, currentIndex: Int): Int? {
        return Reconnect.aheadTarget(options, currentIndex)
    }

    fun nextIndex(current: Int, size: Int): Int {
        if (size <= 1) return 0
        return (current + 1) % size
    }

    fun previousIndex(current: Int, size: Int): Int {
        if (size <= 1) return 0
        return (current - 1 + size) % size
    }

    fun pickerGroups(options: List<Channel>, playingIndex: Int, brand: BrandConfig): List<PickerGroup> {
        val order = mutableListOf<String?>()
        val rowsByCode = LinkedHashMap<String?, MutableList<PickerRow>>()

        options.forEachIndexed { i, opt ->
            val code = opt.pickerLang?.lowercase()?.trim()?.takeIf { it.isNotEmpty() }
            if (code !in order) order.add(code)
            val q = opt.quality?.takeIf { brand.qualityLabel(it) != null }
            rowsByCode.getOrPut(code) { mutableListOf() }.add(
                PickerRow(index = i, name = opt.name, quality = q, playing = i == playingIndex, isPublic = opt.isPublic)
            )
        }

        val named = order.filterNotNull().map { code ->
            PickerGroup(code = code, label = brand.languageName(code), rows = rowsByCode[code].orEmpty())
        }
        val other = rowsByCode[null]?.let {
            listOf(PickerGroup(code = null, label = brand.playerWord("picker_other"), rows = it))
        }.orEmpty()
        return named + other
    }
}
