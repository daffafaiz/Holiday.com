package com.holiday.travel.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DirectionsRailway
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FlightLand
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.holiday.travel.HolidayViewModel
import com.holiday.travel.PROMO_LIMIT
import com.holiday.travel.Search
import com.holiday.travel.code
import com.holiday.travel.dateRange
import com.holiday.travel.displayName
import com.holiday.travel.hotelNightPrice
import com.holiday.travel.money
import com.holiday.travel.score
import com.holiday.travel.shortDate
import com.holiday.travel.ui.components.BrandMark
import com.holiday.travel.ui.components.CircleIconButton
import com.holiday.travel.ui.components.HolidayButton
import com.holiday.travel.ui.components.HolidayCard
import com.holiday.travel.ui.components.InfoCard
import com.holiday.travel.ui.components.LocalNavInset
import com.holiday.travel.ui.components.LocalReduceMotion
import com.holiday.travel.ui.components.Page
import com.holiday.travel.ui.components.Photo
import com.holiday.travel.ui.components.PillTabs
import com.holiday.travel.ui.components.ProfileAvatar
import com.holiday.travel.ui.components.ScoreBadge
import com.holiday.travel.ui.components.SectionTitle
import com.holiday.travel.ui.components.SelectField
import com.holiday.travel.ui.components.Tab
import com.holiday.travel.ui.components.Tag
import com.holiday.travel.ui.components.Tone
import com.holiday.travel.ui.components.WordFlipText
import com.holiday.travel.ui.components.pressable
import com.holiday.travel.ui.components.rememberNotice
import com.holiday.travel.ui.components.reveal
import com.holiday.travel.ui.theme.HolidayColors
import com.holiday.travel.ui.theme.Radius
import com.holiday.travel.ui.theme.Space
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject

private data class HeroSlide(
    val badge: String,
    val location: String,
    val title: String,
    val subtitle: String,
    val scene: String,
    val kind: String,
    val cityId: String? = null,
    val destCode: String? = null
)

private val heroSlides = listOf(
    HeroSlide(
        badge = "REKOMENDASI PILIHAN",
        location = "UBUD, BALI",
        title = "Mau liburan ke mana?",
        subtitle = "Nikmati pura berkolam teratai, terasering hijau, dan vila tropis di Ubud.",
        scene = "sawah",
        kind = "Hotel",
        cityId = "ubd"
    ),
    HeroSlide(
        badge = "TIKET KERETA",
        location = "JAKARTA KE YOGYAKARTA",
        title = "Ke Yogya naik kereta",
        subtitle = "Bandingkan jadwal dan harga tiket dari Gambir ke Yogyakarta.",
        scene = "kereta_hero",
        kind = "Kereta"
    ),
    HeroSlide(
        badge = "DESTINASI POPULER",
        location = "LABUAN BAJO, NTT",
        title = "Jelajahi laut biru timur",
        subtitle = "Berlayar ke Pulau Padar dan pantai eksotis Taman Nasional Komodo.",
        scene = "laut",
        kind = "Hotel",
        cityId = "lbj"
    ),
    HeroSlide(
        badge = "TERBANG HEMAT",
        location = "PENERBANGAN DOMESTIK & INTERNASIONAL",
        title = "Terbang lebih jauh",
        subtitle = "Pilih Garuda Indonesia, Batik Air, Citilink, Lion Air & Singapore Airlines.",
        scene = "pesawat_hero",
        kind = "Pesawat",
        destCode = "DPS"
    ),
    HeroSlide(
        badge = "WISATA BUDAYA",
        location = "YOGYAKARTA, DIY",
        title = "Hangatnya budaya & kuliner",
        subtitle = "Telusuri megahnya Candi Prambanan hingga suasana malam Malioboro.",
        scene = "candi",
        kind = "Hotel",
        cityId = "yog"
    ),
    HeroSlide(
        badge = "LIBURAN AKHIR PEKAN",
        location = "BANDUNG, JAWA BARAT",
        title = "Kabur sejenak ke udara sejuk",
        subtitle = "Staycation santai dekat Gedung Sate, Lembang, dan Jalan Braga.",
        scene = "gunung",
        kind = "Hotel",
        cityId = "bdg"
    ),
    HeroSlide(
        badge = "STAYCATION KOTA",
        location = "JAKARTA, DKI JAKARTA",
        title = "Nyaman di jantung ibu kota",
        subtitle = "Hotel bintang 5 modern dengan akses cepat ke pusat bisnis & hiburan.",
        scene = "kota",
        kind = "Hotel",
        cityId = "jkt"
    ),
)

internal data class PromoItem(
    val code: String,
    val badge: String,
    val headline: String,
    val subtitle: String,
    val terms: String
)

internal val appPromos = listOf(
    PromoItem(
        code = "LIBURAN10",
        badge = "PROMO 10%",
        headline = "Potongan 10% hingga Rp150.000",
        subtitle = "Masukkan kode saat bayar · Min. transaksi Rp500.000.",
        terms = "Potongan 10% dari subtotal, maksimal Rp150.000, berlaku untuk hotel, pesawat, dan kereta dengan transaksi minimal Rp500.000."
    ),
    PromoItem(
        code = "TERBANG15",
        badge = "FLASH PESAWAT",
        headline = "Diskon 15% hingga Rp200.000",
        subtitle = "Terbang hemat semua maskapai · Min. transaksi Rp800.000.",
        terms = "Potongan 15% hingga Rp200.000 untuk transaksi minimal Rp800.000. Cocok untuk rute populer Jakarta, Bali, dan Labuan Bajo."
    ),
    PromoItem(
        code = "HEMAT50",
        badge = "DISKON LANGSUNG",
        headline = "Potongan langsung Rp50.000",
        subtitle = "Berlaku untuk hotel, pesawat & kereta · Min. Rp400.000.",
        terms = "Potongan langsung sebesar Rp50.000 tanpa ribet untuk transaksi minimal Rp400.000 selama kuota promo tersedia."
    ),
    PromoItem(
        code = "WEEKEND75",
        badge = "AKHIR PEKAN",
        headline = "Hemat Rp75.000 liburan seru",
        subtitle = "Semua pesanan akhir pekan · Min. transaksi Rp600.000.",
        terms = "Nikmati potongan langsung Rp75.000 untuk semua transaksi hotel, pesawat, dan kereta dengan minimal transaksi Rp600.000."
    ),
)

private fun HolidayViewModel.switchKind(q: Search, newKind: String): Search {
    if (q.kind == newKind) return q
    return when (newKind) {
        "Pesawat" -> {
            val airportIds = catalog.airports.map { it.code }.toSet()
            val ori = if (q.origin in airportIds) q.origin else "CGK"
            val dst = if (q.dest in airportIds && q.dest != ori) q.dest else if (ori == "CGK") "DPS" else "CGK"
            q.copy(kind = newKind, origin = ori, dest = dst, hotelId = "")
        }
        "Kereta" -> {
            val stationIds = catalog.stations.map { it.code }.toSet()
            val ori = if (q.origin in stationIds) q.origin else "GMR"
            val dst = if (q.dest in stationIds && q.dest != ori) q.dest else if (ori == "GMR") "YK" else "GMR"
            q.copy(kind = newKind, origin = ori, dest = dst, hotelId = "")
        }
        else -> q.copy(kind = newKind, hotelId = "")
    }
}

// ---------- HL-06 Beranda (LazyColumn + Scoped Recomposition) ----------

private val HomeHeaderBrush get() = Brush.verticalGradient(listOf(HolidayColors.Brand, Color(0xFF228BC6)))

@Composable
internal fun HomeScreen(vm: HolidayViewModel, nav: NavController, isActive: Boolean = true) {
    LightStatusIcons()
    val name = vm.profile?.name?.substringBefore(' ')?.ifBlank { null } ?: "Pengguna"
    val navInset = LocalNavInset.current
    val recent = vm.recentCache.firstOrNull()
    val hotelRows = remember(vm.catalog) { vm.popularHotels().chunked(2) }
    val cityRows = remember(vm.catalog) { vm.catalog.popularCities.take(6).chunked(2) }

    val listState = rememberLazyListState()
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().background(HolidayColors.Background),
            contentPadding = PaddingValues(bottom = Space.Xxl + navInset + 16.dp)
        ) {
            item(key = "header") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(HomeHeaderBrush)
                        .statusBarsPadding()
                        .padding(horizontal = Space.Page)
                        .padding(top = Space.Lg, bottom = 30.dp),
                    verticalArrangement = Arrangement.spacedBy(Space.Md)
                ) {
                    BrandMark(
                        Modifier.align(Alignment.CenterHorizontally),
                        inverse = true,
                        animated = true,
                        active = isActive,
                        repeatIntervalMs = 5200L
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Halo, $name!", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            if (vm.profile?.isAdmin == true) {
                                Text(
                                    vm.profile?.roleLabel?.uppercase() ?: "SUPER ADMIN",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier
                                        .clip(Radius.Pill)
                                        .background(HolidayColors.Promo)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        CircleIconButton(Icons.Outlined.Notifications, "Notifikasi", {
                            if (vm.signedIn) nav.navigate(Route.Notifications) else nav.needLogin(vm, Route.Notifications)
                        }, inverse = true)
                        ProfileAvatar(
                            name = vm.profile?.name,
                            avatarPath = vm.profile?.avatar,
                            size = 46.dp,
                            inverse = true,
                            onClick = { nav.openTab(vm, Tab.Account) },
                            contentDescriptionLabel = "Akun"
                        )
                    }
                }
            }

            item(key = "hero") {
                Box(Modifier.offset(y = (-14).dp).padding(horizontal = Space.Page)) {
                    HeroRecommendationCarousel(vm, isActive && !listState.isScrollInProgress) { slide ->
                        val current = vm.search
                        val updated = when (slide.kind) {
                            "Pesawat" -> vm.switchKind(current, "Pesawat").copy(origin = "CGK", dest = slide.destCode ?: "DPS")
                            "Kereta" -> vm.switchKind(current, "Kereta").copy(origin = "GMR", dest = "YK")
                            else -> current.copy(kind = "Hotel", city = slide.cityId ?: current.city, hotelId = "")
                        }
                        vm.commitSearch(updated)
                        nav.navigate(Route.Results)
                    }
                }
            }

            item(key = "searchBar") {
                Row(
                    Modifier
                        .padding(horizontal = Space.Page)
                        .padding(bottom = Space.Lg)
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(Radius.Pill)
                        .background(HolidayColors.Surface)
                        .border(1.dp, HolidayColors.OutlineSoft, Radius.Pill)
                        .clickable(role = Role.Button, onClickLabel = "Buka pencarian") { nav.openTab(vm, Tab.Explore) }
                        .padding(horizontal = Space.Lg, vertical = Space.Md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Space.Md)
                ) {
                    Icon(Icons.Outlined.Search, null, tint = HolidayColors.Brand)
                    Text("Cari kota / hotel / maskapai / stasiun", style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted)
                }
            }

            item(key = "searchSection") {
                HomeSearchSection(vm, nav)
            }

            item(key = "package") {
                Box(Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Lg)) {
                    InfoCard("Paket liburan", "Hotel, pesawat, dan kereta dalam satu pesanan", onClick = { nav.navigate(Route.Packages) })
                }
            }

            if (recent != null) {
                item(key = "recent") {
                    Column(
                        Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Lg),
                        verticalArrangement = Arrangement.spacedBy(Space.Md)
                    ) {
                        SectionTitle("Lanjutkan pencarian")
                        HolidayCard(onClick = { vm.commitSearch(recent); nav.navigate(Route.Results) }, padding = Space.Md) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Md)) {
                                Box(Modifier.size(40.dp).clip(Radius.Md).background(HolidayColors.Mist), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.History, null, tint = HolidayColors.Brand)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text("${recent.kind} di ${vm.place(recent)}", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
                                    Text(vm.summary(recent).substringAfter(" · "), style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "promo") {
                Column(
                    Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Lg),
                    verticalArrangement = Arrangement.spacedBy(Space.Md)
                ) {
                    SectionTitle("Promo spesial untukmu")
                    PromoCarousel(vm, isActive && !listState.isScrollInProgress)
                }
            }

            item(key = "hotelsTitle") {
                Box(Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Md)) {
                    SectionTitle("Hotel populer", action = "Lihat semua", onAction = {
                        vm.commitSearch(vm.search.copy(kind = "Hotel", hotelId = "")); nav.navigate(Route.Results)
                    })
                }
            }

            itemsIndexed(hotelRows, key = { i, _ -> "hotelRow-$i" }) { _, pair ->
                Row(
                    Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Md),
                    horizontalArrangement = Arrangement.spacedBy(Space.Md)
                ) {
                    pair.forEach { h -> HotelTile(vm, h, Modifier.weight(1f)) { nav.navigate(Route.hotel(h.code)) } }
                    if (pair.size == 1) Box(Modifier.weight(1f))
                }
            }

            item(key = "citiesTitle") {
                Box(Modifier.padding(horizontal = Space.Page).padding(top = Space.Xs, bottom = Space.Md)) {
                    SectionTitle("Destinasi populer")
                }
            }

            itemsIndexed(cityRows, key = { i, _ -> "cityRow-$i" }) { _, pair ->
                Row(
                    Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Md),
                    horizontalArrangement = Arrangement.spacedBy(Space.Md)
                ) {
                    pair.forEach { c ->
                        CityTile(vm, c, Modifier.weight(1f)) {
                            vm.commitSearch(vm.search.copy(kind = "Hotel", city = c.code, hotelId = "")); nav.navigate(Route.Results)
                        }
                    }
                    if (pair.size == 1) Box(Modifier.weight(1f))
                }
            }
        }
        StatusBarStrip()
    }
}

/** Scope recomposition terpisah agar perubahan filter pencarian tidak me-recompose seluruh Beranda. */
@Composable
private fun HomeSearchSection(vm: HolidayViewModel, nav: NavController) {
    val q = vm.search
    Column(
        Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Lg),
        verticalArrangement = Arrangement.spacedBy(Space.Lg)
    ) {
        PillTabs(listOf("Hotel", "Pesawat", "Kereta"), q.kind, { vm.search = vm.switchKind(q, it) })
        HolidayCard(padding = Space.Lg) {
            Column(verticalArrangement = Arrangement.spacedBy(Space.Md)) {
                SearchFields(vm, nav)
                SearchButton(vm, nav)
            }
        }
    }
}

/** Slideshow rekomendasi liburan otomatis setiap 4 detik di bagian atas Beranda. */
@Composable
private fun HeroRecommendationCarousel(
    vm: HolidayViewModel,
    isActive: Boolean,
    onSlideClick: (HeroSlide) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { heroSlides.size })
    val reduceMotion = LocalReduceMotion.current

    LaunchedEffect(pagerState, reduceMotion, isActive) {
        if (reduceMotion || !isActive) return@LaunchedEffect
        while (true) {
            delay(4000L)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % heroSlides.size
                pagerState.animateScrollToPage(
                    page = next,
                    animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(Space.Sm)) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = Space.Md,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val slide = heroSlides[page]
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(194.dp)
                    .clip(Radius.Xl)
                    .background(HolidayColors.DeepFill)
                    .clickable(role = Role.Button, onClickLabel = "Buka rekomendasi ${slide.location}") {
                        onSlideClick(slide)
                    }
            ) {
                Photo(vm.catalog.picture(slide.scene), slide.title, Modifier.fillMaxSize())
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0xFF0A2540).copy(alpha = 0.20f),
                                0.45f to Color(0xFF0A2540).copy(alpha = 0.50f),
                                1.0f to Color(0xFF09223B).copy(alpha = 0.88f)
                            )
                        )
                )
                // Lencana atas rekomendasi
                Row(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(Space.Lg),
                    horizontalArrangement = Arrangement.spacedBy(Space.Xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isFlightPromo = slide.kind == "Pesawat"
                    Text(
                        text = slide.badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier
                            .clip(Radius.Pill)
                            .background(if (isFlightPromo) HolidayColors.Promo else HolidayColors.Brand.copy(alpha = 0.88f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = Space.Xl, end = Space.Xl, bottom = Space.Lg),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        slide.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFBAE6FD)
                    )
                    var slideFlip by remember { mutableIntStateOf(if (page == 0) 1 else 0) }
                    LaunchedEffect(pagerState.currentPage) {
                        if (pagerState.currentPage == page) slideFlip++
                    }
                    WordFlipText(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        triggerKey = slideFlip
                    )
                    Text(
                        slide.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.94f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Indikator titik slideshow animasi
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(heroSlides.size) { index ->
                val active = pagerState.currentPage == index
                val width by animateDpAsState(if (active) 22.dp else 7.dp, tween(280), label = "dotHero")
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .height(7.dp)
                        .width(width)
                        .clip(Radius.Pill)
                        .background(if (active) HolidayColors.Brand else HolidayColors.OutlineSoft)
                )
            }
        }
    }
}

/** Slideshow kode promo otomatis setiap 4,5 detik dengan tema Merah Scarlet sesuai referensi. */
@Composable
private fun PromoCarousel(vm: HolidayViewModel, isActive: Boolean) {
    val owner = vm.owner
    val left by produceState(emptyMap<String, Int>(), owner, vm.revision) {
        value = withContext(Dispatchers.IO) { vm.promoLeft() }
    }
    val context = LocalContext.current
    val notice = rememberNotice()
    val prefs = remember(context) {
        context.getSharedPreferences("saved_promos", android.content.Context.MODE_PRIVATE)
    }
    val key = owner?.let { "account:$it" } ?: "guest"
    var savedCodes by remember(key, prefs) {
        mutableStateOf(prefs.getStringSet(key, emptySet()).orEmpty().toSet())
    }
    val allSaved = appPromos.all { it.code in savedCodes }
    var showSaved by remember(key) { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { appPromos.size })
    val reduceMotion = LocalReduceMotion.current
    var openedPromo by remember { mutableStateOf<PromoItem?>(null) }

    LaunchedEffect(pagerState, reduceMotion, isActive) {
        if (reduceMotion || !isActive) return@LaunchedEffect
        while (true) {
            delay(4500L)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % appPromos.size
                pagerState.animateScrollToPage(
                    page = next,
                    animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    fun copyCode(code: String) {
        if (left[code] == 0) { notice("Kode $code sudah habis kamu pakai."); return }
        context.getSystemService(ClipboardManager::class.java)
            .setPrimaryClip(ClipData.newPlainText("Kode promo", code))
        notice("Kode $code disalin! Tempel saat pembayaran.")
    }

    Column(verticalArrangement = Arrangement.spacedBy(Space.Sm)) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = Space.Md,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val promo = appPromos[page]
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(Radius.Xl)
                    .background(
                        Brush.horizontalGradient(
                            listOf(HolidayColors.PromoSoft, if (HolidayColors.dark) HolidayColors.Surface else Color(0xFFFFF5F5))
                        )
                    )
                    .border(1.dp, HolidayColors.Promo.copy(alpha = 0.28f), Radius.Xl)
                    .clickable(role = Role.Button, onClickLabel = "Lihat syarat promo ${promo.code}") {
                        openedPromo = promo
                    }
                    .padding(Space.Lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.Md)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.Xs)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Tag(promo.badge, Tone.PromoSolid)
                        Tag(promo.code, Tone.Promo)
                    }
                    Text(
                        promo.headline,
                        style = MaterialTheme.typography.titleMedium,
                        color = HolidayColors.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        promo.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = HolidayColors.InkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    left[promo.code]?.let {
                        Text(
                            if (it > 0) "Sisa $it dari $PROMO_LIMIT kali pakai" else "Kuota habis",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (it > 0) HolidayColors.PromoText else HolidayColors.InkMuted
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(HolidayColors.Promo),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.LocalOffer, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Row(
                        Modifier
                            .clip(Radius.Pill)
                            .background(HolidayColors.Surface)
                            .border(1.dp, HolidayColors.Promo.copy(alpha = 0.35f), Radius.Pill)
                            .clickable(role = Role.Button, onClickLabel = "Salin kode ${promo.code}") {
                                copyCode(promo.code)
                            }
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Outlined.ContentCopy, null, tint = HolidayColors.Promo, modifier = Modifier.size(12.dp))
                        Text("Salin", style = MaterialTheme.typography.labelSmall, color = HolidayColors.PromoText)
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(appPromos.size) { index ->
                val active = pagerState.currentPage == index
                val width by animateDpAsState(if (active) 20.dp else 6.dp, tween(280), label = "dotPromo")
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(width)
                        .clip(Radius.Pill)
                        .background(if (active) HolidayColors.Promo else HolidayColors.Promo.copy(alpha = 0.25f))
                )
            }
        }
        TextButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (allSaved) {
                    showSaved = true
                } else {
                    savedCodes = savedCodes + appPromos.map { it.code }
                    prefs.edit().putStringSet(key, savedCodes).apply()
                    notice("Semua promo tersimpan di perangkat ini.")
                }
            }
        ) {
            Text(
                if (allSaved) "Lihat promo tersimpan (${appPromos.size})" else "Simpan semua promo",
                color = HolidayColors.PromoText
            )
        }
    }

    if (showSaved) {
        AlertDialog(
            onDismissRequest = { showSaved = false },
            title = { Text("Promo tersimpan") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    appPromos.filter { it.code in savedCodes }.forEach { promo ->
                        TextButton(onClick = { copyCode(promo.code); showSaved = false }) {
                            Text("Salin ${promo.code}", color = HolidayColors.PromoText)
                        }
                        Text(promo.terms, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSaved = false }) { Text("Tutup") }
            }
        )
    }

    openedPromo?.let { p ->
        AlertDialog(
            onDismissRequest = { openedPromo = null },
            confirmButton = {
                TextButton(onClick = { copyCode(p.code); openedPromo = null }) {
                    Text("Salin kode", color = HolidayColors.PromoText)
                }
            },
            dismissButton = {
                TextButton(onClick = { openedPromo = null }) {
                    Text("Tutup", color = HolidayColors.InkMuted)
                }
            },
            title = { Text("Promo ${p.code}", style = MaterialTheme.typography.titleLarge) },
            text = { Text("${p.terms} Maksimal $PROMO_LIMIT kali per akun.", style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted) },
            containerColor = HolidayColors.Surface
        )
    }
}

@Composable
internal fun HotelTile(vm: HolidayViewModel, h: JSONObject, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val startDate by remember { derivedStateOf { vm.search.start } }
    val nightPrice = remember(h.code, startDate) { hotelNightPrice(h, startDate) }
    Column(
        modifier
            .reveal()
            .pressable(onClick = onClick)
            .clip(Radius.Xl)
            .background(HolidayColors.Surface)
            .border(1.dp, HolidayColors.OutlineSoft.copy(alpha = .6f), Radius.Xl)
    ) {
        Box(Modifier.fillMaxWidth().height(112.dp)) {
            Photo(vm.catalog.cover(h), null, Modifier.fillMaxSize())
            ScoreBadge(score(h.getDouble("sk")), Modifier.align(Alignment.TopEnd).padding(Space.Sm))
        }
        Column(Modifier.padding(Space.Md), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(h.displayName, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "${h.getString("area")}, ${vm.catalog.city(h.getString("k")).displayName}",
                style = MaterialTheme.typography.bodySmall,
                color = HolidayColors.InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text("Mulai ${money(nightPrice)}/malam", style = MaterialTheme.typography.labelMedium, color = HolidayColors.Deep)
            Text("Termasuk pajak", style = MaterialTheme.typography.bodySmall, color = HolidayColors.Success)
        }
    }
}

@Composable
private fun CityTile(vm: HolidayViewModel, c: JSONObject, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.reveal().pressable(onClick = onClick).height(112.dp).clip(Radius.Xl).background(HolidayColors.DeepFill)) {
        Photo(vm.catalog.picture(c.getString("s")), null, Modifier.fillMaxSize())
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(.35f to Color.Transparent, .62f to Color(0xFF0A2540).copy(alpha = .45f), 1f to Color(0xFF0A2540).copy(alpha = .85f)))
        )
        Column(Modifier.align(Alignment.BottomStart).padding(Space.Md)) {
            Text(c.displayName, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text("${vm.hotelsIn(c.code)} penginapan", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .9f))
        }
    }
}

// ---------- HL-07 Pencarian, Variasi 1 pesawat, Variasi 2 kereta ----------

@Composable
internal fun ExploreScreen(vm: HolidayViewModel, nav: NavController) {
    val q = vm.search
    val title = when (q.kind) { "Pesawat" -> "Cari pesawat"; "Kereta" -> "Cari kereta"; else -> "Pencarian" }
    Page(title = title, gap = Space.Lg) {
        PillTabs(listOf("Hotel", "Pesawat", "Kereta"), q.kind, { vm.search = vm.switchKind(q, it) })
        if (q.hotel) SectionTitle("Tujuan", style = MaterialTheme.typography.titleMedium)
        SearchFields(vm, nav)
        val recent = vm.recentSearches()
        if (recent.isNotEmpty()) {
            SectionTitle("Pencarian terakhir", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                recent.forEach { r ->
                    Box(
                        Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(Radius.Pill)
                            .background(HolidayColors.Surface)
                            .border(1.dp, HolidayColors.OutlineSoft, Radius.Pill)
                            .clickable(role = Role.Button) { vm.search = r }
                            .padding(horizontal = Space.Md, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            vm.place(r),
                            style = MaterialTheme.typography.labelMedium,
                            color = HolidayColors.Deep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                repeat(3 - recent.size) { Box(Modifier.weight(1f)) }
            }
        }
        SearchButton(vm, nav)
    }
}

@Composable
private fun SearchButton(vm: HolidayViewModel, nav: NavController) {
    val notice = rememberNotice()
    val q = vm.search
    HolidayButton("Cari ${q.kind}", {
        if (!q.hotel && q.origin == q.dest) notice("Asal dan tujuan sama. Pilih tujuan lain.")
        else { vm.nearbyNote = null; vm.commitSearch(q.copy(hotelId = "")); nav.navigate(Route.Results) }
    })
}

private enum class Picker { City, Origin, Dest, Guests }

/** Kolom pencarian sesuai jenis: hotel, pesawat, atau kereta. Kotak asal & tujuan disatukan agar lebih rapi. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchFields(vm: HolidayViewModel, nav: NavController) {
    val q = vm.search
    var picker by remember { mutableStateOf<Picker?>(null) }
    val points = when (q.kind) { "Pesawat" -> vm.catalog.airports; "Kereta" -> vm.catalog.stations; else -> emptyList() }
    fun pointName(id: String) = points.firstOrNull { it.code == id }?.let { "${it.displayName} ($id)" } ?: id
    Column(verticalArrangement = Arrangement.spacedBy(Space.Sm)) {
        if (q.hotel) {
            SelectField("Tujuan", vm.catalog.city(q.city).displayName, { picker = Picker.City })
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Sm)) {
                SelectField("Check-in", shortDate(q.start), { nav.navigate(Route.Calendar) }, Modifier.weight(1f))
                SelectField("Check-out", shortDate(q.end), { nav.navigate(Route.Calendar) }, Modifier.weight(1f))
            }
            SelectField(null, "${q.adults + q.children} tamu · ${q.rooms} kamar", { picker = Picker.Guests }, icon = Icons.Outlined.ExpandMore)
        } else {
            PillTabs(
                listOf("Sekali jalan", "Pulang-pergi"),
                if (q.roundTrip) "Pulang-pergi" else "Sekali jalan",
                { vm.search = q.copy(roundTrip = it == "Pulang-pergi", end = maxOf(q.end, q.start.plusDays(1))) }
            )
            // Kotak tunggal Asal & Tujuan (bersih seperti KAI Access)
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(Radius.Md)
                    .background(HolidayColors.Surface)
                    .border(1.dp, HolidayColors.OutlineSoft, Radius.Md)
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button, onClickLabel = "Ubah asal") { picker = Picker.Origin }
                            .padding(start = Space.Lg, end = 64.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Space.Md)
                    ) {
                        Icon(
                            if (q.kind == "Kereta") Icons.Outlined.Train else Icons.Outlined.FlightTakeoff,
                            contentDescription = null,
                            tint = HolidayColors.BrandText,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                if (q.kind == "Kereta") "Stasiun asal" else "Asal",
                                style = MaterialTheme.typography.labelSmall,
                                color = HolidayColors.InkMuted
                            )
                            Text(
                                pointName(q.origin),
                                style = MaterialTheme.typography.titleMedium,
                                color = HolidayColors.Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(start = 50.dp, end = 64.dp),
                        thickness = 1.dp,
                        color = HolidayColors.OutlineSoft.copy(alpha = 0.75f)
                    )

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button, onClickLabel = "Ubah tujuan") { picker = Picker.Dest }
                            .padding(start = Space.Lg, end = 64.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Space.Md)
                    ) {
                        Icon(
                            if (q.kind == "Kereta") Icons.Outlined.DirectionsRailway else Icons.Outlined.FlightLand,
                            contentDescription = null,
                            tint = HolidayColors.Deep,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                if (q.kind == "Kereta") "Stasiun tujuan" else "Tujuan",
                                style = MaterialTheme.typography.labelSmall,
                                color = HolidayColors.InkMuted
                            )
                            Text(
                                pointName(q.dest),
                                style = MaterialTheme.typography.titleMedium,
                                color = HolidayColors.Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(HolidayColors.Mist.copy(alpha = 0.7f))
                        .border(1.dp, HolidayColors.Brand.copy(alpha = 0.25f), CircleShape)
                        .pressable(onClickLabel = "Tukar asal dan tujuan") {
                            vm.search = q.copy(origin = q.dest, dest = q.origin)
                        }
                        .semantics { contentDescription = "Tukar asal dan tujuan" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.SwapVert,
                        contentDescription = null,
                        tint = HolidayColors.BrandText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Tanggal berangkat / pulang-pergi dengan ikon rapi
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .clip(Radius.Md)
                    .background(HolidayColors.Surface)
                    .border(1.dp, HolidayColors.OutlineSoft, Radius.Md)
                    .pressable(onClickLabel = "Pilih tanggal") { nav.navigate(Route.Calendar) }
                    .padding(horizontal = Space.Lg, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.Md)
            ) {
                Icon(Icons.Outlined.CalendarMonth, null, tint = HolidayColors.BrandText, modifier = Modifier.size(22.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        if (q.roundTrip) "Tanggal berangkat – pulang" else "Tanggal berangkat",
                        style = MaterialTheme.typography.labelSmall,
                        color = HolidayColors.InkMuted
                    )
                    Text(
                        if (q.roundTrip) dateRange(q.start, q.end) else dateRange(q.start, q.start),
                        style = MaterialTheme.typography.titleMedium,
                        color = HolidayColors.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Outlined.ExpandMore, null, tint = HolidayColors.InkMuted, modifier = Modifier.size(20.dp))
            }

            val people = buildList {
                add("${q.adults} dewasa")
                if (q.children > 0) add("${q.children} anak")
                if (q.kind == "Kereta" || q.babies > 0) add("${q.babies} bayi")
                if (q.kind == "Pesawat") add(if (q.cabin == "Semua kelas") "Semua kelas" else q.cabin)
            }.joinToString(" · ")
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .clip(Radius.Md)
                    .background(HolidayColors.Surface)
                    .border(1.dp, HolidayColors.OutlineSoft, Radius.Md)
                    .pressable(onClickLabel = "Pilih penumpang") { picker = Picker.Guests }
                    .padding(horizontal = Space.Lg, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.Md)
            ) {
                Icon(Icons.Outlined.PeopleOutline, null, tint = HolidayColors.BrandText, modifier = Modifier.size(22.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        if (q.kind == "Pesawat") "Penumpang dan kelas" else "Penumpang",
                        style = MaterialTheme.typography.labelSmall,
                        color = HolidayColors.InkMuted
                    )
                    Text(
                        people,
                        style = MaterialTheme.typography.titleMedium,
                        color = HolidayColors.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Outlined.ExpandMore, null, tint = HolidayColors.InkMuted, modifier = Modifier.size(20.dp))
            }
        }
    }
    val choice = picker ?: return
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = { picker = null }, sheetState = sheet, containerColor = HolidayColors.Surface) {
        Column(
            Modifier.padding(horizontal = Space.Page).padding(bottom = Space.Xxl).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(Space.Sm)
        ) {
            when (choice) {
                Picker.City -> {
                    SectionTitle("Pilih kota", style = MaterialTheme.typography.titleLarge)
                    vm.catalog.cities.forEach { c ->
                        OptionRow(c.displayName, "${c.getString("p")} · ${vm.hotelsIn(c.code)} penginapan", c.code == q.city) {
                            vm.search = q.copy(city = c.code, hotelId = ""); picker = null
                        }
                    }
                }
                Picker.Origin, Picker.Dest -> {
                    SectionTitle(if (choice == Picker.Origin) "Pilih asal" else "Pilih tujuan", style = MaterialTheme.typography.titleLarge)
                    points.forEach { p ->
                        val selected = p.code == if (choice == Picker.Origin) q.origin else q.dest
                        OptionRow("${p.displayName} (${p.code})", p.getString("b"), selected) {
                            vm.search = if (choice == Picker.Origin) q.copy(origin = p.code) else q.copy(dest = p.code); picker = null
                        }
                    }
                }
                Picker.Guests -> GuestsSheet(q, { vm.search = it }) { picker = null }
            }
        }
    }
}

@Composable
private fun OptionRow(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(Radius.Md)
            .background(if (selected) HolidayColors.Mist else Color.Transparent)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = Space.Md, vertical = Space.Sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        }
        if (selected) Tag("Dipilih", Tone.Brand)
    }
}

@Composable
private fun GuestsSheet(q: Search, onChange: (Search) -> Unit, onDone: () -> Unit) {
    SectionTitle(if (q.hotel) "Tamu dan kamar" else "Penumpang", style = MaterialTheme.typography.titleLarge)
    Stepper("Dewasa", "Usia 12 tahun ke atas", q.adults, 1, if (q.hotel) 8 else 7) {
        onChange(q.copy(adults = it, babies = minOf(q.babies, it), rooms = minOf(q.rooms, it)))
    }
    if (q.kind != "Kereta") Stepper("Anak", "Usia 2–11 tahun", q.children, 0, if (q.hotel) 4 else 6) { onChange(q.copy(children = it)) }
    if (!q.hotel) Stepper("Bayi", "Di bawah 2 tahun, satu per dewasa", q.babies, 0, q.adults) { onChange(q.copy(babies = it)) }
    if (q.hotel) Stepper("Kamar", "Maksimal satu kamar per dewasa", q.rooms, 1, minOf(4, q.adults)) { onChange(q.copy(rooms = it)) }
    if (q.kind == "Pesawat") {
        Text("Kelas kabin", style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
        PillTabs(listOf("Semua kelas", "Ekonomi", "Bisnis"), q.cabin, { onChange(q.copy(cabin = it)) })
    }
    HolidayButton("Simpan", onDone, Modifier.fillMaxWidth().padding(top = Space.Md))
}

@Composable
internal fun Stepper(label: String, hint: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = HolidayColors.Ink)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = HolidayColors.InkMuted)
        }
        CircleIconButton(Icons.Outlined.Remove, "Kurangi $label", { if (value > min) onChange(value - 1) })
        Text(
            value.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = HolidayColors.Ink,
            modifier = Modifier.padding(horizontal = Space.Lg).semantics { contentDescription = "$label $value" }
        )
        CircleIconButton(Icons.Outlined.Add, "Tambah $label", { if (value < max) onChange(value + 1) })
    }
    HorizontalDivider(color = HolidayColors.OutlineSoft.copy(alpha = .5f))
}
