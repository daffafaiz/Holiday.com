package com.holiday.travel.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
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
import kotlin.math.abs

/** True bila pengguna menyalakan "Kurangi animasi". Semua gerak di file ini tunduk padanya. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Ruang kosong di dasar halaman tab agar isi terakhir tidak tertutup menu kaca. */
val LocalNavInset = staticCompositionLocalOf { 0.dp }

/** Klik ringan berbasis RenderThread ripple (tanpa subcomposition `composed {}`). */
fun Modifier.pressable(
    enabled: Boolean = true,
    role: Role? = Role.Button,
    onClickLabel: String? = null,
    onClick: () -> Unit
): Modifier = clickable(enabled = enabled, onClickLabel = onClickLabel, role = role, onClick = onClick)

/** Dioptimalkan menjadi no-op agar kartu tidak memicu relayout saat scroll atau pindah menu. */
fun Modifier.reveal(): Modifier = this

/** Mask Rise: dipakai terbatas pada layar Splash agar transisi antar menu tetap instan. */
@Composable
fun MaskRise(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier, delayMs: Long = 0) {
    val still = LocalReduceMotion.current
    val p = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(text) {
        if (still) return@LaunchedEffect
        delay(delayMs)
        p.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
    }
    Text(
        text, style = style, color = color,
        modifier = modifier.clipToBounds().graphicsLayer { translationY = (1 - p.value) * size.height; alpha = .2f + .8f * p.value }
    )
}

/** Tiga titik yang memantul bergantian; dipakai untuk keadaan memuat. */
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

// ---------- iOS Liquid Glass Optical Constants (zero per-frame allocation) ----------

private val GlassOuterShape = RoundedCornerShape(36.dp)
private val GlassLensShape = RoundedCornerShape(30.dp)

private val LiquidGlassBackdrop = HazeStyle(
    backgroundColor = Color(0xFFF8FAFC),
    tints = listOf(
        HazeTint(Color.White.copy(alpha = 0.34f)),
        HazeTint(Color(0xFFE0F2FE).copy(alpha = 0.16f))
    ),
    blurRadius = 22.dp,
    noiseFactor = 0f,
    fallbackTint = HazeTint(Color(0xFFF5FAFF).copy(alpha = 0.86f))
)

// Cahaya refraksi internal cangkang kaca (bening di tengah, terang di lengkung atas & bawah)
private val LiquidShellRefraction = Brush.verticalGradient(
    0.00f to Color.White.copy(alpha = 0.56f),
    0.22f to Color.White.copy(alpha = 0.14f),
    0.60f to Color(0xFFE6F4FC).copy(alpha = 0.08f),
    0.88f to Color.White.copy(alpha = 0.22f),
    1.00f to Color.White.copy(alpha = 0.44f)
)

// Garis tepi prismatik Fresnel khas iOS Liquid Glass (putih cerah + bias biru langit halus)
private val LiquidPrismaticRim = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.98f),
        Color(0xFFBAE6FD).copy(alpha = 0.55f),
        Color.White.copy(alpha = 0.62f),
        Color(0xFF7DD3FC).copy(alpha = 0.42f),
        Color.White.copy(alpha = 0.95f)
    )
)

// Kilau optik lengkung atas cangkang kaca
private val LiquidTopCaustic = Brush.verticalGradient(
    0.0f to Color.White.copy(alpha = 0.68f),
    0.6f to Color.White.copy(alpha = 0.0f)
)

// Isi lensa tetesan kaca aktif (bening bercahaya, bukan blok solid kusam)
private val LiquidDropletFill = Brush.verticalGradient(
    0.00f to Color.White.copy(alpha = 0.86f),
    0.42f to Color(0xFFF0F9FF).copy(alpha = 0.62f),
    0.82f to Color(0xFFD6EEFC).copy(alpha = 0.58f),
    1.00f to Color.White.copy(alpha = 0.76f)
)

private val LiquidDropletActiveFill = Brush.verticalGradient(
    0.00f to Color.White.copy(alpha = 0.94f),
    0.45f to Color(0xFFE6F4FC).copy(alpha = 0.72f),
    1.00f to Color.White.copy(alpha = 0.86f)
)

private val LiquidDropletRim = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 1.0f),
        HolidayColors.Sky.copy(alpha = 0.48f),
        Color.White.copy(alpha = 0.75f),
        HolidayColors.Brand.copy(alpha = 0.36f),
        Color.White.copy(alpha = 0.96f)
    )
)

private val DropletInnerGlint = Brush.verticalGradient(
    0.0f to Color.White.copy(alpha = 0.90f),
    0.55f to Color.White.copy(alpha = 0.0f)
)

/**
 * Menu bawah melayang bergaya **iOS Liquid Glass**:
 * - Kaca kristal bening dengan blur latar real-time (Haze RenderEffect) + pantulan optik Fresnel & tepi prismatik
 * - Tetesan kaca aktif (*liquid droplet lens*) interaktif: mendukung tap maupun geser jari (scrubbing) lintas tab
 * - Deformasi fluida melar-memantul (velocity stretch + swell scale) berjalan 100% di GPU `graphicsLayer` (0 relayout)
 */
@Composable
fun GlassNav(current: Tab?, haze: HazeState, modifier: Modifier = Modifier, onSelect: (Tab) -> Unit) {
    val still = LocalReduceMotion.current
    val tabs = Tab.entries
    val activeIndex = tabs.indexOf(current).coerceAtLeast(0)
    val density = LocalDensity.current
    val latestOnSelect by rememberUpdatedState(onSelect)

    Box(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = Space.Lg, vertical = Space.Md)
            .fillMaxWidth()
            .height(70.dp)
            .shadow(
                elevation = 20.dp,
                shape = GlassOuterShape,
                ambientColor = Color(0xFF0C4A6E).copy(alpha = 0.24f),
                spotColor = Color(0xFF0C4A6E).copy(alpha = 0.20f)
            )
            .border(0.5.dp, Color(0xFF0F172A).copy(alpha = 0.08f), GlassOuterShape)
            .clip(GlassOuterShape)
            .hazeEffect(state = haze, style = LiquidGlassBackdrop)
            .background(LiquidShellRefraction)
            .drawBehind {
                // Kilau lengkung atas (caustic highlight) khas kaca melengkung iOS Liquid Glass
                drawRoundRect(
                    brush = LiquidTopCaustic,
                    topLeft = Offset(size.width * 0.035f, 1.5.dp.toPx()),
                    size = Size(size.width * 0.93f, size.height * 0.40f),
                    cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx())
                )
                // Garis bayangan kedalaman kaca bagian dalam
                drawRoundRect(
                    color = Color(0xFF0E4D75).copy(alpha = 0.06f),
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                    cornerRadius = CornerRadius(35.dp.toPx(), 35.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            .border(1.35.dp, LiquidPrismaticRim, GlassOuterShape)
            .padding(5.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val slotWidth = maxWidth / tabs.size
            val slotWidthPx = with(density) { slotWidth.toPx() }.coerceAtLeast(1f)
            val maxOffsetPx = slotWidthPx * (tabs.size - 1)

            var interacting by remember { mutableStateOf(false) }
            var dragX by remember { mutableFloatStateOf(slotWidthPx * activeIndex) }
            var highlightedIndex by remember { mutableIntStateOf(activeIndex) }

            LaunchedEffect(activeIndex, slotWidthPx) {
                if (!interacting) {
                    highlightedIndex = activeIndex
                    dragX = slotWidthPx * activeIndex
                }
            }

            val targetX = if (interacting) dragX else slotWidthPx * activeIndex
            val lensX by animateFloatAsState(
                targetValue = targetX,
                animationSpec = when {
                    still -> tween(0)
                    interacting -> spring(dampingRatio = 0.86f, stiffness = 920f)
                    else -> spring(dampingRatio = 0.62f, stiffness = 430f)
                },
                label = "liquidLensX"
            )

            // Deformasi tetesan cairan saat meluncur cepat antar tab (melar horizontal, sedikit menipis vertikal)
            val glideFraction = if (still) 0f else (abs(targetX - lensX) / slotWidthPx).coerceIn(0f, 1.6f)
            val stretchX = glideFraction * 0.13f
            val squashY = glideFraction * 0.045f

            val swell by animateFloatAsState(
                targetValue = if (interacting && !still) 1.07f else 1f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = 480f),
                label = "liquidSwell"
            )

            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(slotWidthPx, tabs.size) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            interacting = true
                            val startIdx = (down.position.x / slotWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                            highlightedIndex = startIdx
                            dragX = startIdx * slotWidthPx
                            var dragged = false

                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        change.consume()
                                        break
                                    }
                                    val dx = abs(change.position.x - down.position.x)
                                    if (dx > 8f) dragged = true
                                    if (dragged) {
                                        change.consume()
                                        val clamped = (change.position.x - slotWidthPx / 2f).coerceIn(0f, maxOffsetPx)
                                        dragX = clamped
                                        highlightedIndex = ((clamped + slotWidthPx / 2f) / slotWidthPx)
                                            .toInt()
                                            .coerceIn(0, tabs.lastIndex)
                                    }
                                }
                            } finally {
                                val chosen = tabs[highlightedIndex]
                                interacting = false
                                latestOnSelect(chosen)
                            }
                        }
                    }
            ) {
                // Tetesan lensa Liquid Glass aktif (bergerak & melar murni di GPU)
                if (current != null) {
                    Box(
                        Modifier
                            .graphicsLayer {
                                translationX = lensX
                                scaleX = swell + stretchX
                                scaleY = (swell - squashY).coerceAtLeast(0.92f)
                            }
                            .width(slotWidth)
                            .fillMaxHeight()
                            .shadow(
                                elevation = if (interacting) 10.dp else 5.dp,
                                shape = GlassLensShape,
                                ambientColor = HolidayColors.Brand.copy(alpha = if (interacting) 0.34f else 0.22f),
                                spotColor = HolidayColors.Brand.copy(alpha = if (interacting) 0.28f else 0.18f)
                            )
                            .clip(GlassLensShape)
                            .background(if (interacting) LiquidDropletActiveFill else LiquidDropletFill)
                            .drawBehind {
                                // Pantulan kubah kaca di atas tetesan lensa
                                drawRoundRect(
                                    brush = DropletInnerGlint,
                                    topLeft = Offset(size.width * 0.10f, 1.5.dp.toPx()),
                                    size = Size(size.width * 0.80f, size.height * 0.44f),
                                    cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                                )
                            }
                            .border(1.2.dp, LiquidDropletRim, GlassLensShape)
                    )
                }

                // 5 item tab dengan sorotan real-time mengikuti tetesan kaca
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    tabs.forEachIndexed { index, tab ->
                        val on = index == highlightedIndex
                        val labelColor by animateColorAsState(
                            targetValue = if (on) HolidayColors.Deep else HolidayColors.InkMuted,
                            animationSpec = tween(140),
                            label = "warnaTab"
                        )
                        val iconTint by animateColorAsState(
                            targetValue = if (on) HolidayColors.Brand else HolidayColors.InkMuted,
                            animationSpec = tween(140),
                            label = "warnaIkon"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = when {
                                still -> 1f
                                on && interacting -> 1.18f
                                on -> 1.10f
                                else -> 1f
                            },
                            animationSpec = spring(dampingRatio = 0.52f, stiffness = 540f),
                            label = "skalaIkon"
                        )
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .semantics {
                                    role = Role.Tab
                                    selected = (tab == current)
                                    contentDescription = tab.label
                                    onClick { latestOnSelect(tab); true }
                                }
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
                                    .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
                            )
                            Text(
                                tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (on) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = labelColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
