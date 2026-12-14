package com.holiday.travel.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.TransformOrigin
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
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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

/**
 * Animasi **3D Letter Flip** GPU-only (0 recomposition sepanjang animasi!).
 * Setiap huruf berputar halus pada sumbu X (`rotationX`) bergelombang satu per satu.
 * Mendukung animasi masuk (`-90° -> 0°`) serta gelombang flip periodik (`repeatIntervalMs > 0`).
 */
@Composable
fun LetterFlipText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    play: Boolean = true,
    active: Boolean = true,
    delayMs: Long = 0L,
    staggerMs: Int = 42,
    charDurationMs: Int = 380,
    repeatIntervalMs: Long = 0L,
    replayTrigger: Int = 0
) {
    val still = LocalReduceMotion.current
    val density = LocalDensity.current.density
    val chars = remember(text) { text.toList() }
    val totalEntranceMs = remember(chars.size, staggerMs, charDurationMs) {
        ((chars.size - 1).coerceAtLeast(0) * staggerMs + charDurationMs).coerceAtLeast(1)
    }
    val waveCharMs = 440
    val totalWaveMs = remember(chars.size, staggerMs) {
        ((chars.size - 1).coerceAtLeast(0) * staggerMs + waveCharMs).coerceAtLeast(1)
    }

    // 0f..totalEntranceMs untuk flip masuk (-90° -> 0°)
    val introClock = remember(text) { Animatable(if (still) totalEntranceMs.toFloat() else 0f) }
    // 0f..totalWaveMs untuk gelombang flip 360° berkala (0f = diam)
    val waveClock = remember(text) { Animatable(0f) }

    LaunchedEffect(text, play, still) {
        if (still) {
            introClock.snapTo(totalEntranceMs.toFloat())
            return@LaunchedEffect
        }
        if (!play) {
            introClock.snapTo(0f)
            return@LaunchedEffect
        }
        introClock.snapTo(0f)
        if (delayMs > 0L) delay(delayMs)
        introClock.animateTo(
            targetValue = totalEntranceMs.toFloat(),
            animationSpec = tween(durationMillis = totalEntranceMs, easing = LinearEasing)
        )
    }

    LaunchedEffect(text, active, still, repeatIntervalMs, replayTrigger) {
        if (still) {
            waveClock.snapTo(0f)
            return@LaunchedEffect
        }
        if (replayTrigger > 0) {
            waveClock.snapTo(0f)
            waveClock.animateTo(
                targetValue = totalWaveMs.toFloat(),
                animationSpec = tween(durationMillis = totalWaveMs, easing = LinearEasing)
            )
            waveClock.snapTo(0f)
        }
        if (repeatIntervalMs <= 0L || !active) return@LaunchedEffect
        while (true) {
            delay(repeatIntervalMs)
            waveClock.snapTo(0f)
            waveClock.animateTo(
                targetValue = totalWaveMs.toFloat(),
                animationSpec = tween(durationMillis = totalWaveMs, easing = LinearEasing)
            )
            waveClock.snapTo(0f)
        }
    }

    Row(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = text },
        verticalAlignment = Alignment.CenterVertically
    ) {
        chars.forEachIndexed { index, ch ->
            val startAt = index * staggerMs.toFloat()
            Text(
                text = ch.toString(),
                style = style,
                color = color,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.graphicsLayer {
                    if (still) return@graphicsLayer
                    val introU = ((introClock.value - startAt) / charDurationMs.toFloat()).coerceIn(0f, 1f)
                    val easedIntro = FastOutSlowInEasing.transform(introU)
                    val introRotX = -90f * (1f - easedIntro)

                    val wClock = waveClock.value
                    val waveRotX = if (wClock > 0f) {
                        val wu = ((wClock - startAt) / waveCharMs.toFloat()).coerceIn(0f, 1f)
                        if (wu <= 0f || wu >= 1f) 0f
                        else FastOutSlowInEasing.transform(wu) * 360f
                    } else 0f

                    rotationX = introRotX + waveRotX
                    cameraDistance = 12f * density
                    alpha = if (!play && introU <= 0f) 0f else (introU * 2.2f).coerceIn(0f, 1f)
                    translationY = (1f - easedIntro) * (-5f * density)
                }
            )
        }
    }
}

/**
 * Animasi **3D Word/Letter Flip** multi-baris untuk judul kartu rekomendasi (aman terhadap wrap baris).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordFlipText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    triggerKey: Any = text,
    staggerMs: Int = 65,
    wordDurationMs: Int = 380
) {
    val still = LocalReduceMotion.current
    val density = LocalDensity.current.density
    val words = remember(text) { text.split(' ').filter { it.isNotEmpty() } }
    val totalMs = remember(words.size, staggerMs, wordDurationMs) {
        ((words.size - 1).coerceAtLeast(0) * staggerMs + wordDurationMs).coerceAtLeast(1)
    }
    val clock = remember(text) { Animatable(if (still) totalMs.toFloat() else 0f) }

    LaunchedEffect(triggerKey, text, still) {
        if (still) {
            clock.snapTo(totalMs.toFloat())
            return@LaunchedEffect
        }
        clock.snapTo(0f)
        clock.animateTo(totalMs.toFloat(), tween(durationMillis = totalMs, easing = LinearEasing))
    }

    FlowRow(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = text },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        words.forEachIndexed { idx, word ->
            val startAt = idx * staggerMs.toFloat()
            Text(
                text = word,
                style = style,
                color = color,
                maxLines = 1,
                modifier = Modifier.graphicsLayer {
                    if (still) return@graphicsLayer
                    val u = ((clock.value - startAt) / wordDurationMs.toFloat()).coerceIn(0f, 1f)
                    val eased = FastOutSlowInEasing.transform(u)
                    rotationX = -82f * (1f - eased)
                    cameraDistance = 12f * density
                    alpha = (u * 2.4f).coerceIn(0f, 1f)
                    translationY = (1f - eased) * (6f * density)
                }
            )
        }
    }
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
    blurRadius = 18.dp,
    noiseFactor = 0f,
    fallbackTint = HazeTint(Color(0xFFF5FAFF).copy(alpha = 0.88f))
)

private val LiquidShellRefraction = Brush.verticalGradient(
    0.00f to Color.White.copy(alpha = 0.56f),
    0.22f to Color.White.copy(alpha = 0.14f),
    0.60f to Color(0xFFE6F4FC).copy(alpha = 0.08f),
    0.88f to Color.White.copy(alpha = 0.22f),
    1.00f to Color.White.copy(alpha = 0.44f)
)

private val LiquidPrismaticRim = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.98f),
        Color(0xFFBAE6FD).copy(alpha = 0.55f),
        Color.White.copy(alpha = 0.62f),
        Color(0xFF7DD3FC).copy(alpha = 0.42f),
        Color.White.copy(alpha = 0.95f)
    )
)

private val LiquidTopCaustic = Brush.verticalGradient(
    0.0f to Color.White.copy(alpha = 0.68f),
    0.6f to Color.White.copy(alpha = 0.0f)
)

private val LiquidDropletFill = Brush.verticalGradient(
    0.00f to Color.White.copy(alpha = 0.88f),
    0.42f to Color(0xFFF0F9FF).copy(alpha = 0.66f),
    0.82f to Color(0xFFD6EEFC).copy(alpha = 0.62f),
    1.00f to Color.White.copy(alpha = 0.80f)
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

private val GlideSpring = spring<Float>(dampingRatio = 0.68f, stiffness = 450f)
private val SwellSpring = spring<Float>(dampingRatio = 0.58f, stiffness = 560f)

/**
 * Menu bawah melayang bergaya **iOS Liquid Glass** ultra-halus (0 recomposition sepanjang animasi!):
 * - Blur latar Haze 0.45x inputScale (5x lebih ringan di GPU, hasil blur lebih lembut seperti CABackdropLayer iOS)
 * - Lensa gelembung kaca digerakkan `Animatable` yang hanya dibaca di fase GPU `graphicsLayer` (0 recomposition & 0 relayout!)
 * - Mendukung tap instan maupun geser jari (*scrubbing*) 120Hz melintasi semua tab
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun GlassNav(current: Tab?, haze: HazeState, modifier: Modifier = Modifier, onSelect: (Tab) -> Unit) {
    val still = LocalReduceMotion.current
    val tabs = Tab.entries
    val activeIndex = tabs.indexOf(current).coerceAtLeast(0)
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestCurrent by rememberUpdatedState(current)

    Box(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = Space.Lg, vertical = Space.Md)
            .fillMaxWidth()
            .height(70.dp)
            .shadow(
                elevation = 18.dp,
                shape = GlassOuterShape,
                ambientColor = Color(0xFF0C4A6E).copy(alpha = 0.22f),
                spotColor = Color(0xFF0C4A6E).copy(alpha = 0.18f)
            )
            .border(0.5.dp, Color(0xFF0F172A).copy(alpha = 0.08f), GlassOuterShape)
            .clip(GlassOuterShape)
            .hazeEffect(state = haze, style = LiquidGlassBackdrop) {
                inputScale = HazeInputScale.Fixed(0.45f)
            }
            .background(LiquidShellRefraction)
            .drawBehind {
                drawRoundRect(
                    brush = LiquidTopCaustic,
                    topLeft = Offset(size.width * 0.035f, 1.5.dp.toPx()),
                    size = Size(size.width * 0.93f, size.height * 0.40f),
                    cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx())
                )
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

            // Animatable murni: TIDAK pernah dibaca di komposisi, hanya dibaca di GPU graphicsLayer -> 0 recomposition!
            val lensX = remember { Animatable(activeIndex * slotWidthPx) }
            val swell = remember { Animatable(1f) }
            var initialized by remember { mutableStateOf(false) }
            var dragging by remember { mutableStateOf(false) }
            var highlightedIndex by remember { mutableIntStateOf(activeIndex) }

            LaunchedEffect(activeIndex, slotWidthPx) {
                val target = activeIndex * slotWidthPx
                if (!initialized) {
                    lensX.snapTo(target)
                    highlightedIndex = activeIndex
                    initialized = true
                } else if (!dragging) {
                    highlightedIndex = activeIndex
                    if (still) lensX.snapTo(target) else lensX.animateTo(target, GlideSpring)
                }
            }

            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(slotWidthPx, tabs.size, still) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            dragging = true
                            val startIdx = (down.position.x / slotWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                            highlightedIndex = startIdx
                            if (!still) {
                                scope.launch { swell.animateTo(1.08f, SwellSpring) }
                            }
                            if (startIdx != tabs.indexOf(latestCurrent)) {
                                scope.launch {
                                    val dst = startIdx * slotWidthPx
                                    if (still) lensX.snapTo(dst)
                                    else if (lensX.targetValue != dst) lensX.animateTo(dst, GlideSpring)
                                }
                            }
                            var moved = false
                            var completed = false

                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        change.consume()
                                        completed = true
                                        break
                                    }
                                    if (!moved && abs(change.position.x - down.position.x) > 8f) {
                                        moved = true
                                    }
                                    if (moved) {
                                        change.consume()
                                        val clamped = (change.position.x - slotWidthPx / 2f).coerceIn(0f, maxOffsetPx)
                                        scope.launch { lensX.snapTo(clamped) }
                                        val newIdx = ((clamped + slotWidthPx / 2f) / slotWidthPx)
                                            .toInt()
                                            .coerceIn(0, tabs.lastIndex)
                                        if (newIdx != highlightedIndex) highlightedIndex = newIdx
                                    }
                                }
                            } finally {
                                val finalIdx = if (completed) highlightedIndex else tabs.indexOf(latestCurrent).coerceAtLeast(0)
                                dragging = false
                                highlightedIndex = finalIdx
                                scope.launch {
                                    if (still) swell.snapTo(1f) else swell.animateTo(1f, SwellSpring)
                                }
                                scope.launch {
                                    val dst = finalIdx * slotWidthPx
                                    if (still) lensX.snapTo(dst)
                                    else if (lensX.targetValue != dst) lensX.animateTo(dst, GlideSpring)
                                }
                                if (completed) {
                                    val chosen = tabs[finalIdx]
                                    if (chosen != latestCurrent) latestOnSelect(chosen)
                                }
                            }
                        }
                    }
            ) {
                // Tetesan lensa Liquid Glass aktif: 100% dihitung & digambar di fase GPU graphicsLayer!
                if (current != null) {
                    Box(
                        Modifier
                            .graphicsLayer {
                                val vel = abs(lensX.velocity)
                                val stretch = if (still) 0f else (vel / (slotWidthPx * 14f)).coerceIn(0f, 0.22f)
                                val s = swell.value
                                translationX = lensX.value
                                scaleX = s + stretch
                                scaleY = (s - stretch * 0.28f).coerceAtLeast(0.90f)
                                transformOrigin = TransformOrigin.Center
                            }
                            .width(slotWidth)
                            .fillMaxHeight()
                            .shadow(
                                elevation = 6.dp,
                                shape = GlassLensShape,
                                ambientColor = HolidayColors.Brand.copy(alpha = 0.24f),
                                spotColor = HolidayColors.Brand.copy(alpha = 0.20f)
                            )
                            .clip(GlassLensShape)
                            .background(LiquidDropletFill)
                            .drawBehind {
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

                // 5 tab dengan scope recomposition terpisah per-item
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    tabs.forEachIndexed { index, tab ->
                        GlassTabItem(
                            tab = tab,
                            highlighted = index == highlightedIndex,
                            selected = tab == current,
                            still = still,
                            modifier = Modifier.weight(1f),
                            onAccessibilityClick = { latestOnSelect(tab) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassTabItem(
    tab: Tab,
    highlighted: Boolean,
    selected: Boolean,
    still: Boolean,
    modifier: Modifier,
    onAccessibilityClick: () -> Unit
) {
    val labelColor by animateColorAsState(
        targetValue = if (highlighted) HolidayColors.Deep else HolidayColors.InkMuted,
        animationSpec = tween(140),
        label = "warnaTab"
    )
    val iconTint by animateColorAsState(
        targetValue = if (highlighted) HolidayColors.Brand else HolidayColors.InkMuted,
        animationSpec = tween(140),
        label = "warnaIkon"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (highlighted && !still) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 540f),
        label = "skalaIkon"
    )
    Column(
        modifier
            .fillMaxHeight()
            .semantics {
                role = Role.Tab
                this.selected = selected
                contentDescription = tab.label
                onClick { onAccessibilityClick(); true }
            }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            if (highlighted) tab.iconOn else tab.icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
        )
        Text(
            tab.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium
            ),
            color = labelColor,
            maxLines = 1
        )
    }
}
