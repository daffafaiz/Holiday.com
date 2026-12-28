package com.holiday.travel.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.holiday.travel.BuildConfig
import com.holiday.travel.Device
import com.holiday.travel.HolidayViewModel
import com.holiday.travel.OtpPurpose
import com.holiday.travel.SavedTraveler
import com.holiday.travel.code
import com.holiday.travel.displayName
import com.holiday.travel.hotelNightPrice
import com.holiday.travel.money
import com.holiday.travel.score
import com.holiday.travel.ui.components.ButtonKind
import com.holiday.travel.ui.components.Callout
import com.holiday.travel.ui.components.HolidayButton
import com.holiday.travel.ui.components.HolidayCard
import com.holiday.travel.ui.components.InfoCard
import com.holiday.travel.ui.components.LabeledField
import com.holiday.travel.ui.components.LazyPage
import com.holiday.travel.ui.components.Page
import com.holiday.travel.ui.components.Photo
import com.holiday.travel.ui.components.PillTabs
import com.holiday.travel.ui.components.ProfileAvatar
import com.holiday.travel.ui.components.SectionTitle
import com.holiday.travel.ui.components.SelectField
import com.holiday.travel.ui.components.Tab
import com.holiday.travel.ui.components.Tag
import com.holiday.travel.ui.components.TextLink
import com.holiday.travel.ui.components.Tone
import com.holiday.travel.ui.components.rememberNotice
import com.holiday.travel.ui.theme.HolidayColors
import com.holiday.travel.ui.theme.appTheme
import com.holiday.travel.ui.theme.Radius
import com.holiday.travel.ui.theme.Space
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ---------- HL-17 Tersimpan ----------

@Composable
internal fun SavedScreen(vm: HolidayViewModel, nav: NavController) {
    val notice = rememberNotice()
    var tab by rememberSaveable { mutableStateOf("Hotel") }
    val savedIds = vm.savedIdsCache
    val hotels = remember(savedIds) { savedIds.mapNotNull(vm::hotel) }
    val byCity = remember(hotels) { hotels.groupBy { it.getString("k") } }
    LazyPage(title = "Tersimpan", footer = {
        Callout("Temukan penginapan untuk disimpan", "Jelajahi hotel") { nav.openTab(vm, Tab.Explore) }
    }) {
        item(key = "tabs") { PillTabs(listOf("Hotel", "Destinasi"), tab, { tab = it }) }
        if (hotels.isEmpty()) {
            item(key = "empty") {
                Text("Belum ada yang disimpan. Ketuk ikon hati di halaman hotel untuk menyimpannya di sini.",
                    style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
            }
        }
        if (tab == "Hotel") byCity.forEach { (city, list) ->
            item(key = "city-header-$city") {
                InfoCard("Daftar ${vm.catalog.city(city).displayName}", "${list.size} hotel tersimpan")
            }
            items(list, key = { it.code }) { h ->
                Column(verticalArrangement = Arrangement.spacedBy(Space.Sm)) {
                    Box(Modifier.fillMaxWidth().height(144.dp).clip(Radius.Xl)) {
                        Photo(vm.catalog.cover(h), h.displayName, Modifier.fillMaxWidth().height(144.dp))
                        Box(Modifier.align(Alignment.TopEnd).padding(Space.Md).size(48.dp).clip(CircleShape).background(HolidayColors.Surface.copy(alpha = .95f))
                            .clickable(role = Role.Button) { vm.toggleSaved(h.code); notice("Dihapus dari Tersimpan") }
                            .semantics { contentDescription = "Hapus ${h.displayName} dari tersimpan" }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Favorite, null, tint = HolidayColors.Error)
                        }
                    }
                    InfoCard(h.displayName, "${h.getString("area")} · ${score(h.getDouble("sk"))} · mulai ${money(hotelNightPrice(h, vm.search.start))}/malam",
                        onClick = { nav.navigate(Route.hotel(h.code)) })
                }
            }
        } else items(byCity.keys.toList(), key = { "dest-$it" }) { city ->
            val c = vm.catalog.city(city)
            InfoCard(c.displayName, "${c.getString("p")} · ${byCity[city]!!.size} hotel tersimpan · ${vm.hotelsIn(city)} penginapan", onClick = {
                vm.commitSearch(vm.search.copy(kind = "Hotel", city = city, hotelId = "")); nav.navigate(Route.Results)
            })
        }
    }
}

// ---------- HL-19 Akun ----------

@Composable
internal fun AccountScreen(vm: HolidayViewModel, nav: NavController) {
    var legal by remember { mutableStateOf(false) }
    val p = vm.profile
    Page(title = "Akun") {
        if (p == null) {
            InfoCard("Masuk atau daftar", "Simpan pesanan, penumpang, dan voucher di akunmu.", onClick = { nav.needLogin(vm, "akun") })
            MenuCard("Pusat bantuan", "FAQ seputar pemesanan") { nav.navigate(Route.help()) }
        } else {
            HolidayCard(onClick = { nav.navigate(Route.EditProfile) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
                    ProfileAvatar(p.name, p.avatar, size = 56.dp, contentDescriptionLabel = "Foto profil ${p.name}")
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                            Text(p.name, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                            if (p.isAdmin) Tag(p.roleLabel, Tone.PromoSolid)
                        }
                        Text("${p.email} · Ubah profil", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = HolidayColors.InkMuted)
                }
            }
            if (p.isAdmin) {
                InfoCard(
                    "Panel Super Admin",
                    "Akses administrator aktif · ${vm.catalog.hotels.size} hotel, ${vm.catalog.tickets("Pesawat").size} penerbangan, ${vm.catalog.tickets("Kereta").size} kereta terdaftar di katalog."
                )
            }
            MenuCard("Penumpang tersimpan", "Kelola data penumpang") { nav.navigate(Route.Travelers) }
            MenuCard("Log pemesanan", "Catatan pesan, bayar, dan batal") { nav.navigate(Route.BookingLog) }
            MenuCard("Ulasan saya", "Riwayat ulasan") { nav.navigate("ulasan-saya") }
            MenuCard("Pengaturan", "Mode gelap, notifikasi, dan animasi") { nav.navigate(Route.Settings) }
            MenuCard("Keamanan dan perangkat", "Sesi di HP ini dan hapus akun") { nav.navigate(Route.Security) }
            MenuCard("Pusat bantuan", "FAQ dan tiket bantuan") { nav.navigate(Route.help()) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Versi ${BuildConfig.VERSION_NAME} · ", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
            TextLink("Syarat layanan dan privasi", { legal = true }, style = MaterialTheme.typography.bodySmall)
        }
        if (p != null) HolidayButton("Keluar", { nav.navigate(Route.Logout) }, kind = ButtonKind.DangerOutline)
    }
    if (legal) InfoDialog("Syarat dan privasi", TERMS_NOTE) { legal = false }
}

@Composable
private fun MenuCard(title: String, body: String, onClick: () -> Unit) = InfoCard(title, body, onClick = onClick)

@Composable
internal fun MyReviewsScreen(vm: HolidayViewModel, nav: NavController) {
    val list by produceState(initialValue = emptyList<com.holiday.travel.LocalReview>(), vm.owner, vm.revision) {
        value = withContext(Dispatchers.IO) { vm.owner?.let { vm.bookings.reviews(it) }.orEmpty() }
    }
    Page(title = "Ulasan saya", onBack = { nav.popBackStack() }) {
        if (list.isEmpty()) Text("Belum ada ulasan. Setelah menginap selesai, buka pesanan lalu pilih Beri ulasan.",
            style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        list.forEach { r -> InfoCard("${r.title} · ${r.score}/10", "“${r.body}”" + if (r.photo.isNotEmpty()) " · 1 foto" else "") }
    }
}

// ---------- HL-20 Ubah profil ----------

private fun saveSquareAvatar(context: Context, source: Bitmap): String {
    val side = minOf(source.width, source.height)
    val left = (source.width - side) / 2
    val top = (source.height - side) / 2
    val cropped = Bitmap.createBitmap(source, left, top, side, side)
    val scaled = Bitmap.createScaledBitmap(cropped, 320, 320, true)
    if (cropped !== source && cropped !== scaled) cropped.recycle()
    val file = File(context.filesDir, "avatar-${UUID.randomUUID()}.jpg")
    file.outputStream().use { scaled.compress(Bitmap.CompressFormat.JPEG, 86, it) }
    if (scaled !== source) scaled.recycle()
    return file.absolutePath
}

private fun saveSquareAvatarUri(context: Context, uri: Uri): String {
    val bmp = context.contentResolver.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it) }
        ?: error("Gambar tidak bisa dibaca")
    return try { saveSquareAvatar(context, bmp) } finally { bmp.recycle() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditProfileScreen(vm: HolidayViewModel, nav: NavController) {
    val context = LocalContext.current
    val notice = rememberNotice()
    val scope = rememberCoroutineScope()
    val p = vm.profile ?: run { nav.popBackStack(); return }
    var name by rememberSaveable { mutableStateOf(p.name) }
    var email by rememberSaveable { mutableStateOf(p.email) }
    var phone by rememberSaveable { mutableStateOf(p.phone) }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }
    var showPhotoSheet by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching { saveSquareAvatarUri(context, uri) }
            .onSuccess { path -> vm.updateAvatar(path); notice("Foto profil diperbarui") }
            .onFailure { notice("Foto gagal dimuat. Pilih gambar lain.") }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp == null) return@rememberLauncherForActivityResult
        runCatching { saveSquareAvatar(context, bmp) }
            .onSuccess { path -> vm.updateAvatar(path); notice("Foto profil diperbarui") }
            .onFailure { notice("Foto gagal disimpan. Coba lagi.") }
    }

    Page(title = "Ubah profil", onBack = { nav.popBackStack() }, footer = {
        HolidayButton("Simpan perubahan", {
            val changedEmail = !email.equals(p.email, ignoreCase = true)
            errors = buildMap {
                if (name.trim().length < 2) put("name", "Tulis nama sesuai identitas.")
                if (!validPhone(phone)) put("phone", "Nomor HP 9–15 digit.")
                if (!vm.validEmail(email)) put("email", "Masukkan email lengkap.")
                else if (changedEmail && vm.account.find(email.trim().lowercase()) != null) put("email", "Email ini sudah dipakai akun lain.")
            }
            if (errors.isNotEmpty()) return@HolidayButton
            vm.updateProfile(name, phone)
            if (changedEmail) {
                saving = true
                scope.launch {
                    vm.sendSupabaseOtp(email, OtpPurpose.ChangeEmail)
                        .onSuccess { notice("Kode verifikasi dikirim ke $email"); nav.navigate(Route.Otp) }
                        .onFailure { notice(it.message ?: "Gagal mengirim kode perubahan email.") }
                    saving = false
                }
            } else {
                notice("Profil tersimpan")
                nav.popBackStack()
            }
        }, busy = saving)
    }) {
        // Kartu foto profil interaktif dengan tombol edit & sinkron langsung ke Beranda + Akun
        Row(
            Modifier
                .fillMaxWidth()
                .clip(Radius.Xl)
                .background(Brush.linearGradient(listOf(HolidayColors.Brand, HolidayColors.DeepFill)))
                .clickable(role = Role.Button, onClickLabel = "Ubah foto profil") { showPhotoSheet = true }
                .padding(Space.Xl),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.Lg)
        ) {
            Box(Modifier.size(84.dp)) {
                ProfileAvatar(
                    name = name.ifBlank { p.name },
                    avatarPath = p.avatar,
                    size = 84.dp,
                    inverse = true,
                    contentDescriptionLabel = "Foto profil"
                )
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(HolidayColors.Surface)
                        .border(1.5.dp, HolidayColors.Brand, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.PhotoCamera, null, tint = HolidayColors.BrandText, modifier = Modifier.size(16.dp))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.Xs)) {
                Text(name.ifBlank { p.name }, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(p.email, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
                Row(
                    Modifier
                        .padding(top = 2.dp)
                        .clip(Radius.Pill)
                        .background(Color.White.copy(alpha = 0.22f))
                        .border(1.dp, Color.White.copy(alpha = 0.45f), Radius.Pill)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Outlined.Edit, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("Ubah foto profil", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
        }
        LabeledField("Nama lengkap", name, { name = it }, error = errors["name"])
        LabeledField("Email", email, { email = it.trim() }, keyboard = KeyboardType.Email, error = errors["email"],
            helper = "Perubahan email memerlukan kode OTP.")
        LabeledField("Nomor HP", phone, { phone = it }, keyboard = KeyboardType.Phone, error = errors["phone"])
    }

    if (showPhotoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhotoSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = HolidayColors.Surface
        ) {
            Column(
                Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Xxl).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(Space.Sm)
            ) {
                SectionTitle("Ubah foto profil", style = MaterialTheme.typography.titleLarge)
                HolidayCard(onClick = {
                    showPhotoSheet = false
                    gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
                        Icon(Icons.Outlined.PhotoLibrary, null, tint = HolidayColors.Brand)
                        Column(Modifier.weight(1f)) {
                            Text("Pilih dari galeri", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                            Text("Foto akan dipotong bulat & disinkronkan ke Beranda", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                        }
                    }
                }
                HolidayCard(onClick = {
                    showPhotoSheet = false
                    try { camera.launch(null) } catch (_: ActivityNotFoundException) { notice("Aplikasi kamera tidak ditemukan. Pilih dari galeri.") }
                }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
                        Icon(Icons.Outlined.PhotoCamera, null, tint = HolidayColors.Brand)
                        Column(Modifier.weight(1f)) {
                            Text("Ambil dari kamera", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                            Text("Gunakan foto langsung dari kamera HP", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                        }
                    }
                }
                if (p.avatar.isNotEmpty()) {
                    HolidayCard(onClick = {
                        showPhotoSheet = false
                        vm.updateAvatar("")
                        notice("Foto profil dihapus")
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
                            Icon(Icons.Outlined.DeleteOutline, null, tint = HolidayColors.Error)
                            Text("Hapus foto profil", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Error)
                        }
                    }
                }
            }
        }
    }
}

// ---------- HL-21 Penumpang tersimpan ----------

private val birthFmt = DateTimeFormatter.ofPattern("ddMMuuuu")
    .withResolverStyle(java.time.format.ResolverStyle.STRICT)

// Keep only digits in the editable value so backspace skips the separators.
private val birthMask = VisualTransformation { input ->
    val display = buildString {
        input.text.forEachIndexed { index, digit ->
            append(digit)
            if (index == 1 || index == 3) append('/')
        }
    }
    TransformedText(AnnotatedString(display), object : OffsetMapping {
        override fun originalToTransformed(offset: Int) = when {
            offset >= 4 -> offset + 2
            offset >= 2 -> offset + 1
            else -> offset
        }

        override fun transformedToOriginal(offset: Int) = when {
            offset >= 6 -> offset - 2
            offset >= 3 -> offset - 1
            else -> offset
        }
    })
}

@Composable
internal fun TravelersScreen(vm: HolidayViewModel, nav: NavController) {
    val notice = rememberNotice()
    var version by remember { mutableIntStateOf(0) }
    val list by produceState(initialValue = emptyList<SavedTraveler>(), version) {
        value = withContext(Dispatchers.IO) { vm.account.travelers() }
    }
    var editing by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var birth by rememberSaveable { mutableStateOf("") }
    var idType by rememberSaveable { mutableStateOf("KTP") }
    var identity by rememberSaveable { mutableStateOf("") }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }
    var removing by remember { mutableStateOf<SavedTraveler?>(null) }
    fun reset() { editing = ""; name = ""; birth = ""; idType = "KTP"; identity = ""; errors = emptyMap() }
    Page(title = "Penumpang tersimpan", onBack = { nav.popBackStack() }, footer = {
        HolidayButton(if (editing.isEmpty()) "Tambah penumpang" else "Simpan perubahan", {
            val date = runCatching { LocalDate.parse(birth, birthFmt) }.getOrNull()
            errors = buildMap {
                if (name.trim().length < 2) put("name", "Tulis nama sesuai identitas.")
                if (date == null || date.year < 1 || date.isAfter(LocalDate.now())) put("birth", "Format tanggal DD/MM/YYYY, contoh 17/08/1995.")
                val digits = identity.filter(Char::isLetterOrDigit)
                if (idType == "KTP" && digits.length != 16) put("id", "Nomor KTP 16 digit.")
                if (idType == "Paspor" && digits.length !in 6..9) put("id", "Nomor paspor 6–9 karakter.")
            }
            if (errors.isNotEmpty()) return@HolidayButton
            vm.account.saveTraveler(SavedTraveler(editing, name.trim(), date.toString(), idType, identity.filter(Char::isLetterOrDigit)))
            notice(if (editing.isEmpty()) "Penumpang ditambahkan" else "Penumpang diperbarui")
            reset(); version++
        })
    }) {
        list.forEach { t ->
            HolidayCard {
                Text(t.name, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                val age = runCatching { java.time.Period.between(LocalDate.parse(t.birthDate), LocalDate.now()).years }.getOrDefault(18)
                Text("${if (age >= 12) "Dewasa" else if (age >= 2) "Anak" else "Bayi"} · ${t.idType} •••• ${t.identity.takeLast(4)}",
                    style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(Space.Lg)) {
                    TextLink("Ubah", {
                        editing = t.id; name = t.name; idType = t.idType; identity = t.identity
                        birth = runCatching { LocalDate.parse(t.birthDate).format(birthFmt) }.getOrDefault("")
                    }, style = MaterialTheme.typography.labelMedium)
                    TextLink("Hapus", { removing = t }, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        SectionTitle(if (editing.isEmpty()) "Penumpang baru" else "Ubah penumpang", style = MaterialTheme.typography.titleMedium)
        LabeledField("Nama sesuai identitas", name, { name = it }, placeholder = "Nama lengkap", error = errors["name"])
        LabeledField("Tanggal lahir", birth, { value ->
            birth = value.filter { it in '0'..'9' }.take(8)
            errors = errors - "birth"
        }, placeholder = "DD/MM/YYYY", keyboard = KeyboardType.Number, error = errors["birth"],
            visualTransformation = birthMask)
        PillTabs(listOf("KTP", "Paspor"), idType, { idType = it })
        LabeledField("Nomor identitas", identity, { identity = it }, placeholder = "Masukkan nomor",
            keyboard = if (idType == "KTP") KeyboardType.Number else KeyboardType.Text, error = errors["id"],
            helper = "Disimpan terenkripsi di HP ini.")
        if (editing.isNotEmpty()) TextLink("Batal ubah", ::reset)
    }
    removing?.let { t ->
        ConfirmDialog("Hapus ${t.name}?", "Data penumpang ini dihapus dari HP. Pesanan lama tidak berubah.", "Hapus", {
            vm.account.removeTraveler(t.id); removing = null; version++; notice("Penumpang dihapus")
        }) { removing = null }
    }
}

// ---------- HL-22 Pengaturan ----------

@Composable
internal fun SettingsScreen(vm: HolidayViewModel, nav: NavController) {
    val context = LocalContext.current
    val notice = rememberNotice()
    var dark by rememberSaveable { mutableStateOf(HolidayColors.dark) }
    var pay by rememberSaveable { mutableStateOf(vm.preference("pay")) }
    var trip by rememberSaveable { mutableStateOf(vm.preference("trip")) }
    var promo by rememberSaveable { mutableStateOf(vm.preference("promo")) }
    var motion by rememberSaveable { mutableStateOf(vm.preference("motion")) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) notice("Izin notifikasi ditolak. Kabar tetap muncul di halaman Notifikasi.")
    }
    fun needPermission(on: Boolean) {
        if (on && Build.VERSION.SDK_INT >= 33 && !Device.canNotify(context)) ask.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    Page(title = "Pengaturan", onBack = { nav.popBackStack() }, gap = Space.Sm, footer = {
        HolidayButton("Simpan pengaturan", {
            appTheme.save(context.getSharedPreferences("holiday_ui", android.content.Context.MODE_PRIVATE), dark)
            vm.setPreference("pay", pay); vm.setPreference("trip", trip); vm.setPreference("promo", promo); vm.setPreference("motion", motion)
            notice("Pengaturan tersimpan"); nav.popBackStack()
        })
    }) {
        SectionTitle("Tampilan", style = MaterialTheme.typography.titleLarge)
        Toggle("Mode gelap", "Gunakan warna gelap di perangkat ini", dark) { dark = it }
        SectionTitle("Notifikasi", style = MaterialTheme.typography.titleLarge)
        Toggle("Pembayaran dan tiket", "Kabar saat voucher atau e-tiket terbit", pay) { pay = it; needPermission(it) }
        Toggle("Pengingat perjalanan", "Satu pengingat saat check-in besok atau hari ini", trip) { trip = it; needPermission(it) }
        Toggle("Promo", "Tampilkan kode promo di halaman Notifikasi", promo) { promo = it }
        SectionTitle("Gerakan", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = Space.Md))
        Toggle("Kurangi animasi", "Matikan transisi antar layar dan efek memuat", motion) { motion = it }
    }
}

@Composable
private fun Toggle(title: String, hint: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(Radius.Xl)
        .background(if (on) HolidayColors.Mist.copy(alpha = .7f) else HolidayColors.Surface)
        .toggleable(value = on, role = Role.Switch, onValueChange = onChange).padding(horizontal = Space.Lg, vertical = Space.Md),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = if (on) HolidayColors.OnMist else HolidayColors.Ink)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        }
        Switch(on, null, colors = SwitchDefaults.colors(checkedTrackColor = HolidayColors.Brand))
    }
}

// ---------- HL-23 Keamanan dan perangkat ----------

@Composable
internal fun SecurityScreen(vm: HolidayViewModel, nav: NavController) {
    val scope = rememberCoroutineScope()
    var confirm by remember { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    Page(title = "Keamanan dan perangkat", onBack = { nav.popBackStack() }) {
        InfoCard("Perangkat ini", "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL} · Aktif sekarang")
        Text("Versi ini menyimpan sesi hanya di HP ini, jadi tidak ada perangkat lain yang terdaftar.",
            style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        HolidayButton("Keluar dari semua perangkat", { confirm = "logout" }, kind = ButtonKind.DangerOutline)
        HolidayButton("Hapus akun", { error = null; confirm = "delete" }, kind = ButtonKind.DangerOutline, busy = deleting)
        error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = HolidayColors.Error) }
    }
    when (confirm) {
        "logout" -> ConfirmDialog("Keluar dari semua perangkat?", "Sesi di HP ini diakhiri. Masuk lagi dengan kode email.", "Keluar",
            { confirm = null; vm.logout(allDevices = true); nav.resetToLogin() }) { confirm = null }
        "delete" -> ConfirmDialog("Hapus akun?", "Akun login, profil, penumpang tersimpan, dan ulasan dihapus permanen. Pesanan yang menunggu bayar " +
            "dibatalkan. Riwayat transaksi disimpan tanpa nama. Tindakan ini tidak bisa dibatalkan.", "Hapus akun",
            {
                confirm = null
                if (!deleting) {
                    deleting = true
                    scope.launch {
                        vm.deleteAccount { nav.resetToLogin() }
                            .onFailure { error = "Akun belum terhapus. Periksa koneksi internet lalu coba lagi." }
                        deleting = false
                    }
                }
            }) { confirm = null }
    }
}

// ---------- HL-24 Pusat bantuan ----------

private val faq = listOf(
    "Bagaimana membuka voucher?" to "Buka Pesanan, pilih pesanan, lalu ketuk Buka voucher. Voucher tersimpan di HP dan bisa dibuka tanpa internet.",
    "Kapan batal gratis berlaku?" to "Sampai sehari sebelum check-in untuk kamar bertanda Batal gratis. Setelah itu biaya 25% dari total.",
    "Kenapa pesanan saya kedaluwarsa?" to "Pembayaran harus selesai dalam 15 menit. Setelah itu stok dilepas dan kamu perlu memesan ulang.",
    "Bagaimana bayar tunai di hotel?" to "Pilih Tunai di halaman pembayaran. Bayar di resepsionis saat check-in dengan kartu identitas sesuai nama pemesan.",
    "Apakah kode promo bisa digabung?" to "Tidak. Satu pesanan memakai satu kode promo.",
)

@Composable
internal fun HelpScreen(vm: HolidayViewModel, nav: NavController, orderId: String) {
    val notice = rememberNotice()
    var query by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var linked by rememberSaveable { mutableStateOf(orderId) }
    var error by remember { mutableStateOf<String?>(null) }
    var picking by remember { mutableStateOf(false) }
    var version by remember { mutableIntStateOf(0) }
    val orders = vm.ordersCache
    val requests by produceState(initialValue = emptyList<com.holiday.travel.HelpRequest>(), version) {
        value = withContext(Dispatchers.IO) { vm.account.requests() }
    }
    val shown = faq.filter { (q, a) -> query.isBlank() || q.contains(query, true) || a.contains(query, true) }
    Page(title = "Pusat bantuan", onBack = { nav.popBackStack() }, footer = {
        HolidayButton("Kirim tiket bantuan", {
            if (!vm.signedIn) { nav.needLogin(vm, Route.help(linked)); return@HolidayButton }
            if (message.trim().length < 6) { error = "Tuliskan kendala minimal 6 karakter."; return@HolidayButton }
            vm.account.help(linked.ifEmpty { null }, message.trim())
            message = ""; version++; notice("Tiket bantuan tersimpan")
        })
    }) {
        LabeledField("Cari FAQ", query, { query = it }, placeholder = "Contoh: voucher hotel")
        if (shown.isEmpty()) Text("Tidak ada FAQ yang cocok. Kirim tiket bantuan di bawah.", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        shown.forEach { (q, a) -> InfoCard(q, a) }
        SectionTitle("Tiket bantuan", style = MaterialTheme.typography.titleMedium)
        if (vm.signedIn) SelectField("Pesanan terkait", orders.firstOrNull { it.id == linked }?.let { "${it.code} · ${it.title}" } ?: "Tanpa pesanan",
            { picking = !picking })
        if (picking) Column(verticalArrangement = Arrangement.spacedBy(Space.Xs)) {
            InfoCard("Tanpa pesanan", "Pertanyaan umum", onClick = { linked = ""; picking = false })
            orders.forEach { o -> InfoCard(o.code, o.title, onClick = { linked = o.id; picking = false }) }
        }
        LabeledField("Pesan", message, { message = it; error = null }, placeholder = "Jelaskan kendala Anda", singleLine = false,
            minLines = 3, error = error)
        requests.take(3).forEach { r ->
            InfoCard("Tiket ${clock(r.createdAt)}", r.message + (orders.firstOrNull { it.id == r.orderId }?.let { " · ${it.code}" } ?: ""))
        }
    }
}

// ---------- HL-25 Konfirmasi keluar ----------

@Composable
internal fun LogoutScreen(vm: HolidayViewModel, nav: NavController) {
    val soon = remember(vm.ordersCache) {
        vm.ordersCache.firstOrNull { it.status == "CONFIRMED" && it.start <= LocalDate.now().plusDays(1) }
    }
    Page(title = "Keluar dari akun?", onBack = { nav.popBackStack() }, footer = {
        HolidayButton("Ya, keluar", { vm.logout(); nav.resetToLogin() }, kind = ButtonKind.Danger)
    }) {
        if (soon != null) InfoCard("Perjalanan dalam 24 jam", "${soon.title}. Simpan voucher sebagai PDF sebelum keluar.",
            onClick = { nav.navigate(Route.voucher(soon.id)) })
        Text("Voucher dan pesanan tetap tersimpan di HP ini dan muncul lagi setelah kamu masuk dengan email yang sama.",
            style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        HolidayButton("Batal", { nav.popBackStack() }, kind = ButtonKind.Secondary)
    }
}
