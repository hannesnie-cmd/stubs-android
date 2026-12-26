package com.hannes.stubs.phone.core

import java.time.Instant

/**
 * The phone player's three lists (RULEBOOK 7k, port of iOS `PlayerLists.swift`):
 * NEXT UP, LIVE GAMES, CHANNELS. Empty lists are omitted; on a 24/7 channel CHANNELS opens first.
 */
data class PlayerLists(
    val nextUp: List<Game>,
    val live: List<Game>,
    val channels: List<OnCard>,
    private val onChannel: Boolean,
) {
    enum class Tab { NEXT_UP, LIVE, CHANNELS }

    val tabs: List<Tab>
        get() = Tab.entries.filter { t ->
            when (t) {
                Tab.NEXT_UP -> nextUp.isNotEmpty()
                Tab.LIVE -> live.isNotEmpty()
                Tab.CHANNELS -> channels.isNotEmpty()
            }
        }

    val first: Tab?
        get() = if (onChannel && channels.isNotEmpty()) Tab.CHANNELS else tabs.firstOrNull()

    companion object {
        fun build(
            games: List<Game>,
            current: String,
            windowIds: Set<String>,
            channels: List<OnCard>,
            now: Instant = Instant.now(),
        ): PlayerLists {
            val others = games.filter { g ->
                g.tvgId != current &&
                    g.tvgId !in windowIds &&
                    g.isLive(now) &&
                    g.watchUrl == null &&
                    (g.unconfirmed || g.playable().isNotEmpty() || g.free.isNotEmpty())
            }.distinctBy { it.tvgId }
            val live = others.filter { it.mine } + others.filter { !it.mine }

            val today = BerlinTime.tvDay(now)
            val seen = mutableSetOf(current)
            val nextUp = games.filter { g ->
                val k = g.kickoff ?: return@filter false
                g.tvgId !in windowIds &&
                    g.watchUrl == null &&
                    k.isAfter(now) &&
                    BerlinTime.tvDay(k) == today &&
                    !g.hasEnded(now)
            }
                .sortedBy { it.kickoff ?: Instant.MAX }
                .filter { seen.add(it.tvgId) }

            val tvChannels = channels.filter { it.tv && it.id != current }
            return PlayerLists(
                nextUp = nextUp,
                live = live,
                channels = tvChannels,
                onChannel = current.startsWith(OnCard.PREFIX),
            )
        }

        /** A stream is its name, language and quality — never a copy number. */
        fun streamLabel(channel: Channel, brand: BrandConfig): String = listOfNotNull(
            channel.name.takeIf { it.isNotBlank() },
            channel.pickerLang?.uppercase()?.takeIf { it.isNotBlank() },
            channel.quality?.let { brand.qualityLabel(it) },
        ).joinToString(" · ")
    }
}
