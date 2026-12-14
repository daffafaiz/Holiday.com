package com.holiday.travel.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.holiday.travel.HolidayViewModel
import com.holiday.travel.OtpPurpose
import com.holiday.travel.OtpResult
import com.holiday.travel.R
import com.holiday.travel.ui.components.BrandMark
import com.holiday.travel.ui.components.ButtonKind
import com.holiday.travel.ui.components.CircleIconButton
import com.holiday.travel.ui.components.HolidayButton
import com.holiday.travel.ui.components.HolidayCard
import com.holiday.travel.ui.components.LabeledField
import com.holiday.travel.ui.components.Page
import com.holiday.travel.ui.components.Photo
import com.holiday.travel.ui.components.PhotoCache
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

// ---------- HL-01 Splash ----------

@Composable
internal fun SplashScreen(vm: HolidayViewModel, nav: NavController) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        // Preload seluruh foto & logo katalog ke memori di Dispatchers.IO berbarengan dengan animasi lepas landas
        val warm = async { PhotoCache.preload(context.applicationContext, vm.catalog.allDrawableIds) }
        delay(1850)
        warm.await()
        if (vm.signedIn) {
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

    // Tahap 1: Pesawat diam sejenak di tengah -> melesat lurus diagonal ke kanan atas searah moncong (45°)
    val takeoff = remember { Animatable(if (still) 1f else 0f) }
    // Tahap 2: Loading "Holiday.com" + "Memeriksa sesi..." muncul setelah pesawat lepas landas
    val loadingAlpha = remember { Animatable(if (still) 1f else 0f) }

    LaunchedEffect(still) {
        if (still) return@LaunchedEffect
        delay(320)
        takeoff.animateTo(1f, tween(durationMillis = 720, easing = FastOutLinearInEasing))
        loadingAlpha.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(HolidayColors.Brand, HolidayColors.Brand, HolidayColors.Deep)))) {
        Canvas(Modifier.fillMaxSize()) {
            val c = center
            listOf(160.dp to .10f, 112.dp to .15f, 72.dp to .20f).forEach { (r, a) ->
                drawCircle(Color.White.copy(alpha = a), radius = r.toPx(), center = c, style = Stroke(1.dp.toPx()))
            }
            // Jejak garis awan lurus 45° searah moncong pesawat saat lepas landas ke kanan atas
            val t = takeoff.value
            if (!still && t in 0.02f..0.98f) {
                val maxTravel = size.maxDimension * 0.62f
                val headDist = t * maxTravel
                val tailDist = (headDist - 150.dp.toPx()).coerceAtLeast(0f)
                val invSqrt2 = 0.70710677f
                val startPt = Offset(c.x + tailDist * invSqrt2, c.y - tailDist * invSqrt2)
                val endPt = Offset(c.x + headDist * invSqrt2, c.y - headDist * invSqrt2)
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = (1f - t) * 0.72f)),
                        start = startPt,
                        end = endPt
                    ),
                    start = startPt,
                    end = endPt,
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Pesawat di tengah yang melesat lurus diagonal ke kanan atas (45° searah moncong)
        val travelPx = with(density) { 420.dp.toPx() }
        Box(
            Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    val t = takeoff.value
                    val dist = t * travelPx
                    // Gerak lurus diagonal kanan-atas tepat 45° sesuai arah moncong pesawat
                    translationX = dist * 0.70710677f
                    translationY = -dist * 0.70710677f
                    val s = 1f + t * 0.28f
                    scaleX = s
                    scaleY = s
                    alpha = (1f - (t - 0.72f).coerceAtLeast(0f) / 0.28f).coerceIn(0f, 1f)
                }
                .size(100.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.16f))
                .border(1.2.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Flight,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(50.dp).offset(x = 2.dp).rotate(45f)
            )
        }

        // Fase loading muncul bersih di tengah setelah pesawat lepas landas
        Column(
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = Space.Page)
                .graphicsLayer {
                    alpha = loadingAlpha.value
                    translationY = (1f - loadingAlpha.value) * 20f
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Space.Md)
        ) {
            Text("Holiday.com", style = MaterialTheme.typography.displaySmall, color = Color.White)
            Text("Menyiapkan perjalananmu...", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = .90f))
            Spacer(Modifier.height(Space.Xs))
            com.holiday.travel.ui.components.BouncingDots(Color.White, label = "Memuat")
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

// ---------- HL-03 Masuk ----------

@Composable
internal fun LoginScreen(vm: HolidayViewModel, nav: NavController) {
    val notice = rememberNotice()
    var email by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var legal by remember { mutableStateOf(false) }
    LightStatusIcons()
    Column(Modifier.fillMaxSize().background(HolidayColors.Surface).imePadding().verticalScroll(rememberScrollState())) {
        Column(Modifier.fillMaxWidth().background(HolidayColors.Brand).statusBarsPadding()
            .padding(horizontal = Space.Page).padding(top = Space.Lg, bottom = Space.Section),
            verticalArrangement = Arrangement.spacedBy(Space.Lg)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
                if (nav.previousBackStackEntry != null) CircleIconButton(Icons.Outlined.ChevronLeft, "Kembali", { nav.popBackStack() }, inverse = true)
                BrandMark(inverse = true, large = true)
            }
            LoginBanner()
        }
        Column(Modifier.offset(y = (-16).dp).fillMaxWidth().clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(HolidayColors.Surface).padding(horizontal = Space.Page).padding(top = Space.Xxl).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(Space.Lg)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Xs)) {
                com.holiday.travel.ui.components.MaskRise("Selamat datang", MaterialTheme.typography.headlineLarge, HolidayColors.Ink)
                Text("Masuk untuk melanjutkan perjalanan Anda.", style = MaterialTheme.typography.bodyMedium,
                    color = HolidayColors.InkMuted, textAlign = TextAlign.Center)
            }
            LabeledField("Email", email, { email = it.trim(); error = null }, placeholder = "nama@email.com",
                keyboard = KeyboardType.Email, imeAction = ImeAction.Done, error = error)
            HolidayButton("Kirim kode", {
                if (!vm.validEmail(email)) error = "Masukkan email lengkap, contoh nama@email.com."
                else { vm.issueOtp(email, OtpPurpose.Login); nav.navigate(Route.Otp) }
            })
            Spacer(Modifier.height(Space.Xs))
            HolidayButton(
                "Lanjutkan dengan Google",
                { notice("Masuk dengan Google segera hadir dengan Supabase Auth. Gunakan email untuk saat ini.") },
                kind = ButtonKind.Secondary,
                note = "Segera",
                leading = { Image(painterResource(R.drawable.ic_google), null, Modifier.size(20.dp)) }
            )
            HolidayButton(
                "Lanjutkan dengan Apple",
                { notice("Masuk dengan Apple segera hadir dengan Supabase Auth. Gunakan email untuk saat ini.") },
                kind = ButtonKind.Secondary,
                note = "Segera",
                leading = { Image(painterResource(R.drawable.ic_apple), null, Modifier.size(20.dp)) }
            )
            HolidayButton("Lihat-lihat dulu", { vm.afterLogin = null; nav.goHome(vm) }, kind = ButtonKind.Secondary)
            Row(Modifier.fillMaxWidth().padding(bottom = Space.Xxl), horizontalArrangement = Arrangement.Center) {
                TextLink("Syarat Layanan · Kebijakan Privasi", { legal = true }, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    if (legal) InfoDialog("Syarat dan privasi", TERMS_NOTE) { legal = false }
}

@Composable
private fun LoginBanner() {
    Box(Modifier.fillMaxWidth().height(128.dp).clip(Radius.Xl).background(HolidayColors.Deep.copy(alpha = .7f))
        .border(1.dp, Color.White.copy(alpha = .15f), Radius.Xl).semantics { }) {
        Canvas(Modifier.fillMaxSize()) {
            val sx = size.width / 350f
            val sy = size.height / 128f
            fun wave(y0: Float, a: Float, b: Float, c: Float, d: Float, y1: Float) = Path().apply {
                moveTo(0f, y0 * sy); cubicTo(a * sx, b * sy, c * sx, d * sy, size.width, y1 * sy)
                lineTo(size.width, size.height); lineTo(0f, size.height); close()
            }
            drawPath(wave(78f, 95f, 52f, 215f, 62f, 86f), HolidayColors.Brand.copy(alpha = .55f))
            drawPath(wave(94f, 110f, 74f, 235f, 84f, 102f), HolidayColors.Sky.copy(alpha = .45f))
            drawPath(wave(110f, 125f, 96f, 240f, 104f, 116f), HolidayColors.WaveLight.copy(alpha = .65f))
        }
        Box(Modifier.align(Alignment.TopEnd).padding(top = Space.Lg, end = 28.dp).size(36.dp).clip(CircleShape)
            .background(HolidayColors.Sky.copy(alpha = .35f)))
        Icon(Icons.Filled.Flight, null, tint = Color.White, modifier = Modifier.align(Alignment.Center).size(30.dp).offset(x = 1.dp).rotate(45f))
    }
}

// ---------- HL-04 Kode OTP ----------

@Composable
internal fun OtpScreen(vm: HolidayViewModel, nav: NavController) {
    val notice = rememberNotice()
    var challenge by remember { mutableStateOf(vm.otp) }
    var code by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var issuedAt by remember { mutableStateOf(challenge?.issuedAt ?: 0L) }
    val resendIn = rememberRemaining(issuedAt + 60_000)
    val current = challenge
    if (current == null) {
        Page(title = "Verifikasi email", onBack = { nav.popBackStack() }, brand = true) {
            Text("Kode ini sudah dipakai atau kedaluwarsa. Kembali dan minta kode baru.",
                style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        }
        return
    }
    fun submit() {
        if (code.length < 6) { error = "Masukkan 6 digit kode."; return }
        when (val r = vm.verifyOtp(code)) {
            OtpResult.SignedIn -> nav.afterSignIn(vm)
            OtpResult.NeedProfile -> nav.navigate(Route.NewProfile) { popUpTo(Route.Otp) { inclusive = true } }
            OtpResult.EmailChanged -> { notice("Email diperbarui"); nav.popBackStack() }
            is OtpResult.Wrong -> { error = "Kode salah. Sisa ${r.left} percobaan."; code = "" }
            OtpResult.Expired -> error = "Kode kedaluwarsa. Minta kode baru."
            OtpResult.Locked -> error = "Percobaan habis. Minta kode baru."
        }
    }
    Page(footer = {
        HolidayCard(color = HolidayColors.Mist.copy(alpha = .7f), padding = Space.Xl) {
            Text("Mode demo", style = MaterialTheme.typography.titleMedium, color = HolidayColors.OnMist)
            Text("Email belum dikirim sungguhan di versi ini. Kode untuk ${current.email}:",
                style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
            Text(current.code, style = MonoLarge, color = HolidayColors.Ink)
        }
        HolidayButton("Verifikasi", ::submit)
    }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton(Icons.Outlined.ChevronLeft, "Kembali", { nav.popBackStack() })
        }
        Text("Verifikasi email", style = MaterialTheme.typography.headlineLarge, color = HolidayColors.Ink)
        Text("Masukkan 6 digit yang dikirim ke ${current.email}.", style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        OtpBoxes(code, { code = it; error = null; if (it.length == 6) submit() }, error != null)
        if (error != null) Text(error!!, style = MaterialTheme.typography.bodySmall, color = HolidayColors.Error)
        if (resendIn > 0) Text("Kirim ulang dalam ${mmss(resendIn)} · Kode berlaku 5 menit.",
            style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        else TextLink("Kirim ulang kode", {
            challenge = vm.issueOtp(current.email, current.purpose)
            issuedAt = challenge!!.issuedAt
            code = ""; error = null
            notice("Kode baru dibuat")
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
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("+62") }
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
        Text("Akun baru untuk ${vm.pendingEmail}.", style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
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
        Text("Kode demo", style = MonoSmall)
    }
}
