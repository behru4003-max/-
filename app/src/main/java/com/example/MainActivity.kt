package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GameHudOverlay
import com.example.ui.GameViewModel
import com.example.ui.HangarModal
import com.example.ui.createEmojiPaint
import com.example.ui.createFloatingTextPaint
import com.example.ui.renderCosmicWorld
import com.example.ui.theme.MegaRocketTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            MegaRocketTheme {
                MegaRocketGameScreen()
            }
        }
    }
}

@Composable
fun MegaRocketGameScreen(
    viewModel: GameViewModel = viewModel()
) {
    val engine = viewModel.engine
    val hud by viewModel.hudState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val lifecycleOwner = LocalLifecycleOwner.current

    val emojiPaint = remember { createEmojiPaint() }
    val floatingTextPaint = remember(context) {
        val typeface = try {
            ResourcesCompat.getFont(context, R.font.montserrat)
        } catch (_: Throwable) {
            null
        }
        createFloatingTextPaint(typeface)
    }

    // Save progress automatically when app moves to background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.saveNow()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 60fps Choreographer-synced game loop
    LaunchedEffect(engine) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    engine.step(dt, System.currentTimeMillis())
                }
                lastNanos = frameNanos
            }
        }
    }

    val canvasCd = stringResource(R.string.cd_game_canvas)

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Interactive 60fps Game World Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_canvas")
                .semantics { contentDescription = canvasCd }
                .onSizeChanged { size ->
                    engine.updateViewport(
                        width = size.width.toFloat(),
                        height = size.height.toFloat(),
                        density = density
                    )
                }
                .pointerInput(engine) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        engine.triggerThrust(
                            touchX = down.position.x,
                            touchY = down.position.y,
                            moveHorizontally = true
                        )
                        var lastX = down.position.x
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                                ?: event.changes.firstOrNull()
                            if (change == null || !change.pressed) break
                            val dx = change.position.x - lastX
                            lastX = change.position.x
                            if (dx != 0f) {
                                engine.onHorizontalDrag(dx)
                            }
                            change.consume()
                        }
                    }
                }
        ) {
            // Read frameTick so Compose invalidates only the Canvas draw phase every frame
            val tick = engine.frameTick.longValue
            if (tick >= 0L) {
                renderCosmicWorld(
                    engine = engine,
                    emojiPaint = emojiPaint,
                    floatingTextPaint = floatingTextPaint
                )
            }
        }

        // 2. Cosmic HUD & Controls Overlay
        GameHudOverlay(
            hud = hud,
            onBoostTap = { engine.triggerThrust(moveHorizontally = false) },
            onOpenHangar = { engine.openHangar() },
            onToggleSound = { engine.toggleSound() },
            onReturnToBase = { engine.returnToLaunchpad() }
        )

        // 3. Cosmic Hangar & Upgrades Modal
        AnimatedVisibility(
            visible = hud.isHangarOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            HangarModal(
                hud = hud,
                onDismiss = { engine.closeHangar() },
                onUpgradeMagnet = { engine.upgradeMagnet() },
                onUpgradeBooster = { engine.upgradeBooster() },
                onSelectRocket = { id -> engine.selectRocket(id) },
                onBuyRocket = { id -> engine.buyRocket(id) }
            )
        }
    }
}
