package com.hannes.stubs.phone

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.hannes.stubs.phone.ui.root.RootScreen
import com.hannes.stubs.phone.ui.theme.StubsColors
import com.hannes.stubs.phone.ui.theme.StubsTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        val app = application as StubsApp
        handleIntent(intent, app)

        setContent {
            StubsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = StubsColors.Bg,
                ) {
                    RootScreen(viewModel = app.appViewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent, application as StubsApp)
    }

    private fun handleIntent(intent: Intent?, app: StubsApp) {
        intent?.getStringExtra(com.hannes.stubs.phone.core.LiveCountdownManager.EXTRA_OPEN_GAME)?.let { gid ->
            app.appViewModel.openGameById(gid)
        }
        val data = intent?.data ?: return
        app.appViewModel.handleIncomingUri(data)
    }
}
