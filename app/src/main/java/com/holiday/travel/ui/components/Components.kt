package com.holiday.travel.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.holiday.travel.ui.theme.HolidayColors
import com.holiday.travel.ui.theme.Radius
import com.holiday.travel.ui.theme.Space
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val LocalSnackbar = staticCompositionLocalOf { SnackbarHostState() }

/** True untuk layar mandiri; false di dalam MainTabsScreen agar 5 tab hangat tidak saling menimpa ikon status bar. */
val LocalManageStatusBar = staticCompositionLocalOf { true }

/** Pesan singkat di bawah layar, untuk hasil aksi dan kegagalan yang bisa dipulihkan. */
@Composable
fun rememberNotice(): (String) -> Unit {
    val host = LocalSnackbar.current
    val scope = rememberCoroutineScope()
    return remember(host) { { message -> scope.launch { host.currentSnackbarData?.dismiss(); host.showSnackbar(message) } } }
}

// ---------- Merek dan kepala layar ----------

@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    inverse: Boolean = false,
    large: Boolean = false,
    animated: Boolean = false,
    active: Boolean = true,
    repeatIntervalMs: Long = 0L
) {
    var replayCount by remember { mutableIntStateOf(0) }
    val style = if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium
    val tint = if (inverse) Color.White else HolidayColors.Ink
    Row(
        modifier
            .then(
                if (animated) Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { replayCount++ } else Modifier
            )
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.Sm)
    ) {
        Box(Modifier.size(if (large) 32.dp else 24.dp).clip(Radius.Sm)
            .background(if (inverse) HolidayColors.DeepFill else HolidayColors.Brand), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Flight, null, tint = Color.White,
                modifier = Modifier.size(if (large) 18.dp else 14.dp).offset(x = 1.dp).rotate(45f))
        }
        if (animated) {
            LetterFlipText(
                text = "Holiday.com",
                style = style,
                color = tint,
                active = active,
                repeatIntervalMs = repeatIntervalMs,
                replayTrigger = replayCount
            )
        } else {
            Text("Holiday.com", style = style, color = tint)
        }
    }
}

@Composable
fun CircleIconButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, inverse: Boolean = false) {
    Box(
        modifier.size(48.dp).clip(CircleShape)
            .background(if (inverse) HolidayColors.DeepFill else HolidayColors.Surface)
            .border(1.dp, if (inverse) Color.White.copy(alpha = .2f) else HolidayColors.OutlineSoft, CircleShape)
            .pressable(onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = if (inverse) Color.White else HolidayColors.Ink, modifier = Modifier.size(22.dp)) }
}

/** Judul layar dengan tombol kembali opsional dan aksi di kanan. */
@Composable
fun TitleRow(title: String, onBack: (() -> Unit)? = null, subtitle: String? = null, trailing: (@Composable () -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
        if (onBack != null) CircleIconButton(Icons.Outlined.ChevronLeft, "Kembali", onBack)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineLarge, color = HolidayColors.Ink, modifier = Modifier.semantics { heading() })
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        }
        trailing?.invoke()
    }
}

/**
 * Kerangka halaman ringan tanpa `BoxWithConstraints` subcomposition agar transisi menu instan.
 */
@Composable
fun Page(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    brand: Boolean = true,
    gap: Dp = Space.Md,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    sticky: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    DarkStatusIcons()
    val navInset = LocalNavInset.current
    Column(Modifier.fillMaxSize().background(HolidayColors.Background).imePadding()) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .then(if (sticky == null && footer == null) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = Space.Page)
                .padding(top = Space.Lg, bottom = if (footer == null) Space.Xxl + navInset else Space.Lg),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            if (brand) BrandMark(Modifier.align(Alignment.CenterHorizontally))
            if (title != null) TitleRow(title, onBack, subtitle, trailing)
            content()
        }
        if (footer != null) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(HolidayColors.Background)
                    .then(if (sticky == null) Modifier.navigationBarsPadding() else Modifier)
                    .padding(horizontal = Space.Page)
                    .padding(top = Space.Sm, bottom = Space.Lg + navInset),
                verticalArrangement = Arrangement.spacedBy(Space.Sm),
                content = footer
            )
        }
        sticky?.invoke()
    }
}

/** Kerangka halaman berbasis `LazyColumn` untuk daftar panjang (Hasil Pencarian, Pesanan, Tersimpan). */
@Composable
fun LazyPage(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    brand: Boolean = true,
    gap: Dp = Space.Md,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    sticky: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    DarkStatusIcons()
    val navInset = LocalNavInset.current
    Column(Modifier.fillMaxSize().background(HolidayColors.Background).imePadding()) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().statusBarsPadding(),
            contentPadding = PaddingValues(
                start = Space.Page,
                end = Space.Page,
                top = Space.Lg,
                bottom = if (footer == null && sticky == null) Space.Xxl + navInset + 16.dp else Space.Lg
            ),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            if (brand) {
                item(key = "_brand") {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { BrandMark() }
                }
            }
            if (title != null) {
                item(key = "_title") { TitleRow(title, onBack, subtitle, trailing) }
            }
            content()
        }
        if (footer != null) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(HolidayColors.Background)
                    .then(if (sticky == null) Modifier.navigationBarsPadding() else Modifier)
                    .padding(horizontal = Space.Page)
                    .padding(top = Space.Sm, bottom = Space.Lg + navInset),
                verticalArrangement = Arrangement.spacedBy(Space.Sm),
                content = footer
            )
        }
        sticky?.invoke()
    }
}

/** Ikon status bar gelap untuk layar berlatar terang. */
@Composable
private fun DarkStatusIcons() {
    if (!LocalManageStatusBar.current) return
    val view = androidx.compose.ui.platform.LocalView.current
    if (view.isInEditMode) return
    androidx.compose.runtime.DisposableEffect(Unit) {
        val window = (view.context as android.app.Activity).window
        androidx.core.view.WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        onDispose { }
    }
}

// ---------- Tombol ----------

enum class ButtonKind { Primary, Secondary, Promo, Warm, Danger, DangerOutline }

@Composable
fun HolidayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    kind: ButtonKind = ButtonKind.Primary,
    enabled: Boolean = true,
    busy: Boolean = false,
    note: String? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val (bg, fg, border) = when (kind) {
        ButtonKind.Primary -> Triple(HolidayColors.Brand, Color.White, null)
        ButtonKind.Secondary -> Triple(HolidayColors.Surface, HolidayColors.Deep, HolidayColors.Brand)
        ButtonKind.Promo -> Triple(HolidayColors.Promo, HolidayColors.OnPromo, null)
        ButtonKind.Warm -> Triple(HolidayColors.Promo, HolidayColors.OnPromo, null)
        ButtonKind.Danger -> Triple(HolidayColors.Error, HolidayColors.OnError, null)
        ButtonKind.DangerOutline -> Triple(HolidayColors.Surface, HolidayColors.Error, HolidayColors.Error)
    }
    val active = enabled && !busy
    Box(
        modifier.heightIn(min = 52.dp).clip(Radius.Pill)
            .background(if (enabled) bg else HolidayColors.SurfaceHigh)
            .then(if (border != null) Modifier.border(1.dp, if (enabled) border else HolidayColors.OutlineSoft, Radius.Pill) else Modifier)
            .pressable(enabled = active, onClick = onClick)
            .padding(horizontal = Space.Xxl, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        if (busy) BouncingDots(fg, dot = 7.dp)
        else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
            leading?.invoke()
            Text(text, style = MaterialTheme.typography.labelLarge, color = if (enabled) fg else HolidayColors.InkMuted,
                textAlign = TextAlign.Center)
            if (note != null) Tag(note, Tone.Neutral)
        }
    }
}

@Composable
fun TextLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.labelLarge) {
    Text(text, style = style, color = HolidayColors.BrandText,
        modifier = modifier.clip(Radius.Sm).clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp).padding(vertical = 12.dp))
}

// ---------- Kartu ----------

@Composable
fun HolidayCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    padding: Dp = Space.Lg,
    color: Color = HolidayColors.Surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = Radius.Xl
    Column(
        modifier.reveal().fillMaxWidth()
            .then(if (onClick != null) Modifier.pressable(onClick = onClick) else Modifier)
            .clip(shape).background(color)
            .border(if (selected) 2.dp else 1.dp, if (selected) HolidayColors.Brand else HolidayColors.OutlineSoft.copy(alpha = .6f), shape)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(Space.Xs),
        content = content
    )
}

@Composable
fun InfoCard(title: String, body: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null,
             bodyStyle: TextStyle = MaterialTheme.typography.bodySmall, trailing: (@Composable () -> Unit)? = null) {
    HolidayCard(modifier, onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                Text(body, style = bodyStyle, color = HolidayColors.InkMuted)
            }
            if (trailing != null) trailing()
            else if (onClick != null) Icon(Icons.Outlined.ChevronRight, null, tint = HolidayColors.InkMuted)
        }
    }
}

/** Kartu biru muda dengan ikon pesawat dan satu tautan aksi. */
@Composable
fun Callout(title: String, link: String, modifier: Modifier = Modifier, onLink: () -> Unit) {
    Column(modifier.fillMaxWidth().clip(Radius.Xl).background(HolidayColors.Mist.copy(alpha = .7f)).padding(Space.Xl),
        verticalArrangement = Arrangement.spacedBy(Space.Xs)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
            Box(Modifier.size(40.dp).clip(Radius.Md).background(HolidayColors.Brand), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Flight, null, tint = Color.White, modifier = Modifier.size(20.dp).rotate(45f))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = HolidayColors.OnMist, modifier = Modifier.weight(1f))
        }
        TextLink(link, onLink)
    }
}

@Composable
fun Photo(
    @DrawableRes id: Int,
    description: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    thumbnail: Boolean = false
) {
    val context = LocalContext.current
    key(id, thumbnail) {
        val cached = PhotoCache.peek(id, thumbnail)
        val bitmap = cached ?: produceState<ImageBitmap?>(initialValue = null) {
            value = PhotoCache.load(context.applicationContext, id, thumbnail)
        }.value
        if (bitmap != null) {
            Image(bitmap = bitmap, contentDescription = description, modifier = modifier, contentScale = contentScale)
        } else {
            Box(modifier.background(HolidayColors.SurfaceLow))
        }
    }
}

/** Avatar profil bulat tersinkronisasi (menampilkan foto unggahan, inisial nama, atau ikon orang). */
@Composable
fun ProfileAvatar(
    name: String?,
    avatarPath: String?,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    inverse: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentDescriptionLabel: String = "Profil"
) {
    val path = avatarPath.orEmpty()
    val bmp = key(path) {
        PhotoCache.peekFile(path) ?: produceState<ImageBitmap?>(initialValue = null) {
            value = PhotoCache.loadFile(path)
        }.value
    }
    val borderColor = if (inverse) Color.White.copy(alpha = 0.65f) else HolidayColors.Brand.copy(alpha = 0.30f)
    val bgColor = if (inverse) HolidayColors.DeepFill else HolidayColors.Mist
    val textColor = if (inverse) Color.White else HolidayColors.Deep

    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.5.dp, borderColor, CircleShape)
            .then(if (onClick != null) Modifier.pressable(onClickLabel = contentDescriptionLabel, onClick = onClick) else Modifier)
            .semantics { contentDescription = contentDescriptionLabel },
        contentAlignment = Alignment.Center
    ) {
        when {
            bmp != null -> Image(bitmap = bmp, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            !name.isNullOrBlank() -> Text(
                name.trim().take(1).uppercase(),
                style = if (size >= 64.dp) MaterialTheme.typography.headlineLarge
                    else if (size >= 48.dp) MaterialTheme.typography.titleLarge
                    else MaterialTheme.typography.titleMedium,
                color = textColor
            )
            else -> Icon(Icons.Outlined.Person, null, tint = textColor, modifier = Modifier.size(size * 0.5f))
        }
    }
}

// ---------- Isian ----------

@Composable
fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboard: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    error: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    helper: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val borderColor = when {
        error != null -> HolidayColors.Error
        focused -> HolidayColors.Brand
        else -> HolidayColors.OutlineSoft
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.Xs)) {
        Column(
            Modifier.fillMaxWidth().clip(Radius.Md).background(if (enabled) HolidayColors.Surface else HolidayColors.SurfaceLow)
                .border(if (focused || error != null) 2.dp else 1.dp, borderColor, Radius.Md)
                .padding(horizontal = Space.Lg, vertical = Space.Md),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = HolidayColors.Ink)
            BasicTextField(
                value = value, onValueChange = onValueChange, enabled = enabled,
                singleLine = singleLine, minLines = minLines, interactionSource = source,
                visualTransformation = visualTransformation,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = HolidayColors.Ink),
                cursorBrush = SolidColor(HolidayColors.Brand),
                keyboardOptions = KeyboardOptions(keyboardType = keyboard, imeAction = imeAction),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = HolidayColors.InkMuted)
                        inner()
                    }
                }
            )
        }
        when {
            error != null -> Text(error, style = MaterialTheme.typography.bodySmall, color = HolidayColors.Error)
            helper != null -> Text(helper, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        }
    }
}

/** Kolom yang membuka pemilih (kota, tanggal, tamu). */
@Composable
fun SelectField(label: String?, value: String, onClick: () -> Unit, modifier: Modifier = Modifier,
                icon: ImageVector = Icons.Outlined.ChevronRight) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp).clip(Radius.Md).background(HolidayColors.Surface)
            .border(1.dp, HolidayColors.OutlineSoft, Radius.Md)
            .pressable(onClickLabel = label?.let { "Ubah $it" }, onClick = onClick)
            .padding(horizontal = Space.Lg, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (label != null) Text(label, style = MaterialTheme.typography.labelSmall, color = HolidayColors.InkMuted)
            Text(value, style = MaterialTheme.typography.bodyLarge, color = HolidayColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(icon, null, tint = HolidayColors.InkMuted, modifier = Modifier.size(20.dp))
    }
}

// ---------- Tab, label, skor ----------

@Composable
fun PillTabs(options: List<String>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
        options.forEach { option ->
            val on = option == selected
            Box(
                Modifier.weight(1f).heightIn(min = 44.dp).clip(Radius.Pill)
                    .background(if (on) HolidayColors.Brand else HolidayColors.Surface)
                    .then(if (on) Modifier else Modifier.border(1.dp, HolidayColors.OutlineSoft, Radius.Pill))
                    .selectable(selected = on, role = Role.Tab) { onSelect(option) }
                    .padding(horizontal = Space.Md, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(option, style = MaterialTheme.typography.labelMedium, color = if (on) Color.White else HolidayColors.Deep,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

enum class Tone { Neutral, Brand, Success, Promo, PromoSolid, Warm, Error }

@Composable
fun Tag(text: String, tone: Tone = Tone.Neutral, modifier: Modifier = Modifier) {
    val (bg, fg) = when (tone) {
        Tone.Neutral -> HolidayColors.SurfaceLow to HolidayColors.Ink
        Tone.Brand -> HolidayColors.Mist to HolidayColors.OnMist
        Tone.Success -> HolidayColors.SurfaceLow to HolidayColors.Success
        Tone.Promo -> HolidayColors.PromoSoft to HolidayColors.OnPromoSoft
        Tone.PromoSolid -> HolidayColors.Promo to HolidayColors.OnPromo
        Tone.Warm -> HolidayColors.SandSoft to HolidayColors.OnSandSoft
        Tone.Error -> HolidayColors.ErrorSoft to HolidayColors.OnErrorSoft
    }
    Text(text, style = MaterialTheme.typography.labelSmall, color = fg,
        modifier = modifier.clip(Radius.Pill).background(bg).padding(horizontal = 10.dp, vertical = 3.dp))
}

@Composable
fun ScoreBadge(value: String, modifier: Modifier = Modifier, large: Boolean = false) {
    Text(value, style = if (large) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelSmall,
        color = Color.White,
        modifier = modifier.clip(Radius.Sm).background(HolidayColors.Brand)
            .padding(horizontal = if (large) 10.dp else 8.dp, vertical = if (large) 6.dp else 2.dp)
            .semantics { contentDescription = "Skor $value dari 10" })
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null,
                 style: TextStyle = MaterialTheme.typography.headlineMedium) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = style, color = HolidayColors.Ink, modifier = Modifier.weight(1f).semantics { heading() })
        if (action != null && onAction != null) TextLink(action, onAction, style = MaterialTheme.typography.labelMedium)
    }
}

/** Tiga tahap pemesanan: Data, Bayar, Selesai. */
@Composable
fun StepPills(current: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
        listOf("Data", "Bayar", "Selesai").forEachIndexed { i, label ->
            val on = i == current
            val done = i < current
            Row(
                Modifier.weight(1f).heightIn(min = 36.dp).clip(Radius.Pill)
                    .background(if (on) HolidayColors.Brand else HolidayColors.Surface)
                    .then(if (on) Modifier else Modifier.border(1.dp, HolidayColors.OutlineSoft, Radius.Pill))
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Tahap ${i + 1} $label" + if (on) ", sedang diisi" else if (done) ", selesai" else ""
                    },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape)
                    .then(if (on || done) Modifier.background(if (on) HolidayColors.Surface else HolidayColors.Brand)
                    else Modifier.border(1.dp, HolidayColors.Deep, CircleShape)))
                Spacer(Modifier.width(6.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, color = if (on) Color.White else HolidayColors.Deep)
            }
        }
    }
}

// ---------- Navigasi bawah ----------

enum class Tab(val route: String, val label: String, val icon: ImageVector, val iconOn: ImageVector) {
    Home("beranda", "Beranda", Icons.Outlined.Home, Icons.Filled.Home),
    Orders("pesanan", "Pesanan", Icons.Outlined.ConfirmationNumber, Icons.Filled.ConfirmationNumber),
    Explore("jelajah", "Jelajah", Icons.Outlined.Search, Icons.Filled.Search),
    Saved("tersimpan", "Tersimpan", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
    Account("akun", "Akun", Icons.Outlined.Person, Icons.Filled.Person),
}

/** Bar bawah berisi total harga dan satu aksi utama. */
@Composable
fun StickyTotalBar(label: String, amount: String, action: String, onAction: () -> Unit, enabled: Boolean = true, busy: Boolean = false) {
    Column(Modifier.fillMaxWidth().background(HolidayColors.Surface)) {
        HorizontalDivider(color = HolidayColors.OutlineSoft.copy(alpha = .5f))
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Space.Page, vertical = Space.Md),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                Text(amount, style = MaterialTheme.typography.headlineMedium, color = HolidayColors.Ink, maxLines = 1)
            }
            HolidayButton(action, onAction, Modifier, enabled = enabled, busy = busy)
        }
    }
}

// ---------- Status layar: memuat, kosong, gagal ----------

/** Keadaan memuat: titik memantul dan keterangan apa yang dimuat. */
@Composable
fun SkeletonList(count: Int = 3, animate: Boolean = true, label: String = "Memuat data...") {
    Column(Modifier.fillMaxWidth().padding(vertical = Space.Section), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.Md)) {
        BouncingDots(HolidayColors.Brand, dot = 10.dp)
        Text(label, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
    }
}

@Composable
fun EmptyState(title: String, body: String, action: String, onAction: () -> Unit, @DrawableRes photo: Int? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.Md)) {
        if (photo != null) Photo(photo, null, Modifier.fillMaxWidth().height(112.dp).clip(Radius.Xl))
        Text(title, style = MaterialTheme.typography.titleLarge, color = HolidayColors.Ink)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        HolidayButton(action, onAction)
    }
}

@Composable
fun ErrorState(title: String, body: String, onRetry: () -> Unit, alternative: String? = null, onAlternative: (() -> Unit)? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.Md)) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = HolidayColors.Ink)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        HolidayButton("Coba lagi", onRetry)
        if (alternative != null && onAlternative != null) HolidayButton(alternative, onAlternative, kind = ButtonKind.Secondary)
    }
}

// ---------- Waktu ----------

/** Sisa milidetik menuju `deadline`, diperbarui tiap detik. */
@Composable
fun rememberRemaining(deadline: Long): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(deadline) {
        while (now < deadline) { delay(1000); now = System.currentTimeMillis() }
    }
    return (deadline - now).coerceAtLeast(0)
}

fun mmss(ms: Long) = "%02d:%02d".format(ms / 60000, ms / 1000 % 60)

@Composable
fun BorderedRow(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxWidth().clip(Radius.Md).border(BorderStroke(1.dp, HolidayColors.OutlineSoft), Radius.Md)
        .padding(horizontal = Space.Lg, vertical = Space.Md)) { content() }
}
