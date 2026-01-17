package com.example.orchardhenbound.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.orchardhenbound.R
import com.example.orchardhenbound.utils.clickableNoRipple

val BalooFontFamily = FontFamily(
    Font(resId = R.font.baloo_regular, weight = FontWeight.W400)
)

@Composable
fun CustomButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes backgroundRes: Int = R.drawable.btn_primary_bg,
    width: Dp = 260.dp,
    height: Dp = 80.dp,
    fontFamily: FontFamily = BalooFontFamily,
    fontSize: TextUnit = 28.sp,
    strokeWidth: Float = 6f,
    fillColor: Color = Color.White,
    fillBrush: Brush? = null,
    strokeColor: Color = Color(0xFF002D45),
    textOffsetX: Dp = 0.dp,
    textOffsetY: Dp = (-1).dp
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clickableNoRipple(onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        StrokeText(
            text = text,
            fontFamily = fontFamily,
            fontSize = fontSize,
            fillColor = fillColor,
            fillBrush = fillBrush,
            strokeColor = strokeColor,
            strokeWidth = strokeWidth,
            modifier = Modifier.offset(x = textOffsetX, y = textOffsetY)
        )
    }
}

@Composable
fun StrokeText(
    text: String,
    fontFamily: FontFamily,
    fontSize: TextUnit,
    fillColor: Color = Color.White,
    fillBrush: Brush? = null,
    strokeColor: Color = Color(0xFF002D45),
    strokeWidth: Float,
    modifier: Modifier = Modifier
) {
    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontSize = fontSize,
        lineHeight = fontSize,
        fontWeight = FontWeight.W400,
        textAlign = TextAlign.Center
    )

    val fillStyle =
        if (fillBrush != null) baseStyle.copy(brush = fillBrush)
        else baseStyle.copy(color = fillColor)

    Box(modifier = modifier) {
        Text(
            text = text,
            style = baseStyle.copy(
                color = strokeColor,
                drawStyle = Stroke(width = strokeWidth, join = StrokeJoin.Round)
            )
        )
        Text(
            text = text,
            style = fillStyle
        )
    }
}

@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    @DrawableRes icon: Int = R.drawable.btn_back
) {
    Image(
        painter = painterResource(id = icon),
        contentDescription = "Back button",
        modifier = modifier
            .size(size)
            .clickableNoRipple(onClick),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun FullScreenBackground(
    @DrawableRes backgroundRes: Int,
    contentDescription: String? = null
) {
    Image(
        painter = painterResource(id = backgroundRes),
        contentDescription = contentDescription,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
}
