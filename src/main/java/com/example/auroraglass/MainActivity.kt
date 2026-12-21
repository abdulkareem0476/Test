package com.example.auroraglass

import androidx.compose.animation.animateColorAsState
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import java.lang.Math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.input.pointer.pointerInput

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.TRANSPARENT

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContent {
            AuroraGlassTheme {
                AuroraGlassScreen()
            }
        }
    }
}

private data class Palette(
    val bgTop: Color,
    val bgBottom: Color,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val accent: Color,
    val cardTint: Color,
    val text: Color = Color(0xFFF4F6FF)
)

private val AuroraPalette = Palette(
    bgTop = Color(0xFF050814),
    bgBottom = Color(0xFF0B1024),
    primary = Color(0xFF6D5BFF),
    secondary = Color(0xFF00D4FF),
    tertiary = Color(0xFFFF4FD8),
    accent = Color(0xFF9BFFDF),
    cardTint = Color(0xFFB8C7FF)
)

private val SunsetPalette = Palette(
    bgTop = Color(0xFF1A0B12),
    bgBottom = Color(0xFF0B0610),
    primary = Color(0xFFFF6B6B),
    secondary = Color(0xFFFFB86B),
    tertiary = Color(0xFFFF3CAC),
    accent = Color(0xFFFFE29A),
    cardTint = Color(0xFFFFD9C7)
)

@Composable
private fun AuroraGlassTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF8B7BFF),
            secondary = Color(0xFF42E8FF),
            background = Color(0xFF050814),
            surface = Color(0xFF101528),
            onBackground = Color(0xFFF4F6FF),
            onSurface = Color(0xFFF4F6FF)
        ),
        content = content
    )
}

@Composable
private fun AuroraGlassScreen() {
    var sunset by remember { mutableStateOf(false) }
    var blurStrength by remember { mutableStateOf(0.65f) }
    var selectedTile by remember { mutableStateOf(1) }
    var selectedTab by remember { mutableStateOf(0) }
    var heroExpanded by remember { mutableStateOf(false) }

    val palette = if (sunset) SunsetPalette else AuroraPalette

    val bgTop by animateColorAsState(palette.bgTop, tween(900), label = "bgTop")
    val bgBottom by animateColorAsState(palette.bgBottom, tween(900), label = "bgBottom")
    val primary by animateColorAsState(palette.primary, tween(900), label = "primary")
    val secondary by animateColorAsState(palette.secondary, tween(900), label = "secondary")
    val tertiary by animateColorAsState(palette.tertiary, tween(900), label = "tertiary")
    val accent by animateColorAsState(palette.accent, tween(900), label = "accent")
    val cardTint by animateColorAsState(palette.cardTint, tween(900), label = "cardTint")

    val infinite = rememberInfiniteTransition(label = "aurora")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Box(Modifier.fillMaxSize()) {
        AuroraBackground(
            bgTop = bgTop,
            bgBottom = bgBottom,
            primary = primary,
            secondary = secondary,
            tertiary = tertiary,
            accent = accent,
            phase = phase,
            blurStrength = blurStrength
        )

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            TopBar(
                sunset = sunset,
                onChange = { sunset = it },
                primary = primary,
                secondary = secondary,
                accent = accent,
                text = palette.text
            )

            Spacer(Modifier.height(18.dp))

            HeroCard(
                primary = primary,
                secondary = secondary,
                accent = accent,
                cardTint = cardTint,
                text = palette.text,
                expanded = heroExpanded,
                onToggle = { heroExpanded = !heroExpanded }
            )

            Spacer(Modifier.height(14.dp))

            QuickTiles(
                selected = selectedTile,
                onSelect = { selectedTile = it },
                accent = primary,
                cardTint = cardTint,
                text = palette.text
            )

            Spacer(Modifier.height(14.dp))

            AtmosphereCard(
                primary = primary,
                secondary = secondary,
                accent = accent,
                cardTint = cardTint,
                text = palette.text
            )

            Spacer(Modifier.height(14.dp))

            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                tint = cardTint
            ) {
                BlurControl(
                    value = blurStrength,
                    onChange = { blurStrength = it },
                    primary = primary,
                    secondary = secondary,
                    text = palette.text
                )
            }

            Spacer(Modifier.height(130.dp))
        }

        BottomDock(
            selected = selectedTab,
            onSelect = { selectedTab = it },
            accent = accent,
            cardTint = cardTint,
            text = palette.text,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun AuroraBackground(
    bgTop: Color,
    bgBottom: Color,
    primary: Color,
    secondary: Color,
    tertiary: Color,
    accent: Color,
    phase: Float,
    blurStrength: Float
) {
    val blurRadius = (16f + 84f * blurStrength.coerceIn(0f, 1f)).dp

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val cx1 = w * (0.18f + 0.08f * sin(phase))
            val cy1 = h * (0.14f + 0.04f * cos(phase))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.60f), Color.Transparent),
                    center = Offset(cx1, cy1),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(cx1, cy1)
            )

            val cx2 = w * (0.86f + 0.06f * cos(phase * 0.8f))
            val cy2 = h * (0.28f + 0.06f * sin(phase * 0.9f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondary.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(cx2, cy2),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(cx2, cy2)
            )

            val cx3 = w * (0.50f + 0.10f * sin(phase * 0.6f))
            val cy3 = h * (0.82f + 0.05f * cos(phase * 0.7f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tertiary.copy(alpha = 0.38f), Color.Transparent),
                    center = Offset(cx3, cy3),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(cx3, cy3)
            )
        }

        Box(
            Modifier
                .align(Alignment.TopStart)
                .size(520.dp, 220.dp)
                .graphicsLayer {
                    translationX = -140.dp.toPx() + 50.dp.toPx() * sin(phase * 0.7f)
                    translationY = 30.dp.toPx() + 30.dp.toPx() * cos(phase * 0.9f)
                    rotationZ = -18f + 8f * sin(phase * 0.5f)
                }
                .blur(blurRadius, BlurredEdgeTreatment.Unbounded)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            primary.copy(alpha = 0.55f),
                            secondary.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(480.dp, 200.dp)
                .graphicsLayer {
                    translationX = 120.dp.toPx() + 40.dp.toPx() * cos(phase * 0.6f)
                    translationY = -40.dp.toPx() + 30.dp.toPx() * sin(phase * 0.8f)
                    rotationZ = 22f + 8f * cos(phase * 0.4f)
                }
                .blur(blurRadius, BlurredEdgeTreatment.Unbounded)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            tertiary.copy(alpha = 0.45f),
                            accent.copy(alpha = 0.28f),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.08f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.38f)
                        )
                    )
                )
        )
    }
}

@Composable
private fun TopBar(
    sunset: Boolean,
    onChange: (Boolean) -> Unit,
    primary: Color,
    secondary: Color,
    accent: Color,
    text: Color
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "AURORA GLASS",
                fontSize = 11.sp,
                letterSpacing = 2.2.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Good evening",
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = text
            )
        }

        ThemeToggle(
            sunset = sunset,
            onChange = onChange,
            primary = primary,
            secondary = secondary,
            text = text
        )
    }
}

@Composable
private fun ThemeToggle(
    sunset: Boolean,
    onChange: (Boolean) -> Unit,
    primary: Color,
    secondary: Color,
    text: Color
) {
    val source = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    val indicator by animateFloatAsState(
        targetValue = if (sunset) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
        label = "themeIndicator"
    )

    GlassSurface(
        modifier = Modifier
            .width(132.dp)
            .height(44.dp)
            .pressScale(source)
            .clickable(interactionSource = source, indication = null) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onChange(!sunset)
            },
        shape = RoundedCornerShape(22.dp),
        tint = Color.White,
        contentPadding = PaddingValues(4.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.5f)
                    .graphicsLayer { translationX = indicator * size.width }
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                primary.copy(alpha = 0.60f),
                                secondary.copy(alpha = 0.45f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.45f),
                        RoundedCornerShape(18.dp)
                    )
            )

            Row(
                Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Aurora",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = text.copy(alpha = if (sunset) 0.55f else 1f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Sunset",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = text.copy(alpha = if (sunset) 1f else 0.55f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun HeroCard(
    primary: Color,
    secondary: Color,
    accent: Color,
    cardTint: Color,
    text: Color,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current

    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(source)
            .clickable(interactionSource = source, indication = null) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggle()
            },
        shape = RoundedCornerShape(34.dp),
        tint = cardTint,
        contentPadding = PaddingValues(22.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "DAILY FOCUS",
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Spacer(Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "42",
                            fontSize = 64.sp,
                            lineHeight = 64.sp,
                            fontWeight = FontWeight.Bold,
                            color = text
                        )
                        Text(
                            text = " min",
                            fontSize = 18.sp,
                            color = text.copy(alpha = 0.65f),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }

                    Text(
                        text = "Deep work · 3 sessions",
                        fontSize = 13.sp,
                        color = text.copy(alpha = 0.55f)
                    )
                }

                FocusRing(
                    primary = primary,
                    secondary = secondary,
                    accent = accent,
                    text = text
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(240)) + expandVertically(tween(300)),
                exit = fadeOut(tween(160)) + shrinkVertically(tween(220))
            ) {
                Column {
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "Protect the next 90 minutes. The world can wait.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = text.copy(alpha = 0.72f)
                    )
                    Spacer(Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatChip("Streak", "7 days", accent, text)
                        StatChip("Best", "92%", accent, text)
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusRing(
    primary: Color,
    secondary: Color,
    accent: Color,
    text: Color
) {
    val infinite = rememberInfiniteTransition(label = "focusRing")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        Modifier.size(118.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = rotation
                    scaleX = pulse
                    scaleY = pulse
                }
        ) {
            val stroke = 11.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)

            drawArc(
                color = Color.White.copy(alpha = 0.10f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    listOf(primary, secondary, accent, primary)
                ),
                startAngle = -90f,
                sweepAngle = 286f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "42",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = text
            )
            Text(
                text = "min",
                fontSize = 10.sp,
                color = text.copy(alpha = 0.55f)
            )
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    accent: Color,
    text: Color
) {
    val shape = RoundedCornerShape(14.dp)

    Column(
        Modifier
            .clip(shape)
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = text
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = text.copy(alpha = 0.55f)
        )
    }
}

@Composable
private fun QuickTiles(
    selected: Int,
    onSelect: (Int) -> Unit,
    accent: Color,
    cardTint: Color,
    text: Color
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickTile(
            modifier = Modifier.weight(1f),
            glyph = "◐",
            title = "Breath",
            subtitle = "4-7-8",
            selected = selected == 0,
            accent = accent,
            cardTint = cardTint,
            text = text
        ) { onSelect(0) }

        QuickTile(
            modifier = Modifier.weight(1f),
            glyph = "≈",
            title = "Flow",
            subtitle = "Deep",
            selected = selected == 1,
            accent = accent,
            cardTint = cardTint,
            text = text
        ) { onSelect(1) }

        QuickTile(
            modifier = Modifier.weight(1f),
            glyph = "☾",
            title = "Sleep",
            subtitle = "Delta",
            selected = selected == 2,
            accent = accent,
            cardTint = cardTint,
            text = text
        ) { onSelect(2) }
    }
}

@Composable
private fun QuickTile(
    modifier: Modifier,
    glyph: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    cardTint: Color,
    text: Color,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val tint by animateColorAsState(
        targetValue = if (selected) accent else cardTint,
        animationSpec = tween(300),
        label = "tileTint"
    )

    GlassSurface(
        modifier = modifier
            .pressScale(source)
            .clickable(
                interactionSource = source,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(24.dp),
        tint = tint,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = glyph,
                fontSize = 23.sp,
                color = if (selected) text else text.copy(alpha = 0.65f)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = text,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = text.copy(alpha = 0.55f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AtmosphereCard(
    primary: Color,
    secondary: Color,
    accent: Color,
    cardTint: Color,
    text: Color
) {
    var expanded by remember { mutableStateOf(true) }
    val source = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "chevron"
    )

    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.75f,
                    stiffness = 350f
                )
            )
            .pressScale(source)
            .clickable(interactionSource = source, indication = null) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                expanded = !expanded
            },
        shape = RoundedCornerShape(28.dp),
        tint = cardTint,
        contentPadding = PaddingValues(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "ATMOSPHERE",
                        fontSize = 10.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tonight's soundscape",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = text
                    )
                    Text(
                        text = "Binaural · Rain · Drone",
                        fontSize = 11.sp,
                        color = text.copy(alpha = 0.55f)
                    )
                }

                Text(
                    text = "⌄",
                    fontSize = 24.sp,
                    color = text.copy(alpha = 0.8f),
                    modifier = Modifier.graphicsLayer {
                        rotationZ = chevronRotation
                    }
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(240)) + expandVertically(tween(300)),
                exit = fadeOut(tween(160)) + shrinkVertically(tween(220))
            ) {
                Column {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "A slow, low-frequency wash designed to lower mental noise. Tap the dock to mix layers.",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = text.copy(alpha = 0.68f)
                    )
                    Spacer(Modifier.height(14.dp))
                    EqualizerBars(primary, secondary, accent)
                }
            }
        }
    }
}

@Composable
private fun EqualizerBars(
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val transition = rememberInfiniteTransition(label = "equalizer")

    Row(
        Modifier
            .fillMaxWidth()
            .height(54.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        repeat(7) { index ->
            EqualizerBar(
                index = index,
                transition = transition,
                primary = primary,
                secondary = secondary,
                accent = accent,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun EqualizerBar(
    index: Int,
    transition: InfiniteTransition,
    primary: Color,
    secondary: Color,
    accent: Color,
    modifier: Modifier
) {
    val amplitude by transition.animateFloat(
        initialValue = 0.22f + 0.04f * index,
        targetValue = 0.90f - 0.05f * index,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 520 + index * 80,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar$index"
    )

    Canvas(modifier) {
        val barWidth = size.width
        val h = size.height * amplitude

        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(primary, secondary, accent)
            ),
            topLeft = Offset(0f, size.height - h),
            size = Size(barWidth, h),
            cornerRadius = CornerRadius(barWidth / 2f)
        )
    }
}

@Composable
private fun BlurControl(
    value: Float,
    onChange: (Float) -> Unit,
    primary: Color,
    secondary: Color,
    text: Color
) {
    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BLUR INTENSITY",
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold,
                color = text.copy(alpha = 0.65f)
            )
            Text(
                text = "${(value * 100).roundToInt()}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = text
            )
        }

        Spacer(Modifier.height(8.dp))

        LiquidSlider(
            value = value,
            onValueChange = onChange,
            primary = primary,
            secondary = secondary
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LiquidSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    primary: Color,
    secondary: Color
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val thumbScale by animateFloatAsState(
        targetValue = if (pressed) 1.25f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "thumbScale"
    )
    val fill by animateFloatAsState(
        targetValue = value.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f),
        label = "fill"
    )

    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    onValueChange((down.position.x / size.width).coerceIn(0f, 1f))
                    down.consume()

                    drag(down.id) { change ->
                        onValueChange(
                            (change.position.x / size.width).coerceIn(0f, 1f)
                        )
                        change.consume()
                    }
                }
            }
    ) {
        val density = LocalDensity.current
        val thumbPx = with(density) { 44.dp.toPx() }
        val widthPx = constraints.maxWidth.toFloat()

        Canvas(Modifier.fillMaxSize()) {
            val trackHeight = 14.dp.toPx()
            val cy = size.height / 2f
            val radius = CornerRadius(trackHeight / 2f)

            drawRoundRect(
                color = Color.White.copy(alpha = 0.10f),
                topLeft = Offset(0f, cy - trackHeight / 2f),
                size = Size(size.width, trackHeight),
                cornerRadius = radius
            )

            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(primary, secondary)
                ),
                topLeft = Offset(0f, cy - trackHeight / 2f),
                size = Size(size.width * fill, trackHeight),
                cornerRadius = radius
            )
        }

        Box(
            Modifier
                .offset {
                    IntOffset(
                        ((widthPx - thumbPx) * fill).roundToInt(),
                        0
                    )
                }
                .size(44.dp)
                .graphicsLayer {
                    scaleX = thumbScale
                    scaleY = thumbScale
                }
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color.White,
                            Color.White.copy(alpha = 0.85f)
                        )
                    )
                )
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.9f),
                    CircleShape
                )
        )
    }
}

@Composable
private fun BottomDock(
    selected: Int,
    onSelect: (Int) -> Unit,
    accent: Color,
    cardTint: Color,
    text: Color,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        "Home" to "◉",
        "Sound" to "♪",
        "Stats" to "≡"
    )

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        shape = RoundedCornerShape(30.dp),
        tint = cardTint,
        contentPadding = PaddingValues(8.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, (label, glyph) ->
                val isSelected = selected == index
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) text else text.copy(alpha = 0.50f),
                    animationSpec = tween(250),
                    label = "dockColor"
                )
                val background by animateColorAsState(
                    targetValue = if (isSelected) accent.copy(alpha = 0.16f) else Color.Transparent,
                    animationSpec = tween(250),
                    label = "dockBg"
                )

                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(background)
                        .clickable { onSelect(index) }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = glyph,
                        fontSize = 20.sp,
                        color = contentColor
                    )
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        color = contentColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun Modifier.pressScale(source: MutableInteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = 700f
        ),
        label = "pressScale"
    )

    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
private fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    tint: Color,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.55f),
            Color.White.copy(alpha = 0.10f),
            tint.copy(alpha = 0.45f)
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = 18.dp,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.22f),
                spotColor = Color.Black.copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        tint.copy(alpha = 0.26f),
                        tint.copy(alpha = 0.10f),
                        Color(0xFF05070D).copy(alpha = 0.22f)
                    )
                )
            )
            .border(1.dp, borderBrush, shape)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.70f),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            Modifier.padding(contentPadding),
            content = content
        )
    }
}
