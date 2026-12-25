package com.hannes.stubs.phone.ui.player

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.hannes.stubs.phone.StubsApp
import com.hannes.stubs.phone.core.AlwaysWords
import com.hannes.stubs.phone.core.BrandConfig
import com.hannes.stubs.phone.core.Game
import com.hannes.stubs.phone.core.OnCard
import com.hannes.stubs.phone.core.OnItem
import com.hannes.stubs.phone.core.OnQueue
import com.hannes.stubs.phone.core.YouTubeEvent
import com.hannes.stubs.phone.core.YouTubePage
import com.hannes.stubs.phone.core.onCountdown
import com.hannes.stubs.phone.core.onGame
import com.hannes.stubs.phone.core.onKickedOff
import com.hannes.stubs.phone.core.onNext
import com.hannes.stubs.phone.core.onTime
import com.hannes.stubs.phone.ui.theme.GlassCircleButton
import com.hannes.stubs.phone.ui.theme.GlassPill
import com.hannes.stubs.phone.ui.theme.PaperPill
import com.hannes.stubs.phone.ui.theme.Slashes
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsFonts
import com.hannes.stubs.phone.ui.theme.StubsTheme
import com.hannes.stubs.phone.ui.theme.smokedSurface
import com.hannes.stubs.phone.ui.theme.stubsPressScale
import kotlinx.coroutines.delay
import java.time.Instant

/**
 * Official YouTube IFrame Player for On Now (RULEBOOK 7j).
 * Strict rule: zero Stubs UI overlays on top of YouTube's video frame.
 */
class AlwaysOnPlayerActivity : ComponentActivity() {

    companion object {
        var pendingCard: OnCard? = null
    }

    private var webView: WebView? = null
    private var pausedByLifecycle = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val card = pendingCard
        if (card == null || card.items.isEmpty()) {
            finish()
            return
        }

        val app = application as StubsApp
        val vmState = app.appViewModel.state.value

        setContent {
            StubsTheme {
                AlwaysOnPlayerScreen(
                    card = card,
                    games = vmState.games,
                    brand = vmState.brand,
                    onWebViewReady = { webView = it },
                    onMarkHighlightWatched = app.appViewModel::markHighlightWatched,
                    onWatchGame = { game ->
                        PlayerActivity.pendingGame = game
                        startActivity(Intent(this, PlayerActivity::class.java))
                        finish()
                    },
                    onOpenYouTube = { item ->
                        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.watchUrl))) }
                    },
                    onClose = { finish() },
                )
            }
        }
    }

    override fun onPause() {
        super.onPause()
        pausedByLifecycle = true
        webView?.evaluateJavascript(YouTubePage.hold(true), null)
    }

    override fun onResume() {
        super.onResume()
        if (pausedByLifecycle) {
            pausedByLifecycle = false
            webView?.evaluateJavascript(YouTubePage.hold(false), null)
        }
    }

    override fun onDestroy() {
        webView?.apply {
            stopLoading()
            loadUrl("about:blank")
            destroy()
        }
        webView = null
        super.onDestroy()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun AlwaysOnPlayerScreen(
    card: OnCard,
    games: List<Game>,
    brand: BrandConfig,
    onWebViewReady: (WebView) -> Unit,
    onMarkHighlightWatched: (String) -> Unit,
    onWatchGame: (Game) -> Unit,
    onOpenYouTube: (OnItem) -> Unit,
    onClose: () -> Unit,
) {
    val words = remember(brand) { AlwaysWords(brand.alwaysOn) }
    val queue = remember(card) { OnQueue(card.items) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var ready by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var webRef by remember { mutableStateOf<WebView?>(null) }
    var startedAt by remember { mutableStateOf(Instant.now()) }
    var askedGameIds by remember { mutableStateOf(setOf<String>()) }
    var kickOffPrompt by remember { mutableStateOf<Game?>(null) }
    var now by remember { mutableStateOf(Instant.now()) }
    val currentItem = queue.items.getOrNull(currentIndex)
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Mark highlight watched when opened
    LaunchedEffect(currentItem?.highlightId) {
        currentItem?.highlightId?.let(onMarkHighlightWatched)
    }

    // Watch for a game kicking off while watching Always On
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            now = Instant.now()
            val ko = onKickedOff(games, startedAt, now, askedGameIds)
            if (ko != null && kickOffPrompt == null) {
                kickOffPrompt = ko
                askedGameIds = askedGameIds + ko.tvgId
            }
        }
    }

    fun loadItem(index: Int) {
        queue.goTo(index)
        currentIndex = queue.at
        failed = false
        val item = queue.current ?: return
        webRef?.evaluateJavascript(YouTubePage.put(item.videoId), null)
    }

    fun skipNext() {
        if (queue.skip()) {
            currentIndex = queue.at
            failed = false
            queue.current?.let { webRef?.evaluateJavascript(YouTubePage.put(it.videoId), null) }
        } else {
            failed = true
        }
    }

    // Timeouts: 20s for player ready, 45s for video start
    LaunchedEffect(currentIndex, ready, failed) {
        if (failed) return@LaunchedEffect
        val timeout = if (ready) 45_000L else 20_000L
        delay(timeout)
        if (!queue.playing && !failed) {
            if (ready) {
                if (queue.refuse()) {
                    currentIndex = queue.at
                    queue.current?.let { webRef?.evaluateJavascript(YouTubePage.put(it.videoId), null) }
                } else {
                    failed = true
                }
            } else {
                failed = true
            }
        }
    }

    val ytView: @Composable (Modifier) -> Unit = { mod ->
        if (card.app) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = mod.background(Color.Black),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = words.say("app_note"),
                        fontFamily = StubsFonts.Barlow,
                        fontSize = 14.sp,
                        color = StubsColors.EyebrowLeague,
                    )
                    Spacer(Modifier.height(14.dp))
                    currentItem?.let { item ->
                        PaperPill(
                            text = brand.alwaysWord("open_app"),
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            onClick = { onOpenYouTube(item) },
                        )
                    }
                }
            }
        } else {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        webViewClient = WebViewClient()
                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun post(kind: String, value: String) {
                                    post {
                                        when (YouTubeEvent.parse(kind, value)) {
                                            YouTubeEvent.Ready -> ready = true
                                            YouTubeEvent.Playing -> {
                                                ready = true
                                                queue.played()
                                            }
                                            YouTubeEvent.Ended -> if (queue.ended()) {
                                                currentIndex = queue.at
                                                queue.current?.let { evaluateJavascript(YouTubePage.put(it.videoId), null) }
                                            }
                                            YouTubeEvent.Refused -> {
                                                if (queue.refuse()) {
                                                    currentIndex = queue.at
                                                    queue.current?.let { evaluateJavascript(YouTubePage.put(it.videoId), null) }
                                                } else {
                                                    failed = true
                                                }
                                            }
                                            YouTubeEvent.Broken -> failed = true
                                            else -> Unit
                                        }
                                    }
                                }
                            },
                            "StubsYT",
                        )
                        val origin = YouTubePage.origin(ctx.packageName)
                        val firstId = queue.current?.videoId.orEmpty()
                        loadDataWithBaseURL(origin, YouTubePage.html(firstId, origin), "text/html", "utf-8", null)
                        webRef = this
                        onWebViewReady(this)
                    }
                },
                modifier = mod.background(Color.Black),
            )
        }
    }

    val nextGame = remember(games, now) { onNext(games, now) }

    if (landscape) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize().background(Color.Black).padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Box(modifier = Modifier.fillMaxHeight().weight(1f), contentAlignment = Alignment.Center) {
                ytView(Modifier.fillMaxHeight().aspectRatio(16f / 9f))
            }
            Spacer(Modifier.width(12.dp))
            if (kickOffPrompt != null) {
                val ko = kickOffPrompt!!
                KickOffCard(
                    game = ko,
                    brand = brand,
                    onWatch = { onWatchGame(ko) },
                    onKeep = { kickOffPrompt = null },
                    modifier = Modifier.width(240.dp),
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxHeight().width(56.dp).padding(vertical = 12.dp),
                ) {
                    GlassCircleButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        onClick = onClose,
                    )
                    GlassCircleButton(
                        icon = Icons.Rounded.SkipNext,
                        contentDescription = "Next video",
                        onClick = { skipNext() },
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(StubsColors.Bg)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top YouTube picture — zero overlays!
            ytView(Modifier.fillMaxWidth().aspectRatio(16f / 9f))

            // Stubs header & controls below the frame
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Slashes(count = 3, height = 9.dp)
                        Text(
                            text = card.league.uppercase(),
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = StubsColors.EyebrowLeague,
                        )
                    }
                    Text(
                        text = currentItem?.words ?: card.name,
                        fontFamily = StubsFonts.BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 24.sp,
                        color = StubsColors.Paper,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassCircleButton(
                        icon = Icons.Rounded.SkipNext,
                        contentDescription = brand.alwaysWord("skip"),
                        onClick = { skipNext() },
                    )
                    GlassCircleButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        onClick = onClose,
                    )
                }
            }

            if (failed && currentItem != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .smokedSurface(shape = RoundedCornerShape(16.dp))
                        .padding(16.dp),
                ) {
                    Text(
                        text = brand.alwaysWord("refused"),
                        fontFamily = StubsFonts.Barlow,
                        fontSize = 14.sp,
                        color = StubsColors.Paper,
                    )
                    Spacer(Modifier.height(10.dp))
                    PaperPill(
                        text = brand.alwaysWord("open_app"),
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        height = 38.dp,
                        onClick = { onOpenYouTube(currentItem) },
                    )
                }
            }

            kickOffPrompt?.let { ko ->
                KickOffCard(
                    game = ko,
                    brand = brand,
                    onWatch = { onWatchGame(ko) },
                    onKeep = { kickOffPrompt = null },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }

            // Up next queue
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(queue.items) { idx, item ->
                    val active = idx == currentIndex
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .smokedSurface(
                                shape = RoundedCornerShape(14.dp),
                                elevation = if (active) 8.dp else 3.dp,
                                highlightColor = if (active) StubsColors.Red else null,
                            )
                            .stubsPressScale(pressedScale = 0.97f, onClick = { loadItem(idx) })
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = if (active) StubsColors.Red else StubsColors.Muted,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.words,
                                fontFamily = StubsFonts.Barlow,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = StubsColors.Paper,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            item.minutes?.let { m ->
                                Text(
                                    text = onTime(m),
                                    fontFamily = StubsFonts.Barlow,
                                    fontSize = 11.sp,
                                    color = StubsColors.Muted,
                                )
                            }
                        }
                    }
                }
            }

            // Next game countdown card at the bottom
            nextGame?.kickoff?.let { k ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .smokedSurface(shape = RoundedCornerShape(16.dp), elevation = 8.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = brand.phoneWord("next_game").uppercase(),
                            fontFamily = StubsFonts.Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            color = StubsColors.Muted,
                        )
                        Text(
                            text = onGame(nextGame, brand),
                            fontFamily = StubsFonts.BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = StubsColors.Paper,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = onCountdown(now, k),
                        fontFamily = StubsFonts.BarlowCondensed,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = StubsColors.Red,
                    )
                }
            }
        }
    }
}

@Composable
fun KickOffCard(
    game: Game,
    brand: BrandConfig,
    onWatch: () -> Unit,
    onKeep: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .smokedSurface(
                shape = RoundedCornerShape(18.dp),
                elevation = 12.dp,
                highlightColor = StubsColors.Red,
            )
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Slashes(count = 3, height = 9.dp)
            Text(
                text = brand.alwaysWord("on_now").uppercase(),
                fontFamily = StubsFonts.Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = StubsColors.Red,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = onGame(game, brand),
            fontFamily = StubsFonts.BarlowCondensed,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 22.sp,
            color = StubsColors.Paper,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PaperPill(
                text = brand.alwaysWord("watch_game"),
                icon = Icons.Rounded.PlayArrow,
                height = 38.dp,
                modifier = Modifier.weight(1f),
                onClick = onWatch,
            )
            GlassPill(
                text = brand.alwaysWord("keep_this"),
                height = 38.dp,
                onClick = onKeep,
            )
        }
    }
}
