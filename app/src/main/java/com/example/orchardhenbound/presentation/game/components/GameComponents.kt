package com.example.orchardhenbound.presentation.game.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.orchardhenbound.R
import com.example.orchardhenbound.presentation.components.BalooFontFamily
import com.example.orchardhenbound.presentation.components.CustomButton
import com.example.orchardhenbound.presentation.components.FullScreenBackground
import com.example.orchardhenbound.utils.clickableNoRipple
import kotlin.math.min

private val PlateTop = Color(0xFFFFF9E7)
private val PlateBottom = Color(0xFFFFEBBE)
private val BorderColor = Color(0xFF002D45)
private val ScoreTextTop = Color(0xFFFFE154)
private val ScoreTextBottom = Color(0xFFFFB52C)

@Composable
fun HeartsRow(
    lives: Int,
    maxLives: Int = 3,
    heartSize: Dp = 28.dp,
    gap: Dp = 6.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(maxLives) { i ->
            val resId = if (i < lives) R.drawable.ic_heart_full else R.drawable.ic_heart_empty
            Image(
                painter = painterResource(id = resId),
                contentDescription = if (i < lives) "Heart filled" else "Heart empty",
                modifier = Modifier.size(heartSize),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
fun ScorePlate(
    score: Int,
    modifier: Modifier = Modifier,
    width: Dp = 120.dp,
    height: Dp = 40.dp,
    fontSize: TextUnit = 32.sp,
    strokeWidthPx: Float = 3.8f,
    @DrawableRes backgroundRes: Int = R.drawable.bg_score_plate
) {
    val textBrush = Brush.verticalGradient(listOf(ScoreTextTop, ScoreTextBottom))
    val baseStyle = TextStyle(
        fontFamily = BalooFontFamily,
        fontSize = fontSize,
        lineHeight = fontSize,
        fontWeight = FontWeight.W400,
        textAlign = TextAlign.Center
    )

    Box(
        modifier = modifier.size(width = width, height = height),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        Text(
            text = score.toString(),
            style = baseStyle.copy(
                color = BorderColor,
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round)
            )
        )
        Text(
            text = score.toString(),
            style = baseStyle.copy(brush = textBrush)
        )
    }
}

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onExit: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        FullScreenBackground(
            backgroundRes = R.drawable.bg_overlay,
            contentDescription = "Pause overlay background"
        )

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CustomButton(text = "RESUME", onClick = onResume)
            CustomButton(text = "EXIT", onClick = onExit)
        }
    }
}

@Composable
fun GameOverOverlay(
    score: Int,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit
) {
    val baseW = 412f
    val baseH = 892f
    val gameOverW = 280.19f
    val gameOverH = 214f
    val gameOverRatio = gameOverW / gameOverH

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        FullScreenBackground(
            backgroundRes = R.drawable.bg_overlay,
            contentDescription = "Game over overlay background"
        )

        val sx = maxWidth.value / baseW
        val sy = maxHeight.value / baseH
        val s = min(sx, sy)

        fun x(v: Float) = maxWidth * (v / baseW)
        fun y(v: Float) = maxHeight * (v / baseH)

        val titleTop = y(210f)
        val scoreTop = y(450f)
        val btnRowTop = y(556f)
        val rowH = y(60f)
        val gap = x(8f)
        val backW = x(57f)
        val playW = x(220f)
        val playFont = (28f * s).sp
        val playStroke = 7f * s
        val playTextBrush = Brush.linearGradient(listOf(PlateTop, PlateBottom))

        Image(
            painter = painterResource(id = R.drawable.img_game_over),
            contentDescription = "Game Over title",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .absoluteOffset(y = titleTop)
                .width(x(gameOverW))
                .aspectRatio(gameOverRatio),
            contentScale = ContentScale.Fit
        )

        ScorePlate(
            score = score,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .absoluteOffset(y = scoreTop),
            width = x(120f),
            height = y(40f),
            fontSize = (32f * s).sp,
            strokeWidthPx = 3.8f * s
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .absoluteOffset(y = btnRowTop),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            Image(
                painter = painterResource(id = R.drawable.btn_game_over_back),
                contentDescription = "Back to menu button",
                modifier = Modifier
                    .size(width = backW, height = rowH)
                    .clickableNoRipple { onExit() },
                contentScale = ContentScale.Fit
            )

            CustomButton(
                text = "PLAY AGAIN",
                onClick = onPlayAgain,
                backgroundRes = R.drawable.btn_play_again_bg,
                width = playW,
                height = rowH,
                fontFamily = BalooFontFamily,
                fontSize = playFont,
                strokeWidth = playStroke,
                fillBrush = playTextBrush
            )
        }
    }
}
