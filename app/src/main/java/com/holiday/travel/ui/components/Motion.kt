package com.holiday.travel.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.holiday.travel.ui.theme.HolidayColors
import com.holiday.travel.ui.theme.Space
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.delay

/** True bila pengguna menyalakan "Kurangi animasi". Semua gerak di file ini tunduk padanya. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Ruang kosong di dasar halaman tab agar isi terakhir tidak tertutup menu kaca. */
val LocalNavInset = staticCompositionLocalOf { 0.dp }

/** Klik dengan efek tekan: mengecil 4% lalu memantul kembali. */
fun Modifier.pressable(enabled: Boolean = true, role: Role? = Role.Button, onClickLabel: String? = null, onClick: () -> Unit) = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val still = LocalReduceMotion.current
    val scale by animateFloatAsState(if (pressed && !still) .96f else 1f, spring(dampingRatio = .45f, stiffness = 700f), label = "tekan")
    graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(source, LocalIndication.current, enabled, onClickLabel, role, onClick)
}

/** Muncul saat masuk layar (naik dan memudar masuk), memudar keluar saat digulir lewat tepi. */
fun Modifier.reveal() = composed {
    if (LocalReduceMotion.current) return@composed this
    val view = LocalView.current
    val edge = with(LocalDensity.current) { 16.dp.toPx() }
    val rise = with(LocalDensity.current) { 28.dp.toPx() }
    var shown by remember { mutableStateOf(false) }
    val p by animateFloatAsState(if (shown) 1f else 0f, tween(380, easing = FastOutSlowInEasing), label = "muncul")
    onGloballyPositioned { c ->
        val b = c.boundsInWindow()
        shown = b.bottom > edge && b.top < view.height - edge
    }.graphicsLayer { alpha = p; translationY = (1 - p) * rise; scaleX = .97f + .03f * p; scaleY = scaleX }
}

/** Mask Rise: teks naik dari balik garis bawahnya sendiri. */
@Composable
fun MaskRise(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier, delayMs: Long = 0) {
    val still = LocalReduceMotion.current
    val p = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(text) {
        if (still) return@LaunchedEffect
        delay(delayMs)
        p.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
    }
    Text(
        text, style = style, color = color,
        modifier = modifier.clipToBounds().graphicsLayer { translationY = (1 - p.value) * size.height; alpha = .2f + .8f * p.value }
    )
}

/** Tiga titik yang memantul bergantian; dipakai untuk semua keadaan memuat. */
@Composable
fun BouncingDots(color: Color, modifier: Modifier = Modifier, dot: Dp = 8.dp, label: String = "Memuat") {
    val still = LocalReduceMotion.current
    val t = rememberInfiniteTransition(label = "titik")
    val lift = with(LocalDensity.current) { dot.toPx() * 1.2f }
    Row(
        modifier.height(dot * 2.4f).semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(dot * .75f),
        verticalAlignment = Alignment.Bottom
    ) {
        repeat(3) { i ->
            val y by t.animateFloat(
                0f, 0f,
                infiniteRepeatable(keyframes {
                    durationMillis = 900
                    0f at 0
                    1f at 220 using FastOutSlowInEasing
                    0f at 440
                    0f at 900
                }, initialStartOffset = StartOffset(i * 140)),
                label = "titik$i"
            )
            Box(Modifier.size(dot).graphicsLayer { translationY = if (still) 0f else -y * lift }.clip(CircleShape).background(color))
        }
    }
}

/**
 * Menu bawah melayang bergaya iOS Liquid Glass:
 * - Blur latar asli (Haze RenderEffect pada Android 12+, kaca susu bersih pada versi lama)
 * - Kilau optik refraksi atas & tepi prismatik kaca
 * - Kapsul lensa kaca aktif yang meluncur mulus dengan fisika pegas antar tab
 */
@Composable
fun GlassNav(current: Tab?, haze: HazeState, modifier: Modifier = Modifier, onSelect: (Tab) -> Unit) {
    val outerShape = RoundedCornerShape(34.dp)
    val lensShape = RoundedCornerShape(28.dp)
    val still = LocalReduceMotion.current
    val activeIndex = Tab.entries.indexOf(current).coerceAtLeast(0)

    val glassStyle = remember {
        HazeStyle(
            backgroundColor = Color(0xFFF8FAFC),
            tints = listOf(
                HazeTint(Color.White.copy(alpha = 0.56f)),
                HazeTint(Color(0xFFE6F4FC).copy(alpha = 0.22f))
            ),
            blurRadius = 28.dp,
            noiseFactor = 0.08f,
            fallbackTint = HazeTint(Color(0xFFF4FAFF).copy(alpha = 0.90f))
        )
    }

    val specularRim = remember {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.96f),
                HolidayColors.Sky.copy(alpha = 0.40f),
                Color.White.copy(alpha = 0.68f),
                HolidayColors.Brand.copy(alpha = 0.26f),
                Color.White.copy(alpha = 0.92f)
            )
        )
    }

    val glassSheen = remember {
        Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = 0.52f),
            0.36f to Color.White.copy(alpha = 0.14f),
            0.74f to Color(0xFFE0F2FE).copy(alpha = 0.16f),
            1.0f to Color.White.copy(alpha = 0.34f)
        )
    }

    Box(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = Space.Lg, vertical = Space.Md)
            .fillMaxWidth()
            .height(70.dp)
            .shadow(
                elevation = 20.dp,
                shape = outerShape,
                ambientColor = Color(0xFF0E4D75).copy(alpha = 0.26f),
                spotColor = Color(0xFF0E4D75).copy(alpha = 0.22f)
            )
            .border(0.6.dp, Color(0xFF0F172A).copy(alpha = 0.07f), outerShape)
            .clip(outerShape)
            .hazeEffect(state = haze, style = glassStyle)
            .background(glassSheen)
            .drawBehind {
                // Pantulan specular tipis khas Liquid Glass di lengkung atas kapsul
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.62f),
                        0.55f to Color.White.copy(alpha = 0.0f)
                    ),
                    topLeft = Offset(size.width * 0.04f, 1.5.dp.toPx()),
                    size = Size(size.width * 0.92f, size.height * 0.42f),
                    cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx())
                )
            }
            .border(1.25.dp, specularRim, outerShape)
            .padding(5.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val slotWidth = maxWidth / Tab.entries.size
            val lensOffset by animateDpAsState(
                targetValue = slotWidth * activeIndex,
                animationSpec = if (still) tween(0) else spring(dampingRatio = 0.72f, stiffness = 420f),
                label = "lensaKaca"
            )

            // Kapsul lensa Liquid Glass aktif yang meluncur mulus antar tab
            if (current != null) {
                Box(
                    Modifier
                        .offset(x = lensOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .shadow(
                            elevation = 6.dp,
                            shape = lensShape,
                            ambientColor = HolidayColors.Brand.copy(alpha = 0.22f),
                            spotColor = HolidayColors.Brand.copy(alpha = 0.18f)
                        )
                        .clip(lensShape)
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.White.copy(alpha = 0.92f),
                                0.5f to Color(0xFFEBF7FE).copy(alpha = 0.80f),
                                1.0f to Color(0xFFD6EEFC).copy(alpha = 0.78f)
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.98f),
                                    HolidayColors.Brand.copy(alpha = 0.28f)
                                )
                            ),
                            shape = lensShape
                        )
                )
            }

            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Tab.entries.forEach { tab ->
                    val on = tab == current
                    val tint by animateColorAsState(
                        targetValue = if (on) HolidayColors.Deep else HolidayColors.InkMuted,
                        animationSpec = tween(220),
                        label = "warnaTab"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (on) HolidayColors.Brand else HolidayColors.InkMuted,
                        animationSpec = tween(220),
                        label = "warnaIkon"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (on && !still) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
                        label = "skalaIkon"
                    )
                    val noRipple = remember { MutableInteractionSource() }
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(lensShape)
                            .selectable(
                                selected = on,
                                interactionSource = noRipple,
                                indication = null,
                                role = Role.Tab
                            ) { onSelect(tab) }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            if (on) tab.iconOn else tab.icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer { scaleX = scale; scaleY = scale }
                        )
                        Text(
                            tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (on) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
