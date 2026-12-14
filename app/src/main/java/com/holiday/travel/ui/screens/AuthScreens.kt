package com.holiday.travel.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.holiday.travel.HolidayViewModel
import com.holiday.travel.OtpOutcome
import com.holiday.travel.OtpPurpose
import com.holiday.travel.PRE_REGISTERED_TEST_ACCOUNTS
import com.holiday.travel.R
import com.holiday.travel.ui.components.BrandMark
import com.holiday.travel.ui.components.ButtonKind
import com.holiday.travel.ui.components.CircleIconButton
import com.holiday.travel.ui.components.HolidayButton
import com.holiday.travel.ui.components.LabeledField
import com.holiday.travel.ui.components.LetterFlipText
import com.holiday.travel.ui.components.Page
import com.holiday.travel.ui.components.Photo
import com.holiday.travel.ui.components.PhotoCache
import com.holiday.travel.ui.components.PillTabs
import com.holiday.travel.ui.components.TextLink
import com.holiday.travel.ui.components.mmss
import com.holiday.travel.ui.components.rememberNotice
import com.holiday.travel.ui.components.rememberRemaining
import com.holiday.travel.ui.theme.HolidayColors
import com.holiday.travel.ui.theme.HolidayTheme
import com.holiday.travel.ui.theme.MonoLarge
import com.holiday.travel.ui.theme.MonoSmall
import com.holiday.travel.ui.theme.Radius
import com.holiday.travel.ui.theme.Space
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

// ---------- HL-01 Splash ----------

@Composable
internal fun SplashScreen(vm: HolidayViewModel, nav: NavController) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        // Preload seluruh foto & logo + validasi sesi Supabase Auth secara paralel dengan animasi pesawat
        val warm = async { PhotoCache.preload(context.applicationContext, vm.catalog.allDrawableIds) }
        val sessionValid = async { vm.restoreSession() }
        delay(2200)
        warm.await()
        if (sessionValid.await() && vm.signedIn) {
            vm.remindTrips()
            nav.goHome(vm)
        } else {
            vm.finishOnboarding()
            nav.navigate(Route.Login) { popUpTo(Route.Splash) { inclusive = true } }
        }
    }
    SplashContent()
}

@Composable
private fun SplashContent() {
    LightStatusIcons()
    val still = com.holiday.travel.ui.components.LocalReduceMotion.current
    val density = LocalDensity.current

    val takeoff = remember { Animatable(if (still) 1f else 0f) }
    val loadingAlpha = remember { Animatable(if (still) 1f else 0f) }
    var flipTitle by remember { mutableStateOf(still) }

    LaunchedEffect(still) {
        if (still) return@LaunchedEffect
        delay(300)
        takeoff.animateTo(1f, tween(durationMillis = 760, easing = FastOutLinearInEasing))
        flipTitle = true
        loadingAlpha.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(HolidayColors.Brand, HolidayColors.Brand, HolidayColors.Deep)))) {
        Canvas(Modifier.fillMaxSize()) {
            val c = center
            listOf(160.dp to .10f, 112.dp to .15f, 72.dp to .20f).forEach { (r, a) ->
                drawCircle(Color.White.copy(alpha = a), radius = r.toPx(), center = c, style = Stroke(1.dp.toPx()))
            }
            val t = takeoff.value
            if (!still && t in 0.015f..0.985f) {
                val maxTravel = size.maxDimension * 0.62f
                val headDist = t * maxTravel
                val tailDist = (headDist - 170.dp.toPx()).coerceAtLeast(0f)
                val invSqrt2 = 0.70710677f
                val startPt = Offset(c.x + tailDist * invSqrt2, c.y - tailDist * invSqrt2)
                val endPt = Offset(c.x + headDist * invSqrt2, c.y - headDist * invSqrt2)
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = (1f - t) * 0.78f)),
                        start = startPt,
                        end = endPt
                    ),
                    start = startPt,
                    end = endPt,
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Kepulan asap lembut di belakang ekor pesawat saat lepas landas
                for (k in 1..7) {
                    val puffDist = headDist - k * 22.dp.toPx()
                    if (puffDist > 0f) {
                        val age = k / 7f
                        val puffAlpha = ((1f - age) * (1f - t * 0.85f) * 0.55f).coerceIn(0f, 1f)
                        val px = c.x + puffDist * invSqrt2
                        val py = c.y - puffDist * invSqrt2
                        drawCircle(
                            color = Color.White.copy(alpha = puffAlpha),
                            radius = (3.5f + age * 8.5f).dp.toPx(),
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }

        // Kotak bingkai kaca diam di tengah dan otomatis menghilang begitu pesawat mulai terbang
        Box(
            Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    val t = takeoff.value
                    val boxAlpha = if (still) 0f else (1f - t * 6.5f).coerceIn(0f, 1f)
                    alpha = boxAlpha
                    val s = 0.84f + 0.16f * boxAlpha
                    scaleX = s
                    scaleY = s
                }
                .size(100.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.16f))
                .border(1.2.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(28.dp))
        )

        // Hanya pesawat putih yang melesat lurus diagonal kanan-atas searah moncongnya
        val travelPx = with(density) { 430.dp.toPx() }
        Icon(
            Icons.Filled.Flight,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    val t = takeoff.value
                    val dist = t * travelPx
                    translationX = dist * 0.70710677f
                    translationY = -dist * 0.70710677f
                    val s = 1f + t * 0.28f
                    scaleX = s
                    scaleY = s
                    alpha = if (still) 0f else (1f - (t - 0.74f).coerceAtLeast(0f) / 0.26f).coerceIn(0f, 1f)
                }
                .size(52.dp)
                .offset(x = 2.dp)
                .rotate(45f)
        )

        Column(
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = Space.Page),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Space.Md)
        ) {
            LetterFlipText(
                text = "Holiday.com",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                play = flipTitle,
                staggerMs = 45,
                charDurationMs = 400
            )
            Column(
                Modifier.graphicsLayer {
                    alpha = loadingAlpha.value
                    translationY = (1f - loadingAlpha.value) * 18f
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Space.Md)
            ) {
                Text("Menyiapkan perjalananmu...", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = .90f))
                Spacer(Modifier.height(Space.Xs))
                com.holiday.travel.ui.components.BouncingDots(Color.White, label = "Memuat")
            }
        }

        Canvas(Modifier.fillMaxWidth().height(176.dp).align(Alignment.BottomCenter)) {
            val sx = size.width / 390f
            val sy = size.height / 176f
            fun wave(y0: Float, a: Float, b: Float, c: Float, d: Float, y1: Float) = Path().apply {
                moveTo(0f, y0 * sy); cubicTo(a * sx, b * sy, c * sx, d * sy, size.width, y1 * sy)
                lineTo(size.width, size.height); lineTo(0f, size.height); close()
            }
            drawPath(wave(44f, 75f, 14f, 220f, 48f, 36f), HolidayColors.Sky.copy(alpha = .35f))
            drawPath(wave(72f, 90f, 42f, 265f, 82f, 66f), HolidayColors.Sky.copy(alpha = .55f))
            drawPath(wave(106f, 80f, 128f, 260f, 104f, 98f), HolidayColors.WaveMid.copy(alpha = .75f))
            drawPath(wave(138f, 95f, 118f, 295f, 134f, 136f), HolidayColors.WaveLight.copy(alpha = .85f))
        }
    }
}

// ---------- HL-02 Perkenalan ----------

@Composable
internal fun OnboardingScreen(vm: HolidayViewModel, nav: NavController) {
    OnboardingContent(
        onSkip = { vm.finishOnboarding(); nav.goHome(vm) },
        onNext = { vm.finishOnboarding(); nav.navigate(Route.Login) { popUpTo(Route.Onboarding) { inclusive = true } } }
    )
}

@Composable
private fun OnboardingContent(onSkip: () -> Unit, onNext: () -> Unit) {
    Page(gap = Space.Lg, footer = {
        HolidayButton("Lanjut", onNext)
    }) {
        Photo(R.drawable.pantai, "Pantai tropis saat matahari terbenam", Modifier.fillMaxWidth().height(224.dp).clip(Radius.Xl))
        com.holiday.travel.ui.components.MaskRise("Rencanakan liburan dalam satu aplikasi", MaterialTheme.typography.headlineLarge, HolidayColors.Ink)
        Text("Cari hotel, pesawat, dan kereta dalam satu tempat.", style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        HolidayButton("Lewati", onSkip, kind = ButtonKind.Secondary)
    }
}

// ---------- HL-03 Masuk & Daftar (Supabase Auth Asli) ----------

@Composable
internal fun LoginScreen(vm: HolidayViewModel, nav: NavController) {
    val context = LocalContext.current
    val notice = rememberNotice()
    val scope = rememberCoroutineScope()

    var mode by rememberSaveable { mutableStateOf("Masuk") } // "Masuk" | "Daftar"
    var useOtp by rememberSaveable { mutableStateOf(false) }
    var fullName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("+62") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var oauthBusy by remember { mutableStateOf<String?>(null) }
    var oauthInfo by remember { mutableStateOf<Pair<String, String>?>(null) }
    var legal by remember { mutableStateOf(false) }

    fun launchOAuth(provider: String) {
        if (busy || oauthBusy != null) return
        oauthBusy = provider
        scope.launch {
            vm.prepareOAuthUrl(provider)
                .onSuccess { url ->
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        .onFailure { notice("Tidak ada browser tersedia untuk login $provider.") }
                }
                .onFailure { err ->
                    val label = provider.replaceFirstChar { it.uppercase() }
                    oauthInfo = "Konfigurasi Login $label" to (err.message ?: "Gagal memulai login $label.")
                }
            oauthBusy = null
        }
    }

    LightStatusIcons()
    Column(Modifier.fillMaxSize().background(HolidayColors.Surface).imePadding().verticalScroll(rememberScrollState())) {
        Column(
            Modifier.fillMaxWidth().background(HolidayColors.Brand).statusBarsPadding()
                .padding(horizontal = Space.Page).padding(top = Space.Md, bottom = Space.Xxl),
            verticalArrangement = Arrangement.spacedBy(Space.Md)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
                if (nav.previousBackStackEntry != null) CircleIconButton(Icons.Outlined.ChevronLeft, "Kembali", { nav.popBackStack() }, inverse = true)
                BrandMark(inverse = true, large = true, animated = true, repeatIntervalMs = 5800L)
            }
            LoginBanner()
        }
        Column(
            Modifier.offset(y = (-16).dp).fillMaxWidth().clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(HolidayColors.Surface).padding(horizontal = Space.Page).padding(top = Space.Xxl).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(Space.Md)
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Xs)) {
                Text(
                    if (mode == "Daftar") "Buat akun baru" else "Selamat datang",
                    style = MaterialTheme.typography.headlineLarge,
                    color = HolidayColors.Ink
                )
                Text(
                    if (mode == "Daftar") "Daftar untuk menyimpan pesanan, e-tiket, dan profil."
                    else "Masuk untuk mengakses pesanan dan pemesanan tiket.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HolidayColors.InkMuted,
                    textAlign = TextAlign.Center
                )
            }

            PillTabs(listOf("Masuk", "Daftar"), mode, {
                mode = it
                error = null
                if (it == "Daftar") useOtp = false
            })

            if (mode == "Daftar") {
                LabeledField(
                    "Nama lengkap", fullName, { fullName = it; error = null },
                    placeholder = "Nama sesuai identitas"
                )
                LabeledField(
                    "Nomor HP", phone, { phone = it; error = null },
                    placeholder = "+62 812 3456 7890",
                    keyboard = KeyboardType.Phone
                )
            }

            LabeledField(
                "Email", email, { email = it.trim(); error = null },
                placeholder = "nama@email.com",
                keyboard = KeyboardType.Email,
                imeAction = if (useOtp) ImeAction.Done else ImeAction.Next
            )

            if (!useOtp) {
                PasswordField(
                    label = "Kata sandi",
                    value = password,
                    onValueChange = { password = it; error = null },
                    placeholder = if (mode == "Daftar") "Minimal 6 karakter" else "Masukkan kata sandi"
                )
            }

            if (error != null) {
                Text(error!!, style = MaterialTheme.typography.bodySmall, color = HolidayColors.Error)
            }

            HolidayButton(
                text = when {
                    useOtp -> "Kirim kode OTP ke email"
                    mode == "Daftar" -> "Daftar sekarang"
                    else -> "Masuk"
                },
                busy = busy,
                onClick = {
                    if (!vm.validEmail(email)) {
                        error = "Masukkan email lengkap, contoh nama@email.com."
                        return@HolidayButton
                    }
                    if (mode == "Daftar") {
                        if (fullName.trim().length < 2) { error = "Tulis nama lengkap minimal 2 huruf."; return@HolidayButton }
                        if (!validPhone(phone)) { error = "Nomor HP harus 9–15 digit."; return@HolidayButton }
                        if (password.length < 6) { error = "Kata sandi minimal 6 karakter."; return@HolidayButton }
                    } else if (!useOtp && password.length < 6) {
                        error = "Masukkan kata sandi minimal 6 karakter."
                        return@HolidayButton
                    }

                    busy = true
                    error = null
                    scope.launch {
                        when {
                            useOtp -> vm.sendSupabaseOtp(email, OtpPurpose.Login)
                                .onSuccess {
                                    notice("Kode OTP dikirim ke $email")
                                    nav.navigate(Route.Otp)
                                }
                                .onFailure { error = it.message }
                            mode == "Daftar" -> vm.signUpWithPassword(email, password, fullName, phone)
                                .onSuccess { signedInNow ->
                                    if (signedInNow) {
                                        notice("Akun berhasil dibuat!")
                                        nav.afterSignIn(vm)
                                    } else {
                                        notice("Kode verifikasi dikirim ke $email")
                                        nav.navigate(Route.Otp)
                                    }
                                }
                                .onFailure { error = it.message }
                            else -> vm.signInWithPassword(email, password)
                                .onSuccess {
                                    notice("Berhasil masuk!")
                                    nav.afterSignIn(vm)
                                }
                                .onFailure { error = it.message }
                        }
                        busy = false
                    }
                }
            )

            if (mode == "Masuk") {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextLink(
                        if (useOtp) "Masuk dengan email & kata sandi" else "Atau masuk dengan kode OTP email",
                        { useOtp = !useOtp; error = null },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            HolidayButton(
                "Lanjutkan dengan Google",
                { launchOAuth("google") },
                kind = ButtonKind.Secondary,
                busy = oauthBusy == "google",
                leading = { Image(painterResource(R.drawable.ic_google), null, Modifier.size(20.dp)) }
            )
            HolidayButton(
                "Lanjutkan dengan Apple",
                { launchOAuth("apple") },
                kind = ButtonKind.Secondary,
                busy = oauthBusy == "apple",
                leading = { Image(painterResource(R.drawable.ic_apple), null, Modifier.size(20.dp)) }
            )
            HolidayButton("Lihat-lihat dulu", { vm.afterLogin = null; nav.goHome(vm) }, kind = ButtonKind.Secondary)

            if (mode == "Masuk") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(Radius.Lg)
                        .background(HolidayColors.Background)
                        .border(1.dp, HolidayColors.OutlineSoft, Radius.Lg)
                        .padding(Space.Md),
                    verticalArrangement = Arrangement.spacedBy(Space.Sm)
                ) {
                    Text(
                        "Akun uji coba terdaftar (sandi: password123)",
                        style = MaterialTheme.typography.labelSmall,
                        color = HolidayColors.InkMuted
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                        PRE_REGISTERED_TEST_ACCOUNTS.forEach { acc ->
                            val isAdmin = acc.role == "super_admin"
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(Radius.Pill)
                                    .background(if (isAdmin) HolidayColors.Brand.copy(alpha = 0.12f) else HolidayColors.Surface)
                                    .border(
                                        1.dp,
                                        if (isAdmin) HolidayColors.Brand.copy(alpha = 0.55f) else HolidayColors.OutlineSoft,
                                        Radius.Pill
                                    )
                                    .clickable(role = Role.Button) {
                                        useOtp = false
                                        email = acc.email
                                        password = acc.password
                                        error = null
                                        notice("Terisi: ${acc.fullName} (${acc.email})")
                                    }
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    acc.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isAdmin) HolidayColors.Deep else HolidayColors.Ink,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth().padding(bottom = Space.Xxl), horizontalArrangement = Arrangement.Center) {
                TextLink("Syarat Layanan · Kebijakan Privasi", { legal = true }, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    if (legal) InfoDialog("Syarat dan privasi", TERMS_NOTE) { legal = false }
    oauthInfo?.let { (title, body) -> InfoDialog(title, body) { oauthInfo = null } }
}

@Composable
private fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val borderColor = if (focused) HolidayColors.Brand else HolidayColors.OutlineSoft
    Column(
        Modifier.fillMaxWidth().clip(Radius.Md).background(HolidayColors.Surface)
            .border(if (focused) 2.dp else 1.dp, borderColor, Radius.Md)
            .padding(horizontal = Space.Lg, vertical = Space.Md),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = HolidayColors.Ink)
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                interactionSource = source,
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = HolidayColors.Ink),
                cursorBrush = SolidColor(HolidayColors.Brand),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                modifier = Modifier.weight(1f).semantics { contentDescription = label },
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = HolidayColors.InkMuted)
                        inner()
                    }
                }
            )
            Icon(
                if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = if (visible) "Sembunyikan sandi" else "Tampilkan sandi",
                tint = HolidayColors.InkMuted,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(role = Role.Button) { visible = !visible }
            )
        }
    }
}

@Composable
private fun LoginBanner() {
    val still = com.holiday.travel.ui.components.LocalReduceMotion.current
    val infinite = rememberInfiniteTransition(label = "loginSky")
    val flightProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4400, easing = LinearEasing)),
        label = "pesawatTerbang"
    )
    val cloudShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "awanGeser"
    )
    val sunPulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sinarMatahari"
    )

    val skyBrush = remember {
        Brush.verticalGradient(
            listOf(Color(0xFF136091), Color(0xFF1E7FB8), Color(0xFF2E9BD8))
        )
    }

    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(124.dp)
            .clip(Radius.Xl)
            .background(skyBrush)
            .border(1.dp, Color.White.copy(alpha = .20f), Radius.Xl)
            .semantics { }
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val planeSizePx = with(density) { 28.dp.toPx() }

        fun flightPoint(u: Float, w: Float, h: Float): Offset {
            val x = u * w
            val y = h * (0.68f - 0.44f * u - 0.13f * sin(u * PI).toFloat())
            return Offset(x, y)
        }

        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val sx = w / 350f
            val sy = h / 124f
            val p = if (still) 0.56f else flightProgress
            val cloudP = if (still) 0.25f else cloudShift
            val pulse = if (still) 1f else sunPulse

            // Matahari & pendaran cahaya lembut kanan atas
            val sunCenter = Offset(w - 42.dp.toPx(), 28.dp.toPx())
            drawCircle(
                color = HolidayColors.Sky.copy(alpha = 0.20f),
                radius = 28.dp.toPx() * pulse,
                center = sunCenter
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.30f),
                radius = 15.dp.toPx(),
                center = sunCenter
            )

            // Awan tipis bergerak pelan (parallax langit)
            fun drawCloud(baseX: Float, cy: Float, scale: Float, alpha: Float) {
                val span = w + 110.dp.toPx()
                val rawX = baseX - cloudP * span
                val cx = ((rawX % span) + span) % span - 55.dp.toPx()
                val r = 10.dp.toPx() * scale
                val c = Color.White.copy(alpha = alpha)
                drawCircle(c, radius = r, center = Offset(cx, cy))
                drawCircle(c, radius = r * 1.25f, center = Offset(cx + r * 0.95f, cy - r * 0.25f))
                drawCircle(c, radius = r * 0.92f, center = Offset(cx + r * 2.0f, cy + r * 0.05f))
            }
            drawCloud(w * 0.22f, h * 0.25f, 0.95f, 0.18f)
            drawCloud(w * 0.68f, h * 0.34f, 0.78f, 0.14f)
            drawCloud(w * 0.98f, h * 0.20f, 0.65f, 0.12f)

            // Ombak laut lembut di bagian bawah
            val waveShift = sin(cloudP * 2f * PI).toFloat() * 10f
            fun wave(y0: Float, a: Float, b: Float, c: Float, d: Float, y1: Float) = Path().apply {
                moveTo(0f, y0 * sy)
                cubicTo((a + waveShift) * sx, b * sy, (c - waveShift) * sx, d * sy, w, y1 * sy)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wave(76f, 95f, 52f, 215f, 62f, 84f), HolidayColors.Brand.copy(alpha = .58f))
            drawPath(wave(90f, 110f, 72f, 235f, 82f, 98f), HolidayColors.Sky.copy(alpha = .48f))
            drawPath(wave(104f, 125f, 92f, 240f, 100f, 110f), HolidayColors.WaveLight.copy(alpha = .70f))

            // Jejak asap / contrail melengkung & kepulan awan putih di belakang pesawat
            val headU = -0.12f + p * 1.26f
            val trailSpan = 0.48f
            val segments = 18
            for (s in 0 until segments) {
                val f0 = s / segments.toFloat()
                val f1 = (s + 1) / segments.toFloat()
                val u0 = headU - f0 * trailSpan
                val u1 = headU - f1 * trailSpan
                if (u0 < -0.18f || u1 > 1.18f) continue
                val pt0 = flightPoint(u0, w, h)
                val pt1 = flightPoint(u1, w, h)
                val segAlpha = ((1f - f1) * (1f - f1) * 0.68f).coerceIn(0f, 1f)
                drawLine(
                    color = Color.White.copy(alpha = segAlpha),
                    start = pt0,
                    end = pt1,
                    strokeWidth = (4.2f - f1 * 2.6f).coerceAtLeast(1.2f).dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 14 kepulan asap mengembang lembut mengikuti jalur terbang pesawat
            val puffCount = 14
            for (k in 1..puffCount) {
                val age = k / puffCount.toFloat()
                val puffU = headU - k * 0.032f
                if (puffU < -0.16f || puffU > 1.16f) continue
                val basePt = flightPoint(puffU, w, h)
                val driftY = age * 7.5.dp.toPx() + sin(k * 1.85f + p * 2f * PI).toFloat() * age * 3.5.dp.toPx()
                val driftX = -age * 3.dp.toPx()
                val center = Offset(basePt.x + driftX, basePt.y + driftY)
                val outerR = (3.0f + age * 8.2f).dp.toPx()
                val innerR = (2.0f + age * 4.8f).dp.toPx()
                val fade = (1f - age).let { it * it }
                drawCircle(
                    color = Color.White.copy(alpha = fade * 0.36f),
                    radius = outerR,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = fade * 0.72f),
                    radius = innerR,
                    center = Offset(center.x, center.y - 1.dp.toPx())
                )
            }

            // Pendaran tipis di belakang mesin jet
            if (headU in -0.05f..1.08f) {
                val tailPt = flightPoint(headU - 0.025f, w, h)
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = 5.5.dp.toPx(),
                    center = tailPt
                )
            }
        }

        // Ikon pesawat bergerak halus di GPU mengikuti kurva & sudut hidung otomatis
        Icon(
            Icons.Filled.Flight,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer {
                    val p = if (still) 0.56f else flightProgress
                    val u = -0.12f + p * 1.26f
                    val pt = flightPoint(u, widthPx, heightPx)
                    val dyDu = heightPx * (-0.44f - 0.13f * PI.toFloat() * cos(u * PI).toFloat())
                    val headingDeg = (atan2(dyDu.toDouble(), widthPx.toDouble()) * 180.0 / PI).toFloat()
                    translationX = pt.x - planeSizePx / 2f
                    translationY = pt.y - planeSizePx / 2f
                    rotationZ = headingDeg + 90f
                    alpha = when {
                        u < -0.06f -> ((u + 0.12f) / 0.06f).coerceIn(0f, 1f)
                        u > 1.04f -> ((1.14f - u) / 0.10f).coerceIn(0f, 1f)
                        else -> 1f
                    }
                }
        )
    }
}

// ---------- HL-04 Kode OTP (Verifikasi Email Supabase Auth Asli) ----------

@Composable
internal fun OtpScreen(vm: HolidayViewModel, nav: NavController) {
    val notice = rememberNotice()
    val scope = rememberCoroutineScope()
    val current = vm.pendingOtp
    var code by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var resending by remember { mutableStateOf(false) }
    var issuedAt by remember(current?.issuedAt) { mutableStateOf(current?.issuedAt ?: 0L) }
    val resendIn = rememberRemaining(issuedAt + 60_000)

    if (current == null) {
        Page(title = "Verifikasi email", onBack = { nav.popBackStack() }, brand = true) {
            Text("Sesi verifikasi sudah selesai atau kedaluwarsa. Kembali dan minta kode baru.",
                style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        }
        return
    }

    fun submit() {
        if (busy) return
        if (code.length < 6) { error = "Masukkan 6 digit kode dari email."; return }
        busy = true
        error = null
        scope.launch {
            vm.verifySupabaseOtp(code)
                .onSuccess { outcome ->
                    when (outcome) {
                        OtpOutcome.SignedIn -> { notice("Verifikasi berhasil!"); nav.afterSignIn(vm) }
                        OtpOutcome.NeedProfile -> nav.navigate(Route.NewProfile) { popUpTo(Route.Otp) { inclusive = true } }
                        OtpOutcome.EmailChanged -> { notice("Email diperbarui"); nav.popBackStack() }
                    }
                }
                .onFailure {
                    error = it.message ?: "Kode verifikasi salah atau kedaluwarsa."
                    code = ""
                }
            busy = false
        }
    }

    Page(footer = {
        HolidayButton("Verifikasi", ::submit, busy = busy)
    }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton(Icons.Outlined.ChevronLeft, "Kembali", { nav.popBackStack() })
        }
        Text("Verifikasi email", style = MaterialTheme.typography.headlineLarge, color = HolidayColors.Ink)
        Text(
            "Masukkan 6 digit kode verifikasi yang dikirim Supabase Auth ke ${current.email}. Periksa juga folder Spam bila belum masuk.",
            style = MaterialTheme.typography.bodyMedium,
            color = HolidayColors.InkMuted
        )
        OtpBoxes(code, { code = it; error = null; if (it.length == 6) submit() }, error != null)
        if (error != null) Text(error!!, style = MaterialTheme.typography.bodySmall, color = HolidayColors.Error)
        if (resendIn > 0) Text(
            "Kirim ulang dalam ${mmss(resendIn)}",
            style = MaterialTheme.typography.bodySmall,
            color = HolidayColors.InkMuted
        ) else TextLink(if (resending) "Mengirim..." else "Kirim ulang kode", {
            if (resending) return@TextLink
            resending = true
            scope.launch {
                vm.sendSupabaseOtp(current.email, current.purpose)
                    .onSuccess {
                        issuedAt = System.currentTimeMillis()
                        code = ""; error = null
                        notice("Kode baru dikirim ke ${current.email}")
                    }
                    .onFailure { error = it.message }
                resending = false
            }
        })
    }
}

@Composable
private fun OtpBoxes(value: String, onChange: (String) -> Unit, invalid: Boolean) {
    BasicTextField(
        value = value,
        onValueChange = { onChange(it.filter(Char::isDigit).take(6)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Kode verifikasi 6 digit" },
        decorationBox = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                repeat(6) { i ->
                    val focused = i == value.length.coerceAtMost(5)
                    Box(Modifier.weight(1f).height(56.dp).clip(Radius.Md).background(HolidayColors.Surface)
                        .border(if (focused || invalid) 2.dp else 1.dp,
                            when { invalid -> HolidayColors.Error; focused -> HolidayColors.Brand; else -> HolidayColors.OutlineSoft }, Radius.Md),
                        contentAlignment = Alignment.Center) {
                        Text(value.getOrNull(i)?.toString() ?: "–", style = MonoLarge,
                            color = if (i < value.length) HolidayColors.Ink else HolidayColors.InkMuted.copy(alpha = .6f))
                    }
                }
            }
        }
    )
}

// ---------- HL-05 Lengkapi profil ----------

@Composable
internal fun NewProfileScreen(vm: HolidayViewModel, nav: NavController) {
    var name by rememberSaveable { mutableStateOf(vm.profile?.name.orEmpty().takeIf { it != vm.pendingEmail.substringBefore('@') }.orEmpty()) }
    var phone by rememberSaveable { mutableStateOf(vm.profile?.phone?.ifBlank { "+62" } ?: "+62") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    Page(footer = {
        HolidayButton("Simpan profil", {
            nameError = if (name.trim().length < 2) "Tulis nama sesuai identitas, minimal 2 huruf." else null
            phoneError = if (!validPhone(phone)) "Nomor HP 9–15 digit, contoh +62 812 3456 7890." else null
            if (nameError == null && phoneError == null) { vm.completeProfile(name, phone); nav.afterSignIn(vm) }
        })
    }) {
        Text("Lengkapi profil", style = MaterialTheme.typography.headlineLarge, color = HolidayColors.Ink)
        Text("Akun untuk ${vm.pendingEmail.ifBlank { vm.profile?.email.orEmpty() }}.", style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        LabeledField("Nama lengkap", name, { name = it; nameError = null }, placeholder = "Nama sesuai identitas", error = nameError)
        LabeledField("Nomor HP", phone, { phone = it; phoneError = null }, keyboard = KeyboardType.Phone,
            imeAction = ImeAction.Done, error = phoneError)
    }
}

internal fun validPhone(value: String) = value.filter(Char::isDigit).length in 9..15

// ---------- Pratinjau ----------

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SplashPreview() = HolidayTheme { SplashContent() }

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OnboardingPreview() = HolidayTheme { OnboardingContent({}, {}) }

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun OtpBoxesPreview() = HolidayTheme {
    Column(Modifier.padding(Space.Page)) {
        OtpBoxes("1234", {}, false)
        Spacer(Modifier.width(1.dp))
        Text("Kode verifikasi", style = MonoSmall)
    }
}
