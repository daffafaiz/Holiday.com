package com.holiday.travel.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MyLocation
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.holiday.travel.Device
import com.holiday.travel.HolidayViewModel
import com.holiday.travel.Load
import com.holiday.travel.Rate
import com.holiday.travel.ResultItem
import com.holiday.travel.SortBy
import com.holiday.travel.amenities
import com.holiday.travel.code
import com.holiday.travel.displayName
import com.holiday.travel.indo
import com.holiday.travel.isHotel
import com.holiday.travel.money
import com.holiday.travel.score
import com.holiday.travel.thousands
import com.holiday.travel.ui.components.ButtonKind
import com.holiday.travel.ui.components.CircleIconButton
import com.holiday.travel.ui.components.EmptyState
import com.holiday.travel.ui.components.ErrorState
import com.holiday.travel.ui.components.HolidayButton
import com.holiday.travel.ui.components.HolidayCard
import com.holiday.travel.ui.components.LazyPage
import com.holiday.travel.ui.components.Page
import com.holiday.travel.ui.components.Photo
import com.holiday.travel.ui.components.ScoreBadge
import com.holiday.travel.ui.components.SectionTitle
import com.holiday.travel.ui.components.SkeletonList
import com.holiday.travel.ui.components.StickyTotalBar
import com.holiday.travel.ui.components.Tab
import com.holiday.travel.ui.components.Tag
import com.holiday.travel.ui.components.Tone
import com.holiday.travel.ui.components.rememberNotice
import com.holiday.travel.ui.theme.HolidayColors
import com.holiday.travel.ui.theme.Radius
import com.holiday.travel.ui.theme.Space
import org.json.JSONObject
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.coroutines.cancellation.CancellationException

/** Muat hasil di thread IO; `attempt` naik saat tombol Coba lagi ditekan. */
@Composable
private fun rememberResults(vm: HolidayViewModel): Pair<Load<List<ResultItem>>, () -> Unit> {
    val q = vm.search
    var attempt by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf<Load<List<ResultItem>>>(Load.Loading) }
    LaunchedEffect(q, attempt, vm.revision) {
        state = Load.Loading
        state = try { Load.Ready(vm.loadResults(q)) }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { Load.Failed(e.message ?: "Data katalog tidak terbaca.") }
    }
    return state to { attempt++ }
}

/** Tombol "sekitar saya": izin lokasi, lalu kota katalog terdekat. */
@Composable
private fun rememberNearby(vm: HolidayViewModel): () -> Unit {
    val context = LocalContext.current
    val notice = rememberNotice()
    fun apply() { if (vm.useNearestCity() == null) notice("Lokasi belum tersedia. Nyalakan lokasi HP lalu coba lagi.") }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) apply() else notice("Izin lokasi ditolak. Pilih kota secara manual di pencarian.")
    }
    return { if (Device.hasLocation(context)) apply() else ask.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }
}

internal fun Rate.isBest(item: ResultItem) = this == item.best

internal val ResultItem.best: Rate get() = rates.filter { it.available }.minByOrNull { it.offer.subtotal } ?: cheapest

// ---------- HL-08 Hasil pencarian + Variasi 6/7/8 ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ResultsScreen(vm: HolidayViewModel, nav: NavController) {
    val q = vm.search
    val (state, retry) = rememberResults(vm)
    val nearby = rememberNearby(vm)
    var sheet by remember { mutableStateOf<String?>(null) }
    val arranged = remember(state, vm.filters, vm.sort) {
        (state as? Load.Ready)?.data?.let { vm.arrange(it) }.orEmpty()
    }
    LazyPage(title = if (state is Load.Loading) "Memuat hasil pencarian" else "Hasil Pencarian", onBack = { nav.popBackStack() }) {
        item(key = "summary") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(vm.summary(), style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted, modifier = Modifier.weight(1f))
                Text("Termasuk pajak", style = MaterialTheme.typography.labelSmall, color = HolidayColors.Success)
            }
        }
        item(key = "controls") {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                val f = vm.filters.count
                SmallPill(if (f > 0) "Filter ($f)" else "Filter", Modifier.weight(1f)) { sheet = "filter" }
                SmallPill("Urutkan", Modifier.weight(1f)) { sheet = "sort" }
                if (q.hotel) SmallPill("Peta", Modifier.weight(1f)) { nav.navigate(Route.Map) }
            }
        }
        if (q.hotel) {
            item(key = "nearby") {
                Column(verticalArrangement = Arrangement.spacedBy(Space.Xs)) {
                    val count = if (state is Load.Ready) arranged.size else null
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(Radius.Xl).background(HolidayColors.Mist.copy(alpha = .7f))
                        .clickable(role = Role.Button, onClick = nearby).padding(horizontal = Space.Md, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                        Icon(Icons.Outlined.MyLocation, null, tint = HolidayColors.BrandText, modifier = Modifier.size(18.dp))
                        Text("Tampilkan hotel di sekitar saya", style = MaterialTheme.typography.labelMedium, color = HolidayColors.OnMist,
                            modifier = Modifier.weight(1f))
                        if (count != null) Text("$count hasil", style = MaterialTheme.typography.bodySmall, color = HolidayColors.Deep)
                    }
                    vm.nearbyNote?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted) }
                }
            }
        }
        when (state) {
            Load.Loading -> item(key = "loading") { SkeletonList(animate = !vm.motionReduced) }
            is Load.Failed -> item(key = "failed") {
                ErrorState("Hasil belum bisa dimuat", "Periksa koneksi lalu coba lagi untuk memuat hasil pencarian. (${state.message})",
                    retry, "Buka pencarian") { nav.openTab(vm, Tab.Explore) }
            }
            is Load.Ready -> {
                when {
                    state.data.isEmpty() -> item(key = "empty") {
                        EmptyState("Tidak ada yang tersedia",
                            if (q.hotel) "Semua kamar di tanggal ini penuh atau tidak muat untuk ${q.adults + q.children} tamu. Coba tanggal atau kota lain."
                            else "Jadwal di tanggal ini sudah lewat atau penuh. Coba tanggal lain.",
                            "Ubah pencarian", { nav.popBackStack() })
                    }
                    arranged.isEmpty() -> item(key = "filteredEmpty") {
                        EmptyState("Tidak ada yang cocok dengan filter", "${state.data.size} hasil tersembunyi oleh filter.",
                            "Hapus filter", { vm.filters = com.holiday.travel.Filters() })
                    }
                    else -> items(arranged, key = { it.product.code }) { item ->
                        if (item.product.isHotel) HotelResultCard(vm, item) { nav.navigate(Route.hotel(item.product.code)) }
                        else TicketResultCard(vm, item) {
                            val rate = item.best
                            if (!rate.available) return@TicketResultCard
                            vm.startBooking(q, item.product, rate)
                            if (vm.signedIn) nav.navigate(Route.Booker) else nav.needLogin(vm, Route.Booker)
                        }
                    }
                }
            }
        }
    }
    val open = sheet ?: return
    ModalBottomSheet(onDismissRequest = { sheet = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = HolidayColors.Surface) {
        Column(Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Xxl).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(Space.Xs)) {
            if (open == "filter") {
                SectionTitle("Filter", style = MaterialTheme.typography.titleLarge)
                val f = vm.filters
                CheckRow("Batal gratis", f.freeCancel) { vm.filters = f.copy(freeCancel = it) }
                if (q.hotel) {
                    CheckRow("Skor 8 ke atas", f.score8) { vm.filters = f.copy(score8 = it) }
                    CheckRow("Termasuk sarapan", f.breakfast) { vm.filters = f.copy(breakfast = it) }
                }
            } else {
                SectionTitle("Urutkan", style = MaterialTheme.typography.titleLarge)
                SortBy.entries.filter { q.hotel || it == SortBy.Price }.forEach { s ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.RadioButton) { vm.sort = s; sheet = null },
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(vm.sort == s, null, colors = RadioButtonDefaults.colors(selectedColor = HolidayColors.Brand))
                        Text(s.label, style = MaterialTheme.typography.bodyLarge, color = HolidayColors.Ink, modifier = Modifier.padding(start = Space.Md))
                    }
                }
            }
            HolidayButton("Selesai", { sheet = null }, Modifier.fillMaxWidth().padding(top = Space.Md))
        }
    }
}

@Composable
internal fun SmallPill(text: String, modifier: Modifier = Modifier, selected: Boolean = false, onClick: () -> Unit) {
    Box(modifier.heightIn(min = 44.dp).clip(Radius.Pill).background(if (selected) HolidayColors.Brand else HolidayColors.Surface)
        .then(if (selected) Modifier else Modifier.border(1.dp, HolidayColors.OutlineSoft, Radius.Pill))
        .clickable(role = Role.Button, onClick = onClick).padding(horizontal = Space.Md, vertical = 10.dp),
        contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (selected) Color.White else HolidayColors.Deep,
            textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Checkbox) { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, null, colors = CheckboxDefaults.colors(checkedColor = HolidayColors.Brand))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = HolidayColors.Ink, modifier = Modifier.padding(start = Space.Md))
    }
}

@Composable
private fun HotelResultCard(vm: HolidayViewModel, item: ResultItem, onClick: () -> Unit) {
    val h = item.product
    val best = item.best
    HolidayCard(onClick = onClick, padding = Space.Md) {
        Row(horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
            Photo(vm.catalog.cover(h), null, Modifier.width(96.dp).height(116.dp).clip(Radius.Md), thumbnail = true)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(h.displayName, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                        Text("${h.getString("area")} · ${h.getString("tipe")}", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                    }
                    ScoreBadge(score(h.getDouble("sk")))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (item.rates.any { it.offer.freeCancellation && it.available }) Tag("Batal gratis", Tone.Success)
                    val left = item.rates.filter { it.available }.minOfOrNull { it.left }
                    if (left != null && left <= 3) Tag("Sisa $left kamar", Tone.Promo)
                    else if ("sarapan" in h.amenities) Tag("Ada sarapan", Tone.Brand)
                }
                if (best.available) Text("${money(best.offer.subtotal)} total", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Deep)
                else Text("Penuh di tanggal ini", style = MaterialTheme.typography.titleMedium, color = HolidayColors.InkMuted)
            }
        }
    }
}

@Composable
private fun TicketResultCard(vm: HolidayViewModel, item: ResultItem, onClick: () -> Unit) {
    val t = item.product
    val rate = item.best
    val o = rate.offer
    val minutes = t.getInt("d")
    val scene = t.optString("s")
    HolidayCard(onClick = if (rate.available) onClick else null, padding = Space.Md) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Space.Md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (scene.isNotEmpty()) {
                Box(
                    Modifier
                        .width(82.dp)
                        .height(50.dp)
                        .clip(Radius.Md)
                        .background(HolidayColors.Surface)
                        .border(1.dp, HolidayColors.OutlineSoft.copy(alpha = 0.75f), Radius.Md)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Photo(
                        vm.catalog.picture(scene),
                        t.displayName,
                        Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Xs)) {
                    Text(
                        t.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = HolidayColors.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Tag(if (t.optInt("tr") > 0) "${t.optInt("tr")} transit" else "Langsung", Tone.Brand)
                }
                Text(
                    "${t.getString("k")} · ${o.detail.substringAfterLast(" · ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = HolidayColors.InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = Space.Sm, bottom = Space.Xs)) {
            Text(t.getString("j"), style = MaterialTheme.typography.titleLarge, color = HolidayColors.Ink)
            Text("  ·  ${minutes / 60}j ${minutes % 60}m  ·  ", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
            Text(t.getString("t") + if (t.optInt("esok") == 1) " (+1)" else "", style = MaterialTheme.typography.titleLarge, color = HolidayColors.Ink)
        }
        if (rate.available) {
            if (o.returnTrip) {
                val returnFare = o.returnUnitPrice ?: o.unitPrice
                val ppPerPerson = o.unitPrice + returnFare
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("${money(ppPerPerson)}/org (PP)", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Deep)
                        Text(
                            "Pergi ${money(o.unitPrice)} + Pulang ${money(returnFare)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = HolidayColors.InkMuted
                        )
                    }
                    Text("Total ${money(o.subtotal)}", style = MaterialTheme.typography.labelLarge, color = HolidayColors.BrandText)
                }
            } else {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${money(o.unitPrice)}/orang", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Deep)
                    if (o.quantity > 1) {
                        Text("Total ${money(o.subtotal)}", style = MaterialTheme.typography.labelMedium, color = HolidayColors.InkMuted)
                    }
                }
            }
        } else {
            Text("Kursi penuh", style = MaterialTheme.typography.titleMedium, color = HolidayColors.InkMuted)
        }
    }
}

// ---------- Kalender harga ----------

@Composable
internal fun CalendarScreen(vm: HolidayViewModel, nav: NavController) {
    val notice = rememberNotice()
    val base = vm.search
    val range = base.datedReturn
    val today = LocalDate.now()
    val last = today.plusYears(1)
    var start by remember { mutableStateOf(maxOf(base.start, today)) }
    var end by remember { mutableStateOf(if (range) maxOf(base.end, start.plusDays(1)) else null) }
    var month by remember { mutableStateOf(YearMonth.from(start)) }
    var prices by remember { mutableStateOf<Map<LocalDate, Long?>>(emptyMap()) }
    var returnPrices by remember { mutableStateOf<Map<LocalDate, Long?>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(month, base) {
        loading = true
        val days = (1..month.lengthOfMonth()).map { month.atDay(it) }.filter { it in today..last }
        prices = prices + vm.monthPrices(base, days)
        if (base.roundTrip && !base.hotel) {
            returnPrices = returnPrices + vm.monthReturnPrices(base, days)
        }
        loading = false
    }

    // Pastikan tanggal berangkat & pulang di luar bulan yang sedang dilihat tetap termuat harganya
    LaunchedEffect(start, end, base) {
        if (start !in prices && start in today..last) {
            prices = prices + (start to vm.cheapestOn(base, start))
        }
        val e = end
        if (e != null && !base.hotel && base.roundTrip && e !in returnPrices && e in today..last) {
            returnPrices = returnPrices + (e to vm.cheapestReturnOn(base, e))
        }
        if (e != null && base.hotel) {
            val n = ChronoUnit.DAYS.between(start, e).toInt().coerceIn(1, 30)
            val missing = (0 until n).map { start.plusDays(it.toLong()) }.filter { it !in prices && it in today..last }
            if (missing.isNotEmpty()) prices = prices + vm.monthPrices(base, missing)
        }
    }

    val pax = (base.adults + base.children).coerceAtLeast(1)
    val nights = end?.let { ChronoUnit.DAYS.between(start, it).toInt().coerceAtLeast(0) } ?: 0

    // Perbaikan kalkulasi harga:
    // - Hotel: jumlahkan malam menginap (check-in s.d. sebelum check-out) x jumlah kamar
    // - Pulang-pergi (pesawat/kereta): HANYA harga tanggal berangkat + harga tanggal pulang x jumlah penumpang!
    // - Sekali jalan (pesawat/kereta): harga tanggal berangkat x jumlah penumpang
    val departUnit = prices[start]
    val returnUnit = end?.let { returnPrices[it] ?: prices[it] }
    val estimate: Long? = when {
        base.hotel -> {
            val stayDays = if (end != null && nights > 0) (0 until nights).map { start.plusDays(it.toLong()) } else listOf(start)
            stayDays.map { prices[it] }.takeIf { list -> list.all { it != null } }?.sumOf { it!! }?.times(base.rooms)
        }
        base.roundTrip -> {
            when {
                departUnit != null && returnUnit != null -> (departUnit + returnUnit) * pax
                departUnit != null -> departUnit * pax
                else -> null
            }
        }
        else -> departUnit?.times(pax)
    }

    val ready = !range || end != null
    val dayFmt = DateTimeFormatter.ofPattern("EEE, d MMM", indo)
    val totalLabel = when {
        base.hotel -> if (end != null) "Perkiraan total ($nights malam)" else "Perkiraan termurah"
        base.roundTrip -> if (end != null) "Total pergi + pulang ($pax org)" else "Pilih tanggal pulang"
        else -> "Perkiraan termurah ($pax org)"
    }

    Page(
        title = "Kalender harga",
        onBack = { nav.popBackStack() },
        trailing = {
            when {
                base.hotel && end != null -> Tag("$nights malam", Tone.Brand)
                base.roundTrip -> Tag("Pulang-pergi", Tone.Brand)
            }
        },
        sticky = {
            StickyTotalBar(
                totalLabel,
                estimate?.let(::money) ?: "–",
                "Terapkan tanggal",
                {
                    vm.search = base.copy(
                        start = start,
                        end = end ?: maxOf(base.end, start.plusDays(1)).let { if (it <= start) start.plusDays(1) else it }
                    )
                    nav.popBackStack()
                },
                enabled = ready
            )
        }
    ) {
        HolidayCard(padding = Space.Md) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(if (base.hotel) "Check-in" else "Berangkat", style = MaterialTheme.typography.labelSmall, color = HolidayColors.InkMuted)
                    Text(start.format(dayFmt), style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                    if (!base.hotel && departUnit != null) {
                        Text("${money(departUnit)}/org", style = MaterialTheme.typography.labelSmall, color = HolidayColors.BrandText)
                    }
                }
                if (range) Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(if (base.hotel) "Check-out" else "Pulang", style = MaterialTheme.typography.labelSmall, color = HolidayColors.InkMuted)
                    Text(
                        end?.format(dayFmt) ?: "Pilih tanggal",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (end == null) HolidayColors.BrandText else HolidayColors.Ink
                    )
                    if (!base.hotel && end != null && returnUnit != null) {
                        Text("${money(returnUnit)}/org", style = MaterialTheme.typography.labelSmall, color = HolidayColors.BrandText)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Legend(HolidayColors.Success, "Harga termurah")
            Legend(HolidayColors.Brand, "Dipilih")
            Legend(HolidayColors.OutlineSoft, "Penuh")
        }
        HolidayCard(padding = Space.Lg) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleIconButton(Icons.Outlined.ChevronLeft, "Bulan sebelumnya", { if (month > YearMonth.from(today)) month = month.minusMonths(1) })
                Text(
                    month.format(DateTimeFormatter.ofPattern("MMMM yyyy", indo)).replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleLarge,
                    color = HolidayColors.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                CircleIconButton(Icons.Outlined.ChevronRight, "Bulan berikutnya", { if (month < YearMonth.from(last)) month = month.plusMonths(1) })
            }
            Row(Modifier.padding(top = Space.Sm)) {
                listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min").forEach {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = HolidayColors.InkMuted, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
            val lead = month.atDay(1).dayOfWeek.value - 1
            val cells = List(lead) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
            val pickingReturn = base.roundTrip && !base.hotel && end == null
            fun shownPrice(day: LocalDate): Long? = when {
                !base.hotel && base.roundTrip && (day == end || (pickingReturn && day > start)) ->
                    returnPrices[day] ?: prices[day]
                else -> prices[day]
            }
            val monthPrices = cells.filterNotNull().mapNotNull { shownPrice(it) }
            val cheapest = monthPrices.minOrNull()
            val hasSpread = monthPrices.distinct().size > 1
            cells.chunked(7).forEach { week ->
                Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    week.forEach { day ->
                        if (day == null) Box(Modifier.weight(1f)) else {
                            val price = shownPrice(day)
                            val past = day < today || day > last
                            val isEnd = day == start || day == end
                            val inside = end != null && day > start && day < end!!
                            val canStart = !past && prices[day] != null
                            val canEnd = range && end == null && day > start && price != null && (!base.hotel || day <= start.plusDays(30))
                            val loaded = if (pickingReturn && day > start) returnPrices.containsKey(day) || prices.containsKey(day) else prices.containsKey(day)
                            DayCell(
                                day = day.dayOfMonth,
                                label = when {
                                    past -> "—"
                                    loading && !loaded -> "…"
                                    price == null -> "Penuh"
                                    else -> thousands(price)
                                },
                                selected = isEnd,
                                inside = inside,
                                cheapest = price != null && price == cheapest && (hasSpread || monthPrices.size == 1),
                                enabled = !past && (canStart || canEnd),
                                full = !past && loaded && price == null,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (canEnd) {
                                    val gaps = (0 until ChronoUnit.DAYS.between(start, day)).any { prices[start.plusDays(it)] == null }
                                    if (base.hotel && gaps) notice("Ada malam yang penuh di rentang ini. Pilih tanggal lain.") else end = day
                                } else if (canStart) {
                                    start = day; end = null
                                }
                            }
                        }
                    }
                    repeat(7 - week.size) { Box(Modifier.weight(1f)) }
                }
            }
            Text(
                when {
                    base.hotel -> "Harga per malam untuk satu kamar, sudah termasuk pajak dan biaya."
                    base.roundTrip -> "Pulang-pergi hanya menjumlahkan harga tanggal berangkat dan tanggal pulang (per orang, termasuk pajak)."
                    else -> "Harga per orang sekali jalan, sudah termasuk pajak dan biaya."
                },
                style = MaterialTheme.typography.bodySmall,
                color = HolidayColors.InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = Space.Md)
            )
        }
    }
}

@Composable
private fun Legend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).clip(Radius.Pill).background(color))
        Text(label, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
    }
}

@Composable
private fun DayCell(day: Int, label: String, selected: Boolean, inside: Boolean, cheapest: Boolean, enabled: Boolean, full: Boolean,
                    modifier: Modifier, onClick: () -> Unit) {
    val bg = when { selected -> HolidayColors.Brand; inside -> HolidayColors.Mist; full -> HolidayColors.SurfaceLow; else -> Color.Transparent }
    Column(modifier.heightIn(min = 52.dp).clip(Radius.Sm).background(bg).clickable(enabled = enabled, onClick = onClick)
        .padding(vertical = 6.dp).semantics(mergeDescendants = true) { contentDescription = "Tanggal $day, $label" },
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(day.toString(), style = MaterialTheme.typography.labelMedium,
            color = when { selected -> Color.White; enabled || inside -> HolidayColors.Ink; else -> HolidayColors.InkMuted },
            textDecoration = if (full) TextDecoration.LineThrough else null)
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1,
            color = when { selected -> Color.White; cheapest -> HolidayColors.Success; inside -> HolidayColors.Deep; else -> HolidayColors.InkMuted })
    }
}

// ---------- Peta harga ----------

@Composable
internal fun MapScreen(vm: HolidayViewModel, nav: NavController) {
    val (state, retry) = rememberResults(vm)
    val nearby = rememberNearby(vm)
    var picked by remember { mutableStateOf<String?>(null) }
    val f = vm.filters
    Page(title = "Peta harga", subtitle = vm.summary(), onBack = { nav.popBackStack() },
        trailing = {
            Row(Modifier.heightIn(min = 44.dp).clip(Radius.Pill).background(HolidayColors.Surface)
                .border(1.dp, HolidayColors.OutlineSoft, Radius.Pill).clickable(role = Role.Button) { nav.popBackStack() }
                .padding(horizontal = 14.dp, vertical = Space.Sm), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.AutoMirrored.Outlined.List, null, tint = HolidayColors.Deep, modifier = Modifier.size(18.dp))
                Text("Daftar", style = MaterialTheme.typography.labelMedium, color = HolidayColors.Deep)
            }
        }) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
            SmallPill("Batal gratis", selected = f.freeCancel) { vm.filters = f.copy(freeCancel = !f.freeCancel) }
            SmallPill("Skor 8+", selected = f.score8) { vm.filters = f.copy(score8 = !f.score8) }
            SmallPill("Sarapan", selected = f.breakfast) { vm.filters = f.copy(breakfast = !f.breakfast) }
            SmallPill("Sekitar saya", onClick = nearby)
        }
        vm.nearbyNote?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted) }
        when (state) {
            Load.Loading -> SkeletonList(2, !vm.motionReduced)
            is Load.Failed -> ErrorState("Peta belum bisa dimuat", state.message, retry)
            is Load.Ready -> {
                val items = vm.arrange(state.data).filter { it.product.isHotel }
                val selected = items.firstOrNull { it.product.code == picked } ?: items.firstOrNull()
                PriceMap(vm.catalog.city(vm.search.city).displayName, items, selected?.product?.code, { picked = it }, nearby)
                Text("Peta ilustrasi. Posisi pin perkiraan dalam kota.", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                if (selected == null) EmptyState("Tidak ada hotel yang cocok", "Hapus filter untuk melihat semua hotel.", "Hapus filter",
                    { vm.filters = com.holiday.travel.Filters() })
                else MapPreview(vm, selected.product, selected.best) { nav.navigate(Route.hotel(selected.product.code)) }
            }
        }
    }
}

@Composable
private fun PriceMap(city: String, items: List<ResultItem>, selected: String?, onPick: (String) -> Unit, onLocate: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(360.dp).clip(Radius.Xl).background(HolidayColors.SurfaceLow)
        .border(1.dp, HolidayColors.OutlineSoft, Radius.Xl).semantics { contentDescription = "Peta harga hotel di $city" }) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawPath(Path().apply { moveTo(0f, h * .5f); cubicTo(w * .14f, h * .53f, w * .21f, h * .62f, w * .26f, h * .74f)
                cubicTo(w * .3f, h * .84f, w * .27f, h * .92f, w * .24f, h); lineTo(0f, h); close() }, HolidayColors.WaveLight.copy(alpha = .7f))
            drawPath(Path().apply { moveTo(w * .77f, 0f); cubicTo(w * .73f, h * .16f, w * .81f, h * .29f, w * .9f, h * .42f)
                cubicTo(w * .96f, h * .51f, w, h * .6f, w, h * .7f); lineTo(w, 0f); close() }, HolidayColors.WaveLight.copy(alpha = .55f))
            val road = Color.White
            drawLine(road, Offset(w * .11f, h * .12f), Offset(w * .83f, h * .58f), 6.dp.toPx(), StrokeCap.Round)
            drawLine(road, Offset(w * .34f, h * .05f), Offset(w * .61f, h * .91f), 5.dp.toPx(), StrokeCap.Round)
            drawLine(road, Offset(w * .16f, h * .39f), Offset(w * .76f, h * .3f), 4.dp.toPx(), StrokeCap.Round)
        }
        Text(city, style = MaterialTheme.typography.labelSmall, color = HolidayColors.Deep,
            modifier = Modifier.padding(Space.Lg).clip(Radius.Sm).background(HolidayColors.Mist).padding(horizontal = Space.Sm, vertical = 2.dp))
        items.forEach { item ->
            val p = item.product
            val on = p.code == selected
            val x = maxWidth * (p.getInt("x") / 100f) - 36.dp
            val y = maxHeight * (p.getInt("y") / 100f) - 16.dp
            Box(Modifier.offset(x, y).heightIn(min = 32.dp).clip(Radius.Pill)
                .background(if (on) HolidayColors.Brand else HolidayColors.Surface)
                .border(if (on) 2.dp else 1.dp, if (on) Color.White else HolidayColors.OutlineSoft, Radius.Pill)
                .clickable(role = Role.Button, onClickLabel = "Pilih ${p.displayName}") { onPick(p.code) }
                .padding(horizontal = 12.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                Text("Rp" + thousands(item.best.offer.unitPrice), style = if (on) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelSmall,
                    color = if (on) Color.White else HolidayColors.Ink)
            }
        }
        CircleIconButton(Icons.Outlined.MyLocation, "Hotel di sekitar saya", onLocate, Modifier.align(Alignment.BottomEnd).padding(Space.Md))
    }
}

@Composable
private fun MapPreview(vm: HolidayViewModel, h: JSONObject, rate: Rate, onOpen: () -> Unit) {
    HolidayCard(padding = Space.Md) {
        Row(horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
            Photo(vm.catalog.cover(h), null, Modifier.width(96.dp).height(104.dp).clip(Radius.Lg), thumbnail = true)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(h.displayName, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                        Text("${h.getString("area")} · ${h.getString("tipe")}", style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                    }
                    ScoreBadge(score(h.getDouble("sk")))
                }
                if (rate.offer.freeCancellation) Text("Batal gratis", style = MaterialTheme.typography.bodySmall, color = HolidayColors.Success)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${money(rate.offer.unitPrice)}/mlm", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Deep, modifier = Modifier.weight(1f))
                    HolidayButton("Lihat kamar", onOpen, Modifier, kind = ButtonKind.Primary)
                }
            }
        }
    }
}
