package com.holiday.travel.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import android.widget.Toast
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Pool
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.holiday.travel.BookingTicket
import com.holiday.travel.Device
import com.holiday.travel.HolidayViewModel
import com.holiday.travel.Load
import com.holiday.travel.LocalOrder
import com.holiday.travel.R
import com.holiday.travel.Rate
import com.holiday.travel.amenities
import com.holiday.travel.code
import com.holiday.travel.dateRange
import com.holiday.travel.displayName
import com.holiday.travel.facilities
import com.holiday.travel.money
import com.holiday.travel.roomNightPrice
import androidx.compose.material3.HorizontalDivider
import java.time.temporal.ChronoUnit
import com.holiday.travel.score
import com.holiday.travel.shortDate
import com.holiday.travel.ui.components.ButtonKind
import com.holiday.travel.ui.components.Callout
import com.holiday.travel.ui.components.EmptyState
import com.holiday.travel.ui.components.ErrorState
import com.holiday.travel.ui.components.HolidayButton
import com.holiday.travel.ui.components.HolidayCard
import com.holiday.travel.ui.components.InfoCard
import com.holiday.travel.ui.components.LabeledField
import com.holiday.travel.ui.components.Page
import com.holiday.travel.ui.components.Photo
import com.holiday.travel.ui.components.ScoreBadge
import com.holiday.travel.ui.components.SectionTitle
import com.holiday.travel.ui.components.SkeletonList
import com.holiday.travel.ui.components.StepPills
import com.holiday.travel.ui.components.StickyTotalBar
import com.holiday.travel.ui.components.Tab
import com.holiday.travel.ui.components.Tag
import com.holiday.travel.ui.components.TextLink
import com.holiday.travel.ui.components.Tone
import com.holiday.travel.ui.components.mmss
import com.holiday.travel.ui.components.rememberNotice
import com.holiday.travel.ui.components.rememberRemaining
import com.holiday.travel.ui.theme.HolidayColors
import com.holiday.travel.ui.theme.MonoLarge
import com.holiday.travel.ui.theme.MonoSmall
import com.holiday.travel.ui.theme.Radius
import com.holiday.travel.ui.theme.Space
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.ZoneId
import kotlin.coroutines.cancellation.CancellationException

private val amenityIcons: Map<String, ImageVector> = mapOf(
    "wifi" to Icons.Outlined.Wifi, "kolam" to Icons.Outlined.Pool, "sarapan" to Icons.Outlined.Restaurant,
    "parkir" to Icons.Outlined.LocalParking, "gym" to Icons.Outlined.FitnessCenter, "ac" to Icons.Outlined.AcUnit,
    "kulkas" to Icons.Outlined.Kitchen
)

internal fun scoreWord(s: Double) = when { s >= 9 -> "Luar biasa"; s >= 8.5 -> "Sangat baik"; s >= 8 -> "Baik"; else -> "Cukup" }

internal fun share(context: Context, text: String) {
    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Bagikan"))
}

// ---------- HL-09 Detail hotel ----------

@Composable
internal fun DetailScreen(vm: HolidayViewModel, nav: NavController, id: String) {
    val context = LocalContext.current
    val notice = rememberNotice()
    val h = vm.hotel(id)
    if (h == null) {
        Page(title = "Hotel tidak ditemukan", onBack = { nav.popBackStack() }) {
            EmptyState("Tautan tidak dikenali", "Hotel ini tidak ada di katalog. Cari hotel lain dari Beranda.", "Ke Beranda", { nav.goHome(vm) })
        }
        return
    }
    val q = vm.search.let { if (it.hotel && it.city == h.getString("k")) it.copy(hotelId = "") else it.copy(kind = "Hotel", city = h.getString("k"), hotelId = "") }
    var state by remember { mutableStateOf<Load<List<Rate>>>(Load.Loading) }
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(q, attempt, vm.revision) {
        state = Load.Loading
        state = try { Load.Ready(withContext(Dispatchers.IO) { vm.rates(q, h) }) }
        catch (e: CancellationException) { throw e } catch (e: Exception) { Load.Failed(e.message ?: "Kamar tidak terbaca.") }
    }
    var chosen by rememberSaveable { mutableStateOf<String?>(null) }
    val photos = remember(id) { vm.catalog.gallery(h) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { photos.size })
    val scope = rememberCoroutineScope()
    @Suppress("UNUSED_VARIABLE") val rev = vm.revision
    val saved = vm.isSaved(id)
    val rates = (state as? Load.Ready)?.data.orEmpty()
    val selected = rates.firstOrNull { it.room?.code == chosen && it.available } ?: rates.filter { it.available }.minByOrNull { it.offer.subtotal }
    Page(title = "Detail hotel", onBack = { nav.popBackStack() },
        trailing = { SmallPill("Bagikan") { share(context, "${h.displayName} di Holiday.com: holiday://hotel/$id") } },
        sticky = {
            StickyTotalBar("Total ${q.nights} malam", selected?.let { money(it.offer.subtotal) } ?: "–", "Pesan", {
                val rate = selected ?: return@StickyTotalBar
                vm.startBooking(q, h, rate)
                if (vm.signedIn) nav.navigate(Route.Booker) else nav.needLogin(vm, Route.Booker)
            }, enabled = selected != null)
        }) {
        Box(Modifier.fillMaxWidth().height(206.dp).clip(Radius.Xl)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { idx ->
                val photo = photos[idx]
                Photo(photo.image, "${photo.title} · ${h.displayName}", Modifier.fillMaxSize())
            }
            Box(Modifier.align(Alignment.TopEnd).padding(Space.Md).size(48.dp).clip(CircleShape).background(HolidayColors.Surface.copy(alpha = .95f))
                .clickable(role = Role.Button, onClickLabel = if (saved) "Hapus dari tersimpan" else "Simpan hotel") {
                    notice(if (vm.toggleSaved(id)) "Disimpan ke Tersimpan" else "Dihapus dari Tersimpan")
                }.semantics { contentDescription = if (saved) "Tersimpan" else "Simpan" }, contentAlignment = Alignment.Center) {
                Icon(if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, null,
                    tint = if (saved) HolidayColors.Error else HolidayColors.Ink)
            }
            Text("${photos[pagerState.currentPage].title}  ·  ${pagerState.currentPage + 1}/${photos.size}", style = MaterialTheme.typography.labelSmall, color = Color.White,
                modifier = Modifier.align(Alignment.BottomEnd).padding(Space.Md).clip(Radius.Pill)
                    .background(HolidayColors.DeepFill.copy(alpha = .85f)).padding(horizontal = Space.Md, vertical = Space.Xs))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
            photos.forEachIndexed { i, res ->
                val activeThumb = i == pagerState.currentPage
                Photo(res.image, res.title, Modifier.weight(1f).height(64.dp).clip(Radius.Lg)
                    .border(if (activeThumb) 2.5.dp else 1.dp, if (activeThumb) HolidayColors.Brand else HolidayColors.OutlineSoft, Radius.Lg)
                    .clickable(role = Role.Button, onClickLabel = "Lihat ${res.title.lowercase()}") {
                        scope.launch { pagerState.animateScrollToPage(i) }
                    }, thumbnail = true)
            }
        }
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(h.displayName, style = MaterialTheme.typography.headlineMedium, color = HolidayColors.Ink)
                Text("${h.getString("area")}, ${vm.catalog.city(h.getString("k")).displayName} · ${h.getString("tipe")} ${h.getInt("bt")} bintang",
                    style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
            }
            ScoreBadge(score(h.getDouble("sk")), large = true)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
            Tag("${scoreWord(h.getDouble("sk"))} · ${h.getInt("ul")} ulasan", Tone.Brand)
            Tag("Harga termasuk pajak", Tone.Success)
        }
        HolidayCard {
            SectionTitle("Fasilitas & lokasi", style = MaterialTheme.typography.titleMedium, action = "Lihat peta",
                onAction = { vm.commitSearch(q); nav.navigate(Route.Map) })
            h.amenities.chunked(4).forEach { row ->
                Row(Modifier.padding(top = Space.Sm), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                    row.forEach { a ->
                        val action = if (a == "kulkas") {
                            Modifier.clickable(role = androidx.compose.ui.semantics.Role.Button) {
                                Toast.makeText(context, "Kulkas tersedia di kamar.", Toast.LENGTH_SHORT).show()
                            }
                        } else Modifier
                        Column(Modifier.weight(1f).clip(Radius.Lg).background(HolidayColors.SurfaceLow)
                            .then(action).padding(Space.Sm),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Xs)) {
                            Icon(amenityIcons[a] ?: Icons.Outlined.Check, null, tint = HolidayColors.BrandText, modifier = Modifier.size(20.dp))
                            val shortFacility = when (a) {
                                "kolam" -> "Kolam"
                                "gym" -> "Gym"
                                else -> facilities[a] ?: a
                            }
                            Text(shortFacility, style = MaterialTheme.typography.labelSmall, color = HolidayColors.Ink,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                    repeat(4 - row.size) { Box(Modifier.weight(1f)) }
                }
            }
            Row(Modifier.padding(top = Space.Sm).fillMaxWidth().clip(Radius.Lg).background(HolidayColors.Mist.copy(alpha = .5f))
                .padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                Icon(Icons.Outlined.LocationOn, null, tint = HolidayColors.BrandText, modifier = Modifier.size(18.dp))
                Text("${h.getString("area")}, ${vm.catalog.city(h.getString("k")).displayName}", style = MaterialTheme.typography.bodySmall, color = HolidayColors.Ink)
            }
            Text("Check-in mulai 14.00 · Check-out sebelum 12.00", style = MaterialTheme.typography.bodySmall,
                color = HolidayColors.InkMuted, modifier = Modifier.padding(top = Space.Xs))
        }
        SectionTitle("Pilihan kamar", style = MaterialTheme.typography.titleLarge)
        Text("${dateRange(q.start, q.end)} · ${q.nights} malam · ${q.adults + q.children} tamu · ${q.rooms} kamar",
            style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        when (val s = state) {
            Load.Loading -> SkeletonList(2, !vm.motionReduced)
            is Load.Failed -> ErrorState("Kamar belum bisa dimuat", s.message, { attempt++ })
            is Load.Ready -> if (s.data.isEmpty()) Text("Tidak ada kamar yang muat untuk ${q.adults + q.children} tamu dalam ${q.rooms} kamar. Tambah jumlah kamar di pencarian.",
                style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
            else s.data.forEach { rate -> RoomCard(rate, rate == selected) { chosen = rate.room?.code } }
        }
        SectionTitle("Ulasan tamu", style = MaterialTheme.typography.titleMedium)
        val real by produceState(initialValue = emptyList<Pair<Int, String>>(), id, vm.revision) {
            value = withContext(Dispatchers.IO) { vm.reviewsFor(id) }
        }
        if (real.isNotEmpty()) real.take(3).forEach { (s, body) ->
            InfoCard("Skor $s/10 · Tamu Holiday.com", "“$body”", bodyStyle = MaterialTheme.typography.bodyMedium)
        } else {
            val sample = vm.catalog.reviews.first()
            HolidayCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(sample.getString("n"), style = MaterialTheme.typography.labelMedium, color = HolidayColors.Ink, modifier = Modifier.weight(1f))
                    ScoreBadge(score(sample.getDouble("sk")))
                }
                Text("“${sample.getString("x")}”", style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
                Text("Contoh ulasan dari katalog demo. Ulasan asli muncul setelah tamu menginap.",
                    style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
            }
        }
    }
}

@Composable
private fun RoomCard(rate: Rate, selected: Boolean, onSelect: () -> Unit) {
    val room = rate.room ?: return
    val o = rate.offer
    HolidayCard(onClick = if (rate.available) onSelect else null, selected = selected) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(room.displayName, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                Text("Maks ${room.getInt("max")} tamu · ${room.getString("kasur")}" + if (room.getBoolean("sarapan")) " · Termasuk sarapan" else "",
                    style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
            }
            when {
                !rate.available -> Tag("Penuh", Tone.Neutral)
                selected -> Tag("Dipilih", Tone.Brand)
                else -> Tag("Pilih", Tone.Neutral)
            }
        }
        Row(Modifier.padding(top = Space.Xs), verticalAlignment = Alignment.CenterVertically) {
            val cancel = if (o.freeCancellation) "Batal gratis hingga ${shortDate(o.start.minusDays(1))}" else "Tidak bisa refund"
            Text("$cancel · Tersisa ${rate.left} kamar", style = MaterialTheme.typography.bodySmall,
                color = if (o.freeCancellation) HolidayColors.Success else HolidayColors.InkMuted, modifier = Modifier.weight(1f))
            val perNight = if (o.units > 1) o.subtotal / (o.units * o.quantity.coerceAtLeast(1)) else o.unitPrice
            Text("${money(perNight)}/mlm", style = MaterialTheme.typography.titleMedium, color = if (selected) HolidayColors.Deep else HolidayColors.Ink)
        }
    }
}

// ---------- HL-10 Data pemesan ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BookerScreen(vm: HolidayViewModel, nav: NavController) {
    val notice = rememberNotice()
    val d = vm.draft
    if (d == null) {
        Page(title = "Data Pemesan", onBack = { nav.popBackStack() }) {
            EmptyState("Pilihan pesanan hilang", "Aplikasi dimuat ulang sebelum pesanan dibuat. Pilih kamar atau tiket lagi.", "Ke pencarian",
                { nav.openTab(vm, Tab.Explore) })
        }
        return
    }
    val o = d.rate.offer
    val p = vm.profile
    var name by rememberSaveable { mutableStateOf(p?.name.orEmpty()) }
    var email by rememberSaveable { mutableStateOf(p?.email.orEmpty()) }
    var phone by rememberSaveable { mutableStateOf(p?.phone.orEmpty()) }
    var same by rememberSaveable { mutableStateOf(true) }
    val guests = remember { mutableStateListOf(*Array(o.travelerCount) { "" }) }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }
    var picker by remember { mutableIntStateOf(-1) }
    var busy by remember { mutableStateOf(false) }
    val savedTravelers by produceState(initialValue = emptyList<com.holiday.travel.SavedTraveler>(), vm.owner) {
        value = withContext(Dispatchers.IO) { vm.account.travelers() }
    }
    val who = if (o.isHotel) "Tamu" else "Penumpang"
    Page(title = "Data Pemesan", onBack = { nav.popBackStack() }, gap = Space.Lg,
        sticky = {
            StickyTotalBar("Total", money(o.subtotal), "Lanjut Pembayaran", busy = busy, onAction = {
                val names = guests.mapIndexed { i, g -> if (i == 0 && same) name else g }
                errors = buildMap {
                    if (name.trim().length < 2) put("name", "Tulis nama sesuai identitas.")
                    if (!vm.validEmail(email)) put("email", "Masukkan email lengkap.")
                    if (!validPhone(phone)) put("phone", "Nomor HP 9–15 digit.")
                    names.forEachIndexed { i, n -> if (n.trim().length < 2) put("g$i", "Isi nama ${who.lowercase()} ${i + 1}.") }
                }
                if (errors.isNotEmpty()) { notice("Periksa kolom yang ditandai merah."); return@StickyTotalBar }
                if (vm.freshPrice(d) != o.unitPrice) { nav.navigate(Route.PriceChanged); return@StickyTotalBar }
                busy = true
                vm.hold(name, email, phone, names)
                    .onSuccess { id -> nav.navigate(Route.payment(id)) }
                    .onFailure { notice(it.message ?: "Pesanan gagal dibuat. Coba lagi.") }
                busy = false
            })
        }) {
        StepPills(0)
        SectionTitle("Ringkasan pesanan", style = MaterialTheme.typography.titleMedium)
        HolidayCard(padding = Space.Md) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Md), verticalAlignment = Alignment.CenterVertically) {
                val scene = d.product.optString("s")
                if (scene.isNotEmpty()) {
                    if (o.isHotel) {
                        Photo(vm.catalog.cover(d.product), o.title, Modifier.size(80.dp).clip(Radius.Md))
                    } else {
                        Box(
                            Modifier
                                .width(84.dp)
                                .height(54.dp)
                                .clip(Radius.Md)
                                .background(HolidayColors.Surface)
                                .border(1.dp, HolidayColors.OutlineSoft.copy(alpha = 0.8f), Radius.Md)
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Photo(vm.catalog.picture(scene), o.title, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                        }
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(o.title, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                    Text(o.detail, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                    Text(if (o.isHotel || o.returnTrip) dateRange(o.start, o.end) else dateRange(o.start, o.start),
                        style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                }
            }
        }
        SectionTitle("Data pemesan", style = MaterialTheme.typography.titleMedium)
        LabeledField("Nama lengkap", name, { name = it }, placeholder = "Nama sesuai identitas", error = errors["name"])
        LabeledField("Email", email, { email = it.trim() }, keyboard = KeyboardType.Email, error = errors["email"],
            helper = "Voucher dan e-tiket dikirim ke email ini.")
        LabeledField("Nomor HP", phone, { phone = it }, keyboard = KeyboardType.Phone, error = errors["phone"])
        SectionTitle("Data ${who.lowercase()}", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(Radius.Md).border(1.dp, HolidayColors.OutlineSoft, Radius.Md)
            .clickable(role = Role.Checkbox) { same = !same }.padding(horizontal = Space.Sm), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(same, null, colors = CheckboxDefaults.colors(checkedColor = HolidayColors.Brand))
            Text("Pemesan juga ${who.lowercase()}", style = MaterialTheme.typography.bodyMedium, color = HolidayColors.Ink)
        }
        guests.indices.forEach { i ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$who ${i + 1}", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink, modifier = Modifier.weight(1f))
                if (savedTravelers.isNotEmpty()) SmallPill("Penumpang tersimpan") { picker = i }
            }
            if (i == 0 && same) Text(name.ifBlank { "Mengikuti nama pemesan" }, style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
            else LabeledField("Nama $who ${i + 1}".lowercase().replaceFirstChar { it.uppercase() }, guests[i], { guests[i] = it },
                placeholder = "Nama sesuai identitas", error = errors["g$i"])
        }
    }
    if (picker >= 0) {
        ModalBottomSheet(onDismissRequest = { picker = -1 }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = HolidayColors.Surface) {
            Column(Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Xxl).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(Space.Sm)) {
                SectionTitle("Penumpang tersimpan", style = MaterialTheme.typography.titleLarge)
                savedTravelers.forEach { t ->
                    InfoCard(t.name, "${t.idType} · lahir ${t.birthDate}", onClick = {
                        if (picker == 0) same = false
                        guests[picker] = t.name; picker = -1
                    })
                }
            }
        }
    }
}

// ---------- Variasi 4 Harga berubah ----------

@Composable
internal fun PriceChangedScreen(vm: HolidayViewModel, nav: NavController) {
    val d = vm.draft ?: run { nav.popBackStack(); return }
    val fresh = vm.freshPrice(d)
    Page(title = "Harga kamar berubah", onBack = { nav.popBackStack() }, footer = {
        HolidayButton("Setujui harga", { vm.acceptFreshPrice(); nav.popBackStack() })
    }) {
        InfoCard("Harga sebelumnya", money(d.rate.offer.unitPrice) + " per malam")
        InfoCard("Harga terbaru", money(fresh) + " per malam")
        Text("Setujui harga terbaru untuk melanjutkan pembayaran.", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        HolidayButton("Kembali ke pilihan kamar", { nav.popBackStack(Route.Booker, inclusive = true) }, kind = ButtonKind.Secondary)
    }
}

// ---------- HL-11 Pembayaran ----------

private val methods = listOf(
    Triple("QRIS", "QRIS", "Pindai kode QR"),
    Triple("Tunai", "Tunai", "Bayar di hotel saat check-in"),
    Triple("Kartu debit", "Kartu debit", "Bayar lewat gateway pembayaran"),
    Triple("E-wallet", "E-wallet", "Bayar dari aplikasi dompet digital"),
    Triple("Transfer bank", "Transfer bank", "Bayar ke nomor virtual account"),
)

/** Pesanan untuk layar pembayaran; status selain HELD dialihkan. Null berarti sudah dialihkan. */
@Composable
private fun heldOrder(vm: HolidayViewModel, nav: NavController, id: String): LocalOrder? {
    @Suppress("UNUSED_VARIABLE") val rev = vm.revision
    val o = vm.order(id)
    LaunchedEffect(o?.status) {
        when (o?.status) {
            "CONFIRMED", "COMPLETED" -> nav.navigate(Route.success(id)) {
                popUpTo(Tab.Home.route) { inclusive = false; saveState = false }
                launchSingleTop = true
                restoreState = false
            }
            "EXPIRED" -> nav.navigate(Route.Timeout) {
                popUpTo(Tab.Home.route) { inclusive = false; saveState = false }
                launchSingleTop = true
                restoreState = false
            }
            "CANCELLED", null -> nav.goOrdersReset(vm)
        }
    }
    return o?.takeIf { it.status == "HELD" }
}

@Composable
internal fun PaymentScreen(vm: HolidayViewModel, nav: NavController, id: String) {
    val notice = rememberNotice()
    val o = heldOrder(vm, nav, id) ?: return
    var method by rememberSaveable { mutableStateOf(o.method.ifBlank { "QRIS" }) }
    var promo by rememberSaveable { mutableStateOf(o.promo) }
    var applied by rememberSaveable { mutableStateOf(o.promo) }
    var discount by rememberSaveable { mutableStateOf(o.discount) }
    var promoError by remember { mutableStateOf<String?>(null) }
    val left = rememberRemaining(o.deadline)
    LaunchedEffect(left == 0L) { if (left == 0L) vm.touch() }
    val options = methods.filter { it.first != "Tunai" || o.kind.equals("hotel", true) }
    val total = o.subtotal - discount
    Page(title = "Pembayaran", onBack = { nav.popBackStack() }, footer = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Total bayar", style = MaterialTheme.typography.bodyLarge, color = HolidayColors.Ink, modifier = Modifier.weight(1f))
            Text(money(total), style = MaterialTheme.typography.headlineMedium, color = HolidayColors.Ink)
        }
        HolidayButton(if (method == "Tunai") "Lanjut bayar di hotel" else "Bayar ${money(total)}", {
            vm.setPayment(id, method, applied)
                .onSuccess { nav.navigate(Route.instruction(id)) }
                .onFailure { notice(it.message ?: "Metode belum bisa dipakai.") }
        })
    }) {
        StepPills(1)
        InfoCard("Selesaikan dalam ${mmss(left)}", if (o.kind.equals("hotel", true)) "Stok kamar ditahan selama waktu pembayaran."
            else "Kursi ditahan selama waktu pembayaran.")
        HolidayCard(color = HolidayColors.PromoSoft.copy(alpha = 0.55f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                Tag("PROMO", Tone.PromoSolid)
                Text("Kode promo & diskon", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(vertical = Space.Xs),
                horizontalArrangement = Arrangement.spacedBy(Space.Sm)
            ) {
                appPromos.forEach { item ->
                    val isApplied = applied == item.code
                    Text(
                        item.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isApplied) Color.White else HolidayColors.OnPromoSoft,
                        modifier = Modifier
                            .clip(Radius.Pill)
                            .background(if (isApplied) HolidayColors.Promo else HolidayColors.Surface)
                            .border(1.dp, HolidayColors.Promo.copy(alpha = 0.45f), Radius.Pill)
                            .clickable(role = Role.Button) {
                                promo = item.code
                                promoError = null
                                vm.promoPreview(item.code, o.subtotal)
                                    .onSuccess { discount = it; applied = item.code; notice("Potongan ${money(it)} diterapkan") }
                                    .onFailure { promoError = it.message }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                LabeledField("Kode", promo, { promo = it.uppercase(); promoError = null }, Modifier.weight(1f),
                    placeholder = "Masukkan kode promo", error = promoError)
                HolidayButton(if (applied.isNotEmpty() && applied == promo) "Hapus" else "Terapkan", {
                    if (applied.isNotEmpty() && applied == promo) { applied = ""; promo = ""; discount = 0 }
                    else vm.promoPreview(promo, o.subtotal).onSuccess { discount = it; applied = promo.trim().uppercase(); notice("Potongan ${money(it)} diterapkan") }
                        .onFailure { promoError = it.message }
                }, Modifier, kind = ButtonKind.Promo)
            }
        }
        SectionTitle("Metode pembayaran", style = MaterialTheme.typography.titleLarge)
        options.forEach { (key, title, hint) ->
            val on = key == method
            Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(Radius.Xl)
                .background(if (on) HolidayColors.Mist.copy(alpha = .5f) else HolidayColors.Surface)
                .border(if (on) 2.dp else 1.dp, if (on) HolidayColors.Brand else HolidayColors.OutlineSoft.copy(alpha = .6f), Radius.Xl)
                .clickable(role = Role.RadioButton) { method = key }.padding(horizontal = Space.Sm, vertical = Space.Sm),
                verticalAlignment = Alignment.CenterVertically) {
                RadioButton(on, null, colors = RadioButtonDefaults.colors(selectedColor = HolidayColors.Brand))
                Column(Modifier.padding(start = Space.Sm)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                    Text(hint, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                }
            }
        }
        PriceSummary(vm, o, applied, discount)
        Text("Mode demo: tidak ada uang yang ditarik. Pembayaran hanya disimulasikan di HP ini.",
            style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
    }
}

@Composable
private fun PriceSummary(vm: HolidayViewModel, order: LocalOrder, promo: String, discount: Long) {
    val count = order.quantity
    val hotel = order.kind.equals("hotel", true)
    val rates = remember(order, vm.catalog) {
        if (hotel) {
            val property = vm.hotel(order.productId.substringBefore(':'))
            val room = vm.catalog.rooms.find { it.code == order.productId.substringAfter(':') }
            val nights = ChronoUnit.DAYS.between(order.start, order.end).toInt()
            // Only show current catalog rates if they reconcile with the held price.
            val nightly = if (property != null && room != null) List(nights) { index ->
                val date = order.start.plusDays(index.toLong())
                shortDate(date) to roomNightPrice(property, room, date)
            } else emptyList()
            if (nightly.sumOf { it.second } * count == order.subtotal &&
                nightly.firstOrNull()?.second == order.unitPrice
            ) nightly else emptyList()
        } else {
            val remaining = order.subtotal - order.unitPrice * count
            buildList {
                add("Berangkat · ${shortDate(order.start)}" to order.unitPrice)
                if (remaining > 0) add("Pulang · ${shortDate(order.end)}" to remaining / count)
            }
        }
    }
    HolidayCard(padding = Space.Md) {
        Text("Ringkasan harga", style = MaterialTheme.typography.titleLarge, color = HolidayColors.Ink)
        Text(order.title, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
        Text(order.detail, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        HorizontalDivider(Modifier.padding(vertical = Space.Sm), color = HolidayColors.OutlineSoft)
        val unit = if (hotel) "kamar" else "tiket"
        if (rates.isEmpty()) {
            PriceLine(dateRange(order.start, order.end), money(order.subtotal))
        }
        rates.forEach { (label, price) ->
            PriceLine("$label\n$count $unit × ${money(price)}", money(price * count))
        }
        HorizontalDivider(Modifier.padding(vertical = Space.Sm), color = HolidayColors.OutlineSoft)
        PriceLine("Subtotal", money(order.subtotal))
        PriceLine("Pajak dan biaya", "Sudah termasuk")
        if (discount > 0) PriceLine("Diskon $promo", "−${money(discount)}")
        else PriceLine("Diskon promo", money(0L))
        HorizontalDivider(Modifier.padding(vertical = Space.Sm), color = HolidayColors.OutlineSoft)
        PriceLine("Total bayar", money(order.subtotal - discount), total = true)
    }
}

@Composable
private fun PriceLine(label: String, value: String, total: Boolean = false) {
    val style = if (total) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
        Text(label, Modifier.weight(1f), style = style, color = HolidayColors.Ink)
        Text(value, style = style, color = if (total) HolidayColors.BrandText else HolidayColors.Ink)
    }
}

// ---------- Instruksi per metode: Variasi 3 QRIS, Tunai, Kartu debit, E-wallet, Transfer bank ----------

@Composable
internal fun InstructionScreen(vm: HolidayViewModel, nav: NavController, id: String) {
    val notice = rememberNotice()
    val o = heldOrder(vm, nav, id) ?: return
    val left = rememberRemaining(o.deadline)
    LaunchedEffect(left == 0L) { if (left == 0L) vm.touch() }
    fun paid() {
        val ok = if (o.method == "Tunai") vm.payAtHotel(id) else vm.pay(id)
        if (!ok) notice("Pembayaran belum diterima. Waktu bayar mungkin sudah habis.")
    }
    val dates = if (o.kind.equals("hotel", true) || o.start != o.end) dateRange(o.start, o.end) else dateRange(o.start, o.start)
    val title = when (o.method) {
        "QRIS" -> "Bayar dengan QRIS"; "Tunai" -> "Bayar tunai di hotel"; "Kartu debit" -> "Bayar dengan kartu debit"
        "E-wallet" -> "Bayar dengan e-wallet"; else -> "Transfer bank"
    }
    val action = when (o.method) {
        "QRIS" -> "Cek status pembayaran"; "Tunai" -> "Ajukan pesanan"; "Transfer bank" -> "Cek status transfer"
        else -> "Simulasikan pembayaran"
    }
    Page(title = title, onBack = { nav.popBackStack() }, footer = {
        if (o.method != "Tunai") Text("Mode demo: menekan tombol di bawah dianggap pembayaran berhasil.",
            style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        HolidayButton(action, ::paid)
    }) {
        if (o.method != "Tunai") Row(Modifier.fillMaxWidth().clip(Radius.Xl).background(HolidayColors.Mist.copy(alpha = .7f))
            .padding(horizontal = Space.Lg, vertical = Space.Md), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
            Icon(Icons.Outlined.Schedule, null, tint = HolidayColors.BrandText, modifier = Modifier.size(20.dp))
            Text("Batas waktu bayar", style = MaterialTheme.typography.labelMedium, color = HolidayColors.OnMist, modifier = Modifier.weight(1f))
            Text(mmss(left), style = MaterialTheme.typography.titleMedium, color = HolidayColors.BrandText)
        }
        HolidayCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (o.method == "Tunai") "Total bayar di hotel" else "Total bayar", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                    Text("${o.title} · $dates", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                }
                Text(money(o.total), style = MaterialTheme.typography.titleLarge, color = HolidayColors.Deep)
            }
        }
        PaymentCode(o)
        when (o.method) {
            "Tunai" -> Steps("Ketentuan bayar tunai", listOf("Pesanan langsung tercatat di Holiday.com.",
                "Pembayaran ${money(o.total)} dilakukan di resepsionis saat check-in.", "Siapkan kartu identitas sesuai nama pemesan."))
            "Kartu debit" -> {
                Notice(Icons.Outlined.Lock, "Detail kartu diproses penyedia pembayaran. Holiday.com tidak menyimpan nomor kartu.")
                Steps("Langkah pembayaran", listOf("Lanjutkan ke halaman penyedia pembayaran.", "Masukkan nomor kartu debit, masa berlaku, dan CVV.",
                    "Selesaikan verifikasi OTP dari bank penerbit."))
            }
            "E-wallet" -> Steps("Langkah pembayaran", listOf("Buka aplikasi e-wallet di HP.", "Periksa tagihan Holiday.com sebesar ${money(o.total)}.",
                "Setujui pembayaran dengan PIN."))
            "Transfer bank" -> {
                Steps("Cara transfer", listOf("Buka aplikasi mobile banking atau ATM.", "Pilih menu Transfer Virtual Account.",
                    "Masukkan nomor VA dan konfirmasi nominal ${money(o.total)}."))
            }
        }
    }
}


@Composable
internal fun PaymentCode(o: LocalOrder) {
    val context = LocalContext.current
    val notice = rememberNotice()
    when (o.method) {
        "QRIS" -> HolidayCard(padding = Space.Xl) {
            val qr = remember(o.code) { BookingTicket.qr("PAY-" + o.code).asImageBitmap() }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Md)) {
                Image(qr, "Kode QR pembayaran ${o.code}", Modifier.size(160.dp).clip(Radius.Lg).border(2.dp, HolidayColors.Ink, Radius.Lg).padding(Space.Sm))
                Text("QRIS demo · Tidak untuk pembayaran nyata", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
            }
        }
        "Transfer bank" -> {
            val va = "8808 " + o.code.filter(Char::isLetterOrDigit).map { (it.code % 10).toString() }.joinToString("").take(8).chunked(4).joinToString(" ")
            HolidayCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Virtual account demo", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                        Text(va, style = MonoSmall, color = HolidayColors.InkMuted)
                    }
                    Row(Modifier.heightIn(min = 44.dp).clip(Radius.Pill).background(HolidayColors.Mist)
                        .clickable(role = Role.Button) {
                            context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Virtual account", va.replace(" ", "")))
                            notice("Nomor VA disalin")
                        }.padding(horizontal = 14.dp, vertical = Space.Sm), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.ContentCopy, null, tint = HolidayColors.BrandText, modifier = Modifier.size(16.dp))
                        Text("Salin", style = MaterialTheme.typography.labelSmall, color = HolidayColors.BrandText)
                    }
                }
            }
        }
    }
}
@Composable
private fun Steps(title: String, lines: List<String>) {
    HolidayCard {
        Text(title, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
        lines.forEachIndexed { i, line ->
            Text("${i + 1}. $line", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
private fun Notice(icon: ImageVector, text: String) {
    Row(Modifier.fillMaxWidth().clip(Radius.Xl).background(HolidayColors.Mist.copy(alpha = .7f)).padding(horizontal = Space.Lg, vertical = Space.Md),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
        Icon(icon, null, tint = HolidayColors.BrandText, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = HolidayColors.OnMist)
    }
}

// ---------- Variasi 5 Waktu bayar habis ----------

@Composable
internal fun TimeoutScreen(vm: HolidayViewModel, nav: NavController) {
    Page(title = "Waktu pembayaran habis", footer = {
        Callout("Cari ketersediaan terbaru", "Kembali ke pencarian") { nav.openTab(vm, Tab.Explore) }
        HolidayButton("Cari ulang", { vm.draft = null; nav.navigate(Route.Results) { popUpTo("beranda") } })
    }) {
        Text("Stok dilepas karena pembayaran tidak selesai dalam 15 menit. Cari kembali untuk memeriksa harga dan ketersediaan terbaru.",
            style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
    }
}

// ---------- HL-12 Konfirmasi dan pesanan tunai diajukan ----------

@Composable
internal fun SuccessScreen(vm: HolidayViewModel, nav: NavController, id: String) {
    val context = LocalContext.current
    val o = vm.order(id)
    BackHandler { nav.goHome(vm) }
    LaunchedEffect(Unit) { vm.draft = null }
    if (o == null) { nav.goHome(vm); return }
    var canNotify by remember { mutableStateOf(Device.canNotify(context)) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        canNotify = granted
        if (granted) Device.notify(context, o.code.hashCode(), "Voucher sudah terbit", "${o.title} · ${o.code}")
    }
    val cash = o.method == "Tunai"
    val hotel = o.kind.equals("hotel", true)
    Page(
        title = if (cash) "Pesanan diajukan" else "Pesanan terkonfirmasi",
        onBack = { nav.goHome(vm) },
        footer = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.Sm)) {
                HolidayButton("Lihat Pesanan", { nav.goOrdersReset(vm) }, kind = ButtonKind.Primary)
                HolidayButton("Selesai", { nav.goHome(vm) }, kind = ButtonKind.Secondary)
            }
        }
    ) {
        StepPills(2)
        HolidayCard(padding = Space.Xxl) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Md)) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(HolidayColors.Success), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Text(if (cash) "Bayar saat check-in" else "Pembayaran berhasil", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Success)
                Text(
                    if (hotel) "Voucher hotel sudah tersimpan di menu Pesanan." else "E-tiket sudah terbit dan bisa dibuka di menu Pesanan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HolidayColors.InkMuted
                )
            }
        }
        HolidayCard {
            Text("Kode pesanan", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
            Text(o.code, style = MonoLarge, color = HolidayColors.Ink)
        }
        InfoCard(o.title, "${o.detail} · ${dateRange(o.start, o.end)}")
        if (cash) InfoCard("Total bayar di hotel", money(o.total) + " · dibayar tunai di resepsionis")
        if (Build.VERSION.SDK_INT >= 33 && !canNotify) HolidayCard(color = HolidayColors.Mist.copy(alpha = .7f)) {
            Text("Aktifkan notifikasi", style = MaterialTheme.typography.titleMedium, color = HolidayColors.OnMist)
            Text("Dapatkan kabar voucher dan pengingat check-in sehari sebelum berangkat.", style = MaterialTheme.typography.bodySmall,
                color = HolidayColors.InkMuted)
            TextLink("Izinkan notifikasi", { ask.launch(Manifest.permission.POST_NOTIFICATIONS) })
        }
    }
}

// ---------- HL-13 Voucher / e-tiket ----------

@Composable
internal fun VoucherScreen(vm: HolidayViewModel, nav: NavController, id: String) {
    val context = LocalContext.current
    val notice = rememberNotice()
    val o = vm.order(id)
    if (o == null || o.status !in setOf("CONFIRMED", "COMPLETED")) {
        Page(title = "Voucher", onBack = { nav.popBackStack() }) {
            EmptyState("Voucher belum tersedia", "Voucher terbit setelah pembayaran berhasil.", "Lihat pesanan", { nav.openTab(vm, Tab.Orders) })
        }
        return
    }
    val hotel = o.kind.equals("hotel", true)
    val names = vm.travelersOf(id)
    val stay = if (hotel) "${shortDate(o.start)}, 14.00 – ${shortDate(o.end)}, 12.00" else o.detail.substringAfter(" · ").substringBefore(" · ") + " · " + dateRange(o.start, o.end)
    val qr = remember(o.code) { BookingTicket.qr(o.code).asImageBitmap() }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)!!.use { BookingTicket.write(it, o, names, dateRange(o.start, o.end), money(o.total)) }
        }.onSuccess { notice("PDF tersimpan") }.onFailure { notice("PDF gagal disimpan. Pilih lokasi lain lalu coba lagi.") }
    }
    Page(title = if (hotel) "Voucher hotel" else "E-tiket", onBack = { nav.popBackStack() }, footer = {
        HolidayButton("Simpan PDF", { save.launch("Holiday-${o.code}.pdf") })
    }) {
        HolidayCard(padding = Space.Xl) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.Md)) {
                Image(qr, "Kode QR ${if (hotel) "voucher" else "e-tiket"} ${o.code}", Modifier.size(160.dp).clip(Radius.Lg)
                    .border(2.dp, HolidayColors.Ink, Radius.Lg).padding(Space.Sm))
                Text("Tunjukkan kode ini saat ${if (hotel) "check-in" else "naik"}", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
            }
        }
        HolidayCard {
            Text(o.code, style = MonoLarge, color = HolidayColors.Ink)
            Text("${o.title} · ${o.detail}", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        }
        InfoCard(if (hotel) "Waktu menginap" else "Jadwal", stay)
        if (names.isNotEmpty()) InfoCard(if (hotel) "Tamu" else "Penumpang", names.joinToString(", "))
        Text("Voucher tersimpan di HP ini dan bisa dibuka tanpa internet.", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        HolidayButton("Bagikan ${if (hotel) "voucher" else "e-tiket"}", {
            share(context, "${o.title}\nKode pesanan ${o.code}\n$stay\nHoliday.com (simulasi)")
        }, kind = ButtonKind.Secondary)
    }
}
