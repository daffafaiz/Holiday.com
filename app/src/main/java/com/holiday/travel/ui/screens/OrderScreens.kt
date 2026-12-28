package com.holiday.travel.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.holiday.travel.ui.components.rememberRemaining
import com.holiday.travel.ui.components.mmss
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.holiday.travel.HolidayViewModel
import com.holiday.travel.Load
import com.holiday.travel.LocalOrder
import com.holiday.travel.R
import com.holiday.travel.dateRange
import com.holiday.travel.indo
import com.holiday.travel.money
import com.holiday.travel.shortDate
import com.holiday.travel.statusLabel
import com.holiday.travel.ui.components.ButtonKind
import com.holiday.travel.ui.components.Callout
import com.holiday.travel.ui.components.EmptyState
import com.holiday.travel.ui.components.ErrorState
import com.holiday.travel.ui.components.HolidayButton
import com.holiday.travel.ui.components.HolidayCard
import com.holiday.travel.ui.components.InfoCard
import com.holiday.travel.ui.components.LabeledField
import com.holiday.travel.ui.components.LazyPage
import com.holiday.travel.ui.components.Page
import com.holiday.travel.ui.components.Photo
import com.holiday.travel.ui.components.PillTabs
import com.holiday.travel.ui.components.SectionTitle
import com.holiday.travel.ui.components.SkeletonList
import com.holiday.travel.ui.components.Tab
import com.holiday.travel.ui.components.Tag
import com.holiday.travel.ui.components.Tone
import com.holiday.travel.ui.components.rememberNotice
import com.holiday.travel.ui.theme.HolidayColors
import com.holiday.travel.ui.theme.Radius
import com.holiday.travel.ui.theme.Space
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

internal fun tone(status: String) = when (status) {
    "HELD" -> Tone.Warm; "CONFIRMED" -> Tone.Success; "COMPLETED" -> Tone.Neutral; else -> Tone.Error
}

private val timeFmt = DateTimeFormatter.ofPattern("d MMM, HH.mm", indo)
internal fun clock(ms: Long, zone: String = ZoneId.systemDefault().id): String = Instant.ofEpochMilli(ms).atZone(ZoneId.of(zone)).format(timeFmt)

/** Layar tab yang butuh akun: ajakan masuk, bukan layar kosong. */
@Composable
internal fun SignInPrompt(title: String, body: String, vm: HolidayViewModel, nav: NavController, returnTo: String) {
    Page(title = title) {
        EmptyState("Masuk dulu", body, "Masuk atau daftar", { nav.needLogin(vm, returnTo) }, R.drawable.trip_documents)
    }
}

// ---------- HL-14 Pesanan + Variasi 7 Kosong ----------

@Composable
internal fun OrdersScreen(vm: HolidayViewModel, nav: NavController) {
    if (!vm.signedIn) return SignInPrompt("Pesanan", "Masuk untuk melihat pesanan, voucher, dan status refund.", vm, nav, "pesanan")
    var tab by rememberSaveable { mutableStateOf("Aktif") }
    var attempt by remember { mutableIntStateOf(0) }
    var state by remember {
        mutableStateOf<Load<List<LocalOrder>>>(if (vm.ordersWarm) Load.Ready(vm.ordersCache) else Load.Loading)
    }
    LaunchedEffect(vm.revision, attempt) {
        state = try { Load.Ready(vm.loadOrders()) } catch (e: CancellationException) { throw e }
        catch (e: Exception) { Load.Failed(e.message ?: "Pesanan tidak terbaca.") }
    }
    val monthFmt = remember { DateTimeFormatter.ofPattern("MMMM yyyy", indo) }
    LazyPage(title = "Pesanan") {
        item(key = "tabs") {
            PillTabs(listOf("Aktif", "Selesai", "Dibatalkan"), tab, { tab = it })
        }
        when (val s = state) {
            Load.Loading -> item(key = "loading") { SkeletonList(animate = !vm.motionReduced) }
            is Load.Failed -> item(key = "failed") { ErrorState("Pesanan belum bisa dimuat", s.message, { attempt++ }) }
            is Load.Ready -> {
                val shown = s.data.filter {
                    when (tab) {
                        "Aktif" -> it.status in setOf("HELD", "CONFIRMED")
                        "Selesai" -> it.status == "COMPLETED"
                        else -> it.status in setOf("CANCELLED", "EXPIRED")
                    }
                }
                if (shown.isEmpty()) {
                    item(key = "empty-$tab") {
                        if (tab == "Aktif") EmptyState("Belum ada pesanan", "Pesanan berikutnya akan muncul di sini, lengkap dengan voucher yang bisa dibuka tanpa internet.",
                            "Jelajahi hotel", { nav.openTab(vm, Tab.Explore) }, R.drawable.trip_departure)
                        else Text(if (tab == "Selesai") "Belum ada perjalanan yang selesai." else "Tidak ada pesanan yang dibatalkan.",
                            style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
                    }
                } else {
                    shown.groupBy { it.start.format(monthFmt) }.forEach { (month, list) ->
                        item(key = "month-$month") { SectionTitle(month.replaceFirstChar { it.uppercase() }) }
                        items(list, key = { it.id }) { o ->
                            OrderCard(
                                o = o,
                                onClick = { nav.navigate(Route.order(o.id)) },
                                onOpenTicket = if (o.status in setOf("CONFIRMED", "COMPLETED")) {
                                    { nav.navigate(Route.voucher(o.id)) }
                                } else null
                            )
                        }
                    }
                    item(key = "callout") {
                        Callout("Rencanakan perjalanan berikutnya", "Cari hotel") { nav.openTab(vm, Tab.Explore) }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(o: LocalOrder, onClick: () -> Unit, onOpenTicket: (() -> Unit)? = null) {
    val hotel = o.kind.equals("hotel", true)
    HolidayCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.Top) {
            Text("${shortDate(o.start)} · ${o.title}", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink, modifier = Modifier.weight(1f))
            Tag(statusLabel(o.status), tone(o.status))
        }
        Text(o.code + " · " + money(o.total), style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        when (o.status) {
            "HELD" -> Text("Bayar sebelum ${clock(o.deadline)}", style = MaterialTheme.typography.bodySmall, color = HolidayColors.Warning)
            "CONFIRMED" -> Row(
                Modifier.fillMaxWidth().padding(top = Space.Xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (o.method == "Tunai") "Bayar tunai saat check-in." else if (hotel) "Voucher siap digunakan." else "E-tiket siap digunakan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HolidayColors.Success
                )
                if (onOpenTicket != null) {
                    Text(
                        if (hotel) "Buka voucher" else "Buka e-tiket",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier
                            .clip(Radius.Pill)
                            .background(HolidayColors.Brand)
                            .clickable(role = Role.Button, onClick = onOpenTicket)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

// ---------- HL-15 Detail pesanan ----------

@Composable
internal fun OrderDetailScreen(vm: HolidayViewModel, nav: NavController, id: String) {
    @Suppress("UNUSED_VARIABLE") val rev = vm.revision
    val o = vm.order(id)
    if (o == null) {
        Page(title = "Detail pesanan", onBack = { nav.popBackStack() }) {
            EmptyState("Pesanan tidak ditemukan", "Pesanan ini milik akun lain atau sudah dihapus.", "Ke Pesanan", { nav.openTab(vm, Tab.Orders) })
        }
        return
    }
    val events by produceState(initialValue = emptyList<com.holiday.travel.LocalEvent>(), id, vm.revision) {
        value = withContext(Dispatchers.IO) { vm.events(id) }
    }
    val refund by produceState<Pair<Long, Long>?>(initialValue = null, id, vm.revision) {
        value = withContext(Dispatchers.IO) { vm.refund(id) }
    }
    val hotel = o.kind.equals("hotel", true)
    val canCancel = o.status in setOf("HELD", "CONFIRMED")
    val canReview = hotel && o.status == "COMPLETED" && !vm.reviewed(id)
    Page(title = "Detail pesanan", onBack = { nav.popBackStack() }, footer = {
        when {
            o.status == "HELD" -> HolidayButton("Lanjutkan pembayaran", {
                nav.navigate(if (o.method.isBlank()) Route.payment(id) else Route.instruction(id))
            })
            o.status in setOf("CONFIRMED", "COMPLETED") -> HolidayButton(if (hotel) "Buka voucher" else "Buka e-tiket", { nav.navigate(Route.voucher(id)) })
        }
    }) {
        HolidayCard {
            Row(verticalAlignment = Alignment.Top) {
                Text(o.title, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink, modifier = Modifier.weight(1f))
                Tag(statusLabel(o.status), tone(o.status))
            }
            Text("${o.code} · ${dateRange(o.start, o.end)}", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
            Text(o.detail, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        }
        if (o.status == "HELD") {
            val left = rememberRemaining(o.deadline)
            LaunchedEffect(left == 0L) { if (left == 0L) vm.touch() }
            if (left > 0L) {
                InfoCard("Total pembayaran · ${money(o.total)}",
                    o.method.ifBlank { "Belum pilih metode" } + " · Sisa waktu ${mmss(left)}" +
                        if (o.discount > 0) " · Potongan ${o.promo} ${money(o.discount)}" else "")
                PaymentCode(o)
                if (o.method.isNotBlank()) {
                    HolidayButton("Ubah metode pembayaran", { nav.navigate(Route.payment(id)) }, kind = ButtonKind.Secondary)
                }
            }
        }
        HolidayCard {
            Text("Status pesanan", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
            events.reversed().forEach { e ->
                Row(Modifier.padding(top = Space.Sm), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                    Icon(Icons.Outlined.CheckCircle, null, tint = HolidayColors.BrandText, modifier = Modifier.size(18.dp))
                    Column {
                        Text(e.message, style = MaterialTheme.typography.bodySmall, color = HolidayColors.Ink)
                        Text(clock(e.time, e.zone), style = MaterialTheme.typography.labelSmall, color = HolidayColors.InkMuted)
                    }
                }
            }
        }
        if (o.status != "HELD") InfoCard("Total pembayaran", money(o.total) + " · " + o.method.ifBlank { "Belum pilih metode" } + if (o.discount > 0) " · Potongan ${o.promo} ${money(o.discount)}" else "")
        refund?.let { (amount, fee) -> InfoCard("Refund", "${money(amount)} dikembalikan · biaya ${money(fee)}") }
        if (canReview) HolidayButton("Beri ulasan", { nav.navigate(Route.review(id)) }, kind = ButtonKind.Primary)
        HolidayButton("Pusat bantuan", { nav.navigate(Route.help(id)) }, kind = ButtonKind.Secondary)
        if (canCancel) HolidayButton(if (o.status == "HELD") "Batalkan tagihan" else "Batalkan pesanan", { nav.navigate(Route.cancel(id)) },
            kind = ButtonKind.DangerOutline)
    }
}

// ---------- HL-16 Batal dan refund ----------

@Composable
internal fun CancelScreen(vm: HolidayViewModel, nav: NavController, id: String) {
    val notice = rememberNotice()
    val o = vm.order(id) ?: run { Page(title = "Batalkan pesanan", onBack = { nav.popBackStack() }) {}; return }
    val now = remember { System.currentTimeMillis() }
    val fee = o.fee(now)
    val paid = o.status == "CONFIRMED" && o.method != "Tunai"
    Page(title = "Batalkan pesanan", onBack = { nav.popBackStack() }, footer = {
        HolidayButton("Ajukan pembatalan", {
            if (vm.cancel(id)) { notice("Pesanan dibatalkan"); nav.popBackStack() }
            else notice("Biaya pembatalan berubah. Buka ulang halaman ini lalu coba lagi.")
        }, kind = ButtonKind.Danger)
    }) {
        InfoCard(o.code, o.title)
        InfoCard("Pembayaran awal", if (paid) money(o.total) else "Belum ada pembayaran")
        InfoCard("Biaya pembatalan", money(fee) + if (fee == 0L && o.freeUntil > now) " · batal gratis sampai ${clock(o.freeUntil, o.zone)}" else "")
        InfoCard("Perkiraan pengembalian", if (paid) money(o.total - fee) else "Rp0")
        Text("Status refund dapat dilihat di detail pesanan setelah pengajuan. Refund di versi ini hanya simulasi.",
            style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        HolidayButton("Pertahankan pesanan", { nav.popBackStack() }, kind = ButtonKind.Secondary)
    }
}

// ---------- Beri ulasan (kamera P12) ----------

private fun saveBitmap(context: Context, bitmap: Bitmap): String {
    val file = File(context.filesDir, "ulasan-${UUID.randomUUID()}.jpg")
    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
    return file.absolutePath
}

private fun copyImage(context: Context, uri: Uri): String {
    val file = File(context.filesDir, "ulasan-${UUID.randomUUID()}.jpg")
    context.contentResolver.openInputStream(uri)!!.use { input -> file.outputStream().use { input.copyTo(it) } }
    return file.absolutePath
}

@Composable
internal fun ReviewScreen(vm: HolidayViewModel, nav: NavController, id: String) {
    val context = LocalContext.current
    val notice = rememberNotice()
    val o = vm.order(id)
    if (o == null || o.status != "COMPLETED" || vm.reviewed(id)) {
        Page(title = "Beri ulasan", onBack = { nav.popBackStack() }) {
            Text("Ulasan bisa ditulis sekali setelah menginap selesai.", style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        }
        return
    }
    var scoreValue by rememberSaveable { mutableIntStateOf(0) }
    var body by rememberSaveable { mutableStateOf("") }
    var photo by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) photo = saveBitmap(context, bmp)
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) runCatching { copyImage(context, uri) }.onSuccess { photo = it }.onFailure { notice("Foto gagal dibaca. Pilih gambar lain.") }
    }
    val word = when { scoreValue >= 9 -> "Sangat baik"; scoreValue >= 7 -> "Baik"; scoreValue >= 5 -> "Cukup"; scoreValue > 0 -> "Perlu perbaikan"; else -> "Belum dipilih" }
    Page(title = "Beri ulasan", onBack = { nav.popBackStack() }, footer = {
        HolidayButton("Kirim ulasan", {
            error = when { scoreValue == 0 -> "Pilih skor 1 sampai 10."; body.trim().length < 10 -> "Ceritakan minimal 10 karakter."; else -> null }
            if (error == null) {
                if (vm.review(id, scoreValue, body, photo)) { notice("Terima kasih, ulasan tersimpan"); nav.popBackStack() }
                else notice("Ulasan gagal disimpan. Coba lagi.")
            }
        })
    }) {
        HolidayCard(padding = Space.Md) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Md), verticalAlignment = Alignment.CenterVertically) {
                vm.hotelFor(o)?.let { Photo(vm.catalog.cover(it), null, Modifier.size(64.dp).clip(Radius.Lg)) }
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(o.title, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink, modifier = Modifier.weight(1f))
                        Tag("Selesai", Tone.Success)
                    }
                    Text("${o.detail.substringBefore(" · ")} · ${dateRange(o.start, o.end)}", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                }
            }
        }
        HolidayCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Penilaian menginap", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink, modifier = Modifier.weight(1f))
                Tag(if (scoreValue > 0) "$scoreValue / 10 · $word" else word, Tone.Brand)
            }
            (1..10).chunked(5).forEach { row ->
                Row(Modifier.padding(top = Space.Sm), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                    row.forEach { n ->
                        val on = n == scoreValue
                        Box(Modifier.weight(1f).height(48.dp).clip(Radius.Md).background(if (on) HolidayColors.Brand else HolidayColors.SurfaceLow)
                            .border(1.dp, if (on) HolidayColors.Brand else HolidayColors.OutlineSoft, Radius.Md)
                            .clickable(role = Role.RadioButton, onClickLabel = "Skor $n") { scoreValue = n; error = null },
                            contentAlignment = Alignment.Center) {
                            Text(n.toString(), style = MaterialTheme.typography.labelMedium, color = if (on) Color.White else HolidayColors.Ink)
                        }
                    }
                }
            }
        }
        LabeledField("Ceritakan pengalaman Anda", body, { body = it; error = null }, singleLine = false, minLines = 4,
            placeholder = "Bagaimana kebersihan kamar, pelayanan, dan lokasinya?", error = error)
        HolidayCard {
            Text("Tambahkan foto (opsional)", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
            Text("Satu foto dari kamera atau galeri.", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
            Row(Modifier.padding(top = Space.Sm), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                if (photo.isNotEmpty()) {
                    val bmp = remember(photo) { BitmapFactory.decodeFile(photo)?.asImageBitmap() }
                    Box(Modifier.weight(1f).height(96.dp).clip(Radius.Lg)) {
                        if (bmp != null) Image(bmp, "Foto ulasan", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        Box(Modifier.align(Alignment.TopEnd).padding(Space.Xs).size(32.dp).clip(CircleShape).background(HolidayColors.DeepFill)
                            .clickable(role = Role.Button) { File(photo).delete(); photo = "" }.semantics { contentDescription = "Hapus foto" },
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Close, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                PhotoSource(Icons.Outlined.PhotoCamera, "Kamera", Modifier.weight(1f)) {
                    try { camera.launch(null) } catch (_: ActivityNotFoundException) { notice("Aplikasi kamera tidak ditemukan. Pilih dari galeri.") }
                }
                PhotoSource(Icons.Outlined.PhotoLibrary, "Galeri", Modifier.weight(1f)) {
                    gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            }
        }
    }
}

@Composable
private fun PhotoSource(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.height(96.dp).clip(Radius.Lg).background(HolidayColors.SurfaceLow)
        .border(1.dp, HolidayColors.Outline, Radius.Lg).clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, null, tint = HolidayColors.Deep, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = HolidayColors.Deep, textAlign = TextAlign.Center)
    }
}

// ---------- Log pemesanan ----------

@Composable
internal fun BookingLogScreen(vm: HolidayViewModel, nav: NavController) {
    val log by produceState<Pair<List<com.holiday.travel.LocalEvent>, Boolean>?>(null, vm.owner, vm.revision) { value = vm.bookingLog() }
    LazyPage(title = "Log pemesanan", onBack = { nav.popBackStack() }) {
        val (events, online) = log ?: run {
            item(key = "loading") { SkeletonList(animate = !vm.motionReduced) }
            return@LazyPage
        }
        item(key = "source") {
            Text(if (online) "Tersimpan di akunmu, tetap ada saat ganti HP." else "Belum tersambung ke server. Menampilkan log di HP ini.",
                style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        }
        if (events.isEmpty()) item(key = "empty") {
            Text("Belum ada log. Setiap pesan, bayar, dan batal akan tercatat di sini.",
                style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        }
        items(events, key = { "${it.orderId}-${it.seq}" }) { e ->
            InfoCard(e.message, "${clock(e.time, e.zone)} · ${e.code} · ${money(e.total)}\n${e.title}")
        }
    }
}

// ---------- HL-18 Notifikasi ----------

@Composable
internal fun NotificationsScreen(vm: HolidayViewModel, nav: NavController) {
    val events by produceState(initialValue = emptyList<com.holiday.travel.LocalEvent>(), vm.revision) {
        value = withContext(Dispatchers.IO) { vm.events().take(30) }
    }
    LazyPage(title = "Notifikasi", onBack = { nav.popBackStack() }, footer = {
        Callout("Lihat pembaruan perjalanan Anda", "Buka Pesanan") { nav.openTab(vm, Tab.Orders) }
    }) {
        if (vm.preference("promo")) {
            item(key = "promo") {
                HolidayCard(color = HolidayColors.PromoSoft) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                        Tag("PROMO", Tone.PromoSolid)
                        Text("Kode LIBURAN10 & TERBANG15", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                    }
                    Text("Potongan hingga 15% (maks. Rp200.000). Masukkan kode saat pembayaran.", style = MaterialTheme.typography.bodySmall, color = HolidayColors.OnPromoSoft)
                }
            }
        }
        if (events.isEmpty()) {
            item(key = "empty") {
                Text("Belum ada notifikasi. Kabar pembayaran, voucher, dan refund akan muncul di sini.",
                    style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
            }
        }
        items(events, key = { "${it.orderId}-${it.time}-${it.message}" }) { e ->
            InfoCard(e.message, "${e.title} · ${clock(e.time, e.zone)}", onClick = { nav.navigate(Route.order(e.orderId)) })
        }
    }
}
