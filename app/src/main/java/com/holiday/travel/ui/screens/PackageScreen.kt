package com.holiday.travel.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.navigation.NavController
import com.holiday.travel.HolidayViewModel
import com.holiday.travel.TripPackage
import com.holiday.travel.money
import com.holiday.travel.shortDate
import com.holiday.travel.ui.components.HolidayCard
import com.holiday.travel.ui.components.Page
import com.holiday.travel.ui.components.Photo
import com.holiday.travel.ui.components.SelectField
import com.holiday.travel.ui.components.SkeletonList
import com.holiday.travel.ui.components.StickyTotalBar
import com.holiday.travel.ui.components.Tag
import com.holiday.travel.ui.components.Tone
import com.holiday.travel.ui.theme.HolidayColors
import com.holiday.travel.ui.theme.Radius
import com.holiday.travel.ui.theme.Space

/** Paket hotel, pesawat, dan kereta dalam satu pesanan. */
@Composable
internal fun PackagesScreen(vm: HolidayViewModel, nav: NavController) {
    var people by rememberSaveable { mutableIntStateOf(2) }
    var chosen by rememberSaveable { mutableStateOf("yog") }
    // Kalender membaca vm.search, jadi tanggal paket memakai pencarian hotel di kota yang dipilih.
    val q = vm.search.copy(kind = "Hotel", city = chosen, hotelId = "", end = maxOf(vm.search.end, vm.search.start.plusDays(1)))
    val packages by produceState<List<TripPackage>?>(null, q.start, q.end, people, vm.revision) {
        value = vm.loadTripPackages(q.start, q.end, people)
    }
    val selected = packages?.firstOrNull { it.city == chosen && it.rate.available }
    val openCalendar = { vm.search = q; nav.navigate(Route.Calendar) }
    Page(title = "Paket liburan", onBack = { nav.popBackStack() }, sticky = {
        StickyTotalBar("Total $people orang", selected?.let { money(it.rate.offer.subtotal) } ?: "–", "Pesan", {
            val p = selected ?: return@StickyTotalBar
            vm.startBooking(q, p.hotel, p.rate)
            if (vm.signedIn) nav.navigate(Route.Booker) else nav.needLogin(vm, Route.Booker)
        }, enabled = selected != null)
    }) {
        Text("Berangkat dari Jakarta naik pesawat, menginap di hotel, lalu pulang naik kereta.",
            style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
            SelectField("Berangkat", shortDate(q.start), openCalendar, Modifier.weight(1f))
            SelectField("Pulang", shortDate(q.end), openCalendar, Modifier.weight(1f))
        }
        Stepper("Penumpang", "Satu kamar untuk dua orang", people, 1, 6) { people = it }
        val list = packages
        when {
            list == null -> SkeletonList(3, !vm.motionReduced)
            list.isEmpty() -> Text("Pesawat paket hari ini sudah berangkat. Pilih tanggal lain.",
                style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
            else -> list.forEach { p -> PackageCard(vm, p, p == selected) { chosen = p.city } }
        }
    }
}

@Composable
private fun PackageCard(vm: HolidayViewModel, p: TripPackage, selected: Boolean, onSelect: () -> Unit) {
    val offer = p.rate.offer
    HolidayCard(onClick = if (p.rate.available) onSelect else null, selected = selected) {
        Photo(vm.catalog.picture(vm.catalog.city(p.city).getString("s")), null,
            Modifier.fillMaxWidth().height(Space.Xxl * 4).clip(Radius.Lg))
        Row(Modifier.padding(top = Space.Sm), verticalAlignment = Alignment.CenterVertically) {
            Text(offer.title, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink, modifier = Modifier.weight(1f))
            Tag(if (!p.rate.available) "Penuh" else if (selected) "Dipilih" else "Pilih", if (selected) Tone.Brand else Tone.Neutral)
        }
        offer.parts.zip(listOf("Pesawat", "Hotel", "Kereta")).forEach { (part, label) ->
            Row(Modifier.padding(top = Space.Xs), horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                Text("$label · ${shortDate(part.start)}\n${part.title}", Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                Text(money(part.subtotal), style = MaterialTheme.typography.bodySmall, color = HolidayColors.Ink)
            }
        }
    }
}
