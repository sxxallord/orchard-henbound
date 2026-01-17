package com.example.orchardhenbound.presentation.game

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.orchardhenbound.R
import com.example.orchardhenbound.domain.model.FallingItem
import com.example.orchardhenbound.domain.model.ItemType
import com.example.orchardhenbound.presentation.components.FullScreenBackground
import com.example.orchardhenbound.presentation.game.components.GameOverOverlay
import com.example.orchardhenbound.presentation.game.components.HeartsRow
import com.example.orchardhenbound.presentation.game.components.PauseOverlay
import com.example.orchardhenbound.presentation.game.components.ScorePlate
import com.example.orchardhenbound.utils.clickableNoRipple
import com.example.orchardhenbound.utils.getDrawableRes
import com.example.orchardhenbound.utils.offsetPx
import com.example.orchardhenbound.utils.overlaps
import kotlinx.coroutines.isActive
import kotlin.random.Random

private const val MAX_LIVES = 3
private const val SPAWN_INTERVAL_SEC = 0.65f
private const val GOOD_ITEM_PROBABILITY = 0.75f

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onExitToMenu: () -> Unit,
    @DrawableRes backgroundRes: Int = R.drawable.bg_game
) {
    var isPaused by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }
    var lives by remember { mutableIntStateOf(MAX_LIVES) }
    var score by remember { mutableIntStateOf(0) }
    val items = remember { mutableStateListOf<FallingItem>() }

    var playerX by remember { mutableStateOf(0f) }
    var facingRight by remember { mutableStateOf(true) }
    var backPressCount by remember { mutableStateOf(0) }

    // Auto-pause when app is backgrounded
    LifecyclePauseObserver(
        isGameScreen = true,
        onAppBackgrounded = { 
            if (!isGameOver) {
                isPaused = true
            }
        }
    )

    // Back button handler
    BackHandler(enabled = !isGameOver) {
        if (!isPaused) {
            isPaused = true
            backPressCount = 1
        } else if (backPressCount == 1) {
            // Save score when exiting from pause
            if (score > 0) {
                viewModel.saveScoreValue(score)
            }
            onExitToMenu()
        }
    }

    // Reset back press count when resuming
    LaunchedEffect(isPaused) {
        if (!isPaused) {
            backPressCount = 0
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()
        val itemSizeDp = 46.dp
        val itemSizePx = with(density) { itemSizeDp.toPx() }

        val baseW = 412f
        val baseH = 892f
        val playerWidthDp = 69.dp
        val playerHeightDp = 100.dp
        val playerWidthPx = with(density) { playerWidthDp.toPx() }
        val playerHeightPx = with(density) { playerHeightDp.toPx() }
        val playerY = hPx * (699f / baseH)

        LaunchedEffect(wPx, playerWidthPx) {
            playerX = (wPx * (34f / baseW))
                .coerceIn(0f, (wPx - playerWidthPx).coerceAtLeast(0f))
        }

        // Background
        FullScreenBackground(
            backgroundRes = backgroundRes,
            contentDescription = "Game background"
        )

        // Falling items (rendered first to be behind UI)
        items.forEach { item ->
            Image(
                painter = painterResource(id = item.type.getDrawableRes()),
                contentDescription = null,
                modifier = Modifier
                    .size(itemSizeDp)
                    .offsetPx(item.xPx, item.yPx),
                contentScale = ContentScale.Fit
            )
        }

        // Pause button
        Image(
            painter = painterResource(id = R.drawable.btn_pause),
            contentDescription = "Pause button",
            modifier = Modifier
                .padding(start = 18.dp, top = 52.dp)
                .size(width = 57.dp, height = 60.dp)
                .clickableNoRipple {
                    if (!isGameOver && !isPaused) {
                        isPaused = true
                    }
                },
            contentScale = ContentScale.Fit
        )

        // Lives hearts
        HeartsRow(
            lives = lives,
            maxLives = MAX_LIVES,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 18.dp, top = 58.dp)
        )

        // Score display
        ScorePlate(
            score = score,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 140.dp)
        )

        // Player character
        Box(
            modifier = Modifier
                .size(playerWidthDp, playerHeightDp)
                .offsetPx(playerX, playerY)
                .pointerInput(isPaused, isGameOver, wPx) {
                    if (isPaused || isGameOver) return@pointerInput
                    detectDragGestures { _, dragAmount ->
                        if (dragAmount.x > 0.5f) facingRight = true
                        else if (dragAmount.x < -0.5f) facingRight = false

                        val next = playerX + dragAmount.x
                        playerX = next.coerceIn(0f, (wPx - playerWidthPx).coerceAtLeast(0f))
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(
                    id = if (facingRight) R.drawable.player_right else R.drawable.player_left
                ),
                contentDescription = "Player character",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }

        // Game loop - original logic
        LaunchedEffect(isPaused, isGameOver) {
            if (isPaused || isGameOver) return@LaunchedEffect

            var lastTimeNs = 0L
            var spawnAcc = 0f

            while (isActive) {
                val t = withFrameNanos { it }
                if (lastTimeNs == 0L) lastTimeNs = t
                val dt = (t - lastTimeNs) / 1_000_000_000f
                lastTimeNs = t

                // Spawn new items
                spawnAcc += dt
                if (spawnAcc >= SPAWN_INTERVAL_SEC) {
                    spawnAcc = 0f

                    val type = if (Random.nextFloat() < GOOD_ITEM_PROBABILITY) {
                        when (Random.nextInt(5)) {
                            0 -> ItemType.GOOD_1
                            1 -> ItemType.GOOD_2
                            2 -> ItemType.GOOD_3
                            3 -> ItemType.GOOD_4
                            else -> ItemType.GOOD_5
                        }
                    } else {
                        if (Random.nextBoolean()) ItemType.BAD_1 else ItemType.BAD_2
                    }

                    val x = Random.nextFloat() * (wPx - itemSizePx)
                    val speed = 250f + Random.nextFloat() * 220f

                    items.add(
                        FallingItem(
                            id = System.nanoTime(),
                            type = type,
                            xPx = x,
                            yPx = -itemSizePx,
                            speedPxPerSec = speed
                        )
                    )
                }

                // Update item positions
                val toRemove = mutableListOf<FallingItem>()
                items.forEach { item ->
                    val newY = item.yPx + item.speedPxPerSec * dt

                    if (newY > hPx) {
                        toRemove.add(item)
                    } else {
                        val idx = items.indexOf(item)
                        if (idx >= 0) {
                            items[idx] = item.copy(yPx = newY)
                        }
                    }
                }
                items.removeAll(toRemove)

                // Check collisions
                val collidedItems = items.filter { item ->
                    item.overlaps(playerX, playerY, playerWidthPx, playerHeightPx, itemSizePx)
                }

                collidedItems.forEach { item ->
                    items.remove(item)

                    when (item.type) {
                        ItemType.GOOD_1, ItemType.GOOD_2, ItemType.GOOD_3,
                        ItemType.GOOD_4, ItemType.GOOD_5 -> {
                            score++
                        }
                        ItemType.BAD_1, ItemType.BAD_2 -> {
                            lives--
                            if (lives <= 0) {
                                isGameOver = true
                            }
                        }
                    }
                }
            }
        }

        // Overlays
        if (isPaused && !isGameOver) {
            PauseOverlay(
                onResume = { 
                    isPaused = false
                    backPressCount = 0
                },
                onExit = {
                    // Save score when exiting from pause
                    if (score > 0) {
                        viewModel.saveScoreValue(score)
                    }
                    onExitToMenu()
                }
            )
        }

        if (isGameOver) {
            GameOverOverlay(
                score = score,
                onPlayAgain = {
                    // Save score when playing again
                    if (score > 0) {
                        viewModel.saveScoreValue(score)
                    }

                    lives = MAX_LIVES
                    score = 0
                    items.clear()
                    isGameOver = false
                    isPaused = false
                    facingRight = true
                    playerX = (wPx * (34f / baseW))
                        .coerceIn(0f, (wPx - playerWidthPx).coerceAtLeast(0f))
                    backPressCount = 0
                },
                onExit = { 
                    // Save score when exiting from game over
                    if (score > 0) {
                        viewModel.saveScoreValue(score)
                    }
                    onExitToMenu() 
                }
            )
        }
    }
}

@Composable
private fun LifecyclePauseObserver(
    isGameScreen: Boolean,
    onAppBackgrounded: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, isGameScreen) {
        val observer = LifecycleEventObserver { _, event ->
            if (!isGameScreen) return@LifecycleEventObserver

            when (event) {
                Lifecycle.Event.ON_STOP -> onAppBackgrounded()
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}
