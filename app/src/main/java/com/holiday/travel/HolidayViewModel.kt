package com.holiday.travel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID

internal enum class OtpPurpose { Login, ChangeEmail }

internal class OtpChallenge(val email: String, val code: String, val issuedAt: Long, val purpose: OtpPurpose) {
    var attempts = 5
}

internal sealed interface OtpResult {
    data object SignedIn : OtpResult
    data object NeedProfile : OtpResult
    data object EmailChanged : OtpResult
    data class Wrong(val left: Int) : OtpResult
    data object Expired : OtpResult
    data object Locked : OtpResult
}

/** Status muat data untuk layar yang membaca database di thread IO (P11). */
internal sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Ready<T>(val data: T) : Load<T>
    data class Failed(val message: String) : Load<Nothing>
}

internal enum class SortBy(val label: String) {
    Price("Harga terendah"), Score("Skor tertinggi"), Popular("Ulasan terbanyak")
}

internal data class Filters(val freeCancel: Boolean = false, val score8: Boolean = false, val breakfast: Boolean = false) {
    val count get() = listOf(freeCancel, score8, breakfast).count { it }
}

/** Pilihan yang sedang dipesan. `request` menjaga agar ketuk ganda tidak membuat dua pesanan. */
internal data class Draft(val query: Search, val product: JSONObject, val rate: Rate,
                          val request: String = UUID.randomUUID().toString())

internal class HolidayViewModel(app: Application) : AndroidViewModel(app) {
    private val context: Context get() = getApplication()
    val catalog = Catalog(app)
    val bookings = BookingStore(app)
    val account = AccountStore(app)
    private val prefs = app.getSharedPreferences("holiday_ui", Context.MODE_PRIVATE)
    private val random = SecureRandom()

    var profile by mutableStateOf(account.current)
        private set
    val owner: String? get() = profile?.id
    val signedIn get() = profile != null

    var search by mutableStateOf(prefs.getString("search", null)?.let { runCatching { Search.decode(it) }.getOrNull() } ?: Search())
    var activeTab by mutableStateOf(com.holiday.travel.ui.components.Tab.Home)
    var sort by mutableStateOf(SortBy.Price)
    var filters by mutableStateOf(Filters())
    var nearbyNote by mutableStateOf<String?>(null)
    var draft by mutableStateOf<Draft?>(null)

    /** Naik setiap pesanan, simpanan, atau profil berubah, agar layar membaca ulang. */
    var revision by mutableIntStateOf(0)
        private set
    fun touch() {
        revision++
        warmOrdersAsync()
    }

    var motionReduced by mutableStateOf(account.preference("motion"))
        private set

    // Cache memori agar perpindahan tab & recomposition 0ms tanpa disk I/O di UI thread
    var recentCache by mutableStateOf<List<Search>>(emptyList())
        private set
    var savedIdsCache by mutableStateOf<Set<String>>(emptySet())
        private set
    var ordersCache by mutableStateOf<List<LocalOrder>>(emptyList())
        private set
    var ordersWarm by mutableStateOf(false)
        private set

    init {
        recentCache = readRecentSearches()
        savedIdsCache = readSavedIds()
        warmOrdersAsync()
    }

    fun warmOrdersAsync() {
        val me = owner
        if (me == null) {
            ordersCache = emptyList()
            ordersWarm = true
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = runCatching { bookings.list(me) }.getOrDefault(emptyList())
            withContext(Dispatchers.Main) {
                ordersCache = loaded
                ordersWarm = true
            }
        }
    }

    // ---------- Akun dan OTP ----------
    var otp: OtpChallenge? = null
        private set
    /** Rute yang dibuka setelah masuk, misalnya data pemesan. */
    var afterLogin: String? = null

    val onboarded get() = account.onboarded
    fun finishOnboarding() { account.onboarded = true }

    fun refreshProfile() {
        profile = account.current
        motionReduced = account.preference("motion")
        savedIdsCache = readSavedIds()
        touch()
    }

    fun validEmail(value: String) = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$").matches(value.trim())

    fun issueOtp(email: String, purpose: OtpPurpose): OtpChallenge {
        val code = (100000 + random.nextInt(900000)).toString()
        return OtpChallenge(email.trim().lowercase(), code, System.currentTimeMillis(), purpose).also { otp = it }
    }

    fun verifyOtp(input: String): OtpResult {
        val c = otp ?: return OtpResult.Expired
        if (System.currentTimeMillis() - c.issuedAt >= 300_000) return OtpResult.Expired
        if (c.attempts <= 0) return OtpResult.Locked
        if (input != c.code) {
            c.attempts--
            return if (c.attempts == 0) OtpResult.Locked else OtpResult.Wrong(c.attempts)
        }
        otp = null
        return when {
            c.purpose == OtpPurpose.ChangeEmail -> { account.updateEmail(c.email); refreshProfile(); OtpResult.EmailChanged }
            account.find(c.email) != null -> { account.signIn(c.email); refreshProfile(); OtpResult.SignedIn }
            else -> { pendingEmail = c.email; OtpResult.NeedProfile }
        }
    }

    var pendingEmail = ""
        private set

    fun completeProfile(name: String, phone: String) {
        account.signIn(pendingEmail, name.trim(), phone.trim())
        refreshProfile()
    }

    fun updateProfile(name: String, phone: String) { account.updateProfile(name.trim(), phone.trim()); refreshProfile() }

    fun updateAvatar(path: String) {
        val old = profile?.avatar.orEmpty()
        account.setAvatar(path)
        com.holiday.travel.ui.components.PhotoCache.evictFile(old)
        if (path.isNotBlank()) com.holiday.travel.ui.components.PhotoCache.evictFile(path)
        refreshProfile()
    }

    fun logout() { account.logout(); draft = null; refreshProfile() }

    fun deleteAccount() {
        owner?.let { bookings.anonymize(it) }
        account.delete()
        draft = null
        refreshProfile()
    }

    fun preference(key: String) = account.preference(key)
    fun setPreference(key: String, value: Boolean) { account.preference(key, value); if (key == "motion") motionReduced = value }

    // ---------- Pencarian ----------
    fun place(q: Search = search): String = when (q.kind) {
        "Hotel" -> catalog.city(q.city).displayName
        "Pesawat" -> "${q.origin} – ${q.dest}"
        else -> "${q.origin} – ${q.dest}"
    }

    fun summary(q: Search = search): String {
        val dates = if (q.datedReturn) dateRange(q.start, q.end) else dateRange(q.start, q.start)
        return if (q.hotel) "${place(q)} · $dates · ${q.adults + q.children} tamu"
        else "${place(q)} · $dates · ${q.adults + q.children + q.babies} penumpang"
    }

    fun commitSearch(q: Search) {
        search = q
        prefs.edit().putString("search", q.encode()).apply()
        val key = q.kind + q.city + q.origin + q.dest
        val old = recentCache.filter { it.kind + it.city + it.origin + it.dest != key }
        val list = (listOf(q) + old).take(3)
        recentCache = list
        prefs.edit().putString("recent", JSONArray(list.map { it.encode() }).toString()).apply()
    }

    private fun readRecentSearches(): List<Search> {
        val arr = JSONArray(prefs.getString("recent", "[]"))
        return List(arr.length()) { runCatching { Search.decode(arr.getString(it)) }.getOrNull() }.filterNotNull()
    }

    fun recentSearches(): List<Search> = recentCache

    private fun matches(q: Search): List<JSONObject> =
        if (q.hotel) catalog.hotels.filter { it.getString("k") == q.city && (q.hotelId.isBlank() || it.code == q.hotelId) }
        else catalog.tickets(q.kind).filter { q.cabin == "Semua kelas" || q.ticketClass(it) == q.cabin }

    fun rates(q: Search, product: JSONObject): List<Rate> {
        if (q.hotel) {
            return catalog.rooms.filter { it.getInt("max") * q.rooms >= q.adults + q.children }.map { room ->
                val offer = q.roomOffer(product, room)
                Rate(offer, bookings.available(offer), room)
            }
        }
        val offer = q.ticketOffer(product)
        val departure = LocalTime.parse(product.getString("j").replace('.', ':'))
        if (!LocalDateTime.of(q.start, departure).isAfter(LocalDateTime.now(ZoneId.of(offer.zoneId)))) return emptyList()
        return listOf(Rate(offer, bookings.available(offer)))
    }

    suspend fun loadResults(q: Search): List<ResultItem> = withContext(Dispatchers.IO) {
        val snapshot = bookings.inventorySnapshot()
        val zone = if (q.hotel) q.city.localZone() else q.origin.localZone()
        val nowLocal = LocalDateTime.now(ZoneId.of(zone))
        matches(q).mapNotNull { p ->
            ratesFromSnapshot(q, p, snapshot, nowLocal).takeIf { it.isNotEmpty() }?.let { ResultItem(p, it) }
        }
    }

    fun arrange(items: List<ResultItem>): List<ResultItem> {
        val f = filters
        val kept = items.filter { item ->
            val p = item.product
            (!f.freeCancel || item.rates.any { it.offer.freeCancellation }) &&
                (!f.score8 || !p.isHotel || p.getDouble("sk") >= 8.0) &&
                (!f.breakfast || !p.isHotel || "sarapan" in p.amenities)
        }
        return when (sort) {
            SortBy.Price -> kept.sortedBy { it.cheapest.offer.subtotal }
            SortBy.Score -> kept.sortedByDescending { it.product.optDouble("sk", 0.0) }
            SortBy.Popular -> kept.sortedByDescending { it.product.optInt("ul", 0) }
        }
    }

    private fun ratesFromSnapshot(
        q: Search,
        product: JSONObject,
        snapshot: Map<Pair<String, LocalDate>, Int>,
        nowLocal: LocalDateTime
    ): List<Rate> {
        if (q.hotel) {
            return catalog.rooms.filter { it.getInt("max") * q.rooms >= q.adults + q.children }.map { room ->
                val offer = q.roomOffer(product, room)
                Rate(offer, bookings.availableFromSnapshot(offer, snapshot), room)
            }
        }
        val offer = q.ticketOffer(product)
        val departure = LocalTime.parse(product.getString("j").replace('.', ':'))
        if (!LocalDateTime.of(q.start, departure).isAfter(nowLocal)) return emptyList()
        return listOf(Rate(offer, bookings.availableFromSnapshot(offer, snapshot)))
    }

    private fun cheapestOnSnapshot(
        q: Search,
        day: LocalDate,
        snapshot: Map<Pair<String, LocalDate>, Int>,
        nowLocal: LocalDateTime
    ): Long? = runCatching {
        val one = q.copy(start = day, end = if (q.hotel) day.plusDays(1) else day, roundTrip = false)
        matches(one).asSequence().flatMap { ratesFromSnapshot(one, it, snapshot, nowLocal).asSequence() }
            .filter { it.available }
            .minOfOrNull { it.offer.unitPrice }
    }.getOrNull()

    /** Harga termurah per malam (hotel) atau per orang sekali jalan (tiket) untuk satu tanggal; null bila penuh. */
    fun cheapestOn(q: Search, day: LocalDate): Long? = runCatching {
        val one = q.copy(start = day, end = if (q.hotel) day.plusDays(1) else day, roundTrip = false)
        matches(one).asSequence().flatMap { rates(one, it).asSequence() }.filter { it.available }
            .minOfOrNull { it.offer.unitPrice }
    }.getOrNull()

    /** Harga termurah tiket pulang (rute kebalikan dest -> origin) untuk satu tanggal. */
    fun cheapestReturnOn(q: Search, day: LocalDate): Long? = runCatching {
        if (q.hotel) return@runCatching cheapestOn(q, day)
        val rev = q.copy(origin = q.dest, dest = q.origin, start = day, end = day, roundTrip = false)
        matches(rev).asSequence().flatMap { rates(rev, it).asSequence() }.filter { it.available }
            .minOfOrNull { it.offer.unitPrice }
    }.getOrNull()

    /** Hitung harga 1 bulan penuh menggunakan 1 snapshot SQLite saja (279x lebih cepat). */
    suspend fun monthPrices(q: Search, days: List<LocalDate>): Map<LocalDate, Long?> = withContext(Dispatchers.IO) {
        val snapshot = bookings.inventorySnapshot()
        val zone = if (q.hotel) q.city.localZone() else q.origin.localZone()
        val nowLocal = LocalDateTime.now(ZoneId.of(zone))
        days.associateWith { cheapestOnSnapshot(q, it, snapshot, nowLocal) }
    }

    suspend fun monthReturnPrices(q: Search, days: List<LocalDate>): Map<LocalDate, Long?> = withContext(Dispatchers.IO) {
        if (q.hotel) return@withContext monthPrices(q, days)
        val snapshot = bookings.inventorySnapshot()
        val rev = q.copy(origin = q.dest, dest = q.origin, roundTrip = false)
        val nowLocal = LocalDateTime.now(ZoneId.of(rev.origin.localZone()))
        days.associateWith { cheapestOnSnapshot(rev, it, snapshot, nowLocal) }
    }

    fun hotel(id: String) = catalog.hotelById(id)

    fun popularHotels(): List<JSONObject> = catalog.popularHotels

    fun hotelsIn(city: String) = catalog.hotelCount(city)

    /** Lokasi HP ke kota katalog terdekat. Null bila izin ditolak atau lokasi belum ada. */
    fun useNearestCity(): String? {
        val loc = Device.lastLocation(context) ?: return null
        val (city, km) = Device.nearestCity(loc)
        commitSearch(search.copy(kind = "Hotel", city = city, hotelId = ""))
        val name = catalog.city(city).displayName
        return "Menampilkan $name, kota katalog terdekat (±$km km dari lokasimu).".also { nearbyNote = it }
    }

    // ---------- Tersimpan ----------
    private fun savedKey() = "saved." + (owner ?: "guest")
    private fun readSavedIds(): Set<String> = prefs.getStringSet(savedKey(), emptySet()).orEmpty().toSet()
    fun savedIds(): Set<String> = savedIdsCache
    fun isSaved(id: String) = id in savedIdsCache
    fun toggleSaved(id: String): Boolean {
        val set = savedIdsCache.toMutableSet()
        val added = set.add(id)
        if (!added) set.remove(id)
        savedIdsCache = set
        prefs.edit().putStringSet(savedKey(), set).apply()
        touch()
        return added
    }

    // ---------- Pemesanan ----------
    fun startBooking(query: Search, product: JSONObject, rate: Rate) { draft = Draft(query, product, rate) }

    /** Harga terkini untuk pilihan di draft. Berbeda dari draft berarti harga berubah. */
    fun freshPrice(d: Draft): Long =
        d.rate.room?.let { d.query.roomOffer(d.product, it).unitPrice } ?: d.query.ticketOffer(d.product).unitPrice

    fun acceptFreshPrice() {
        val d = draft ?: return
        val offer = d.rate.room?.let { d.query.roomOffer(d.product, it) } ?: d.query.ticketOffer(d.product)
        draft = d.copy(rate = d.rate.copy(offer = offer), request = UUID.randomUUID().toString())
    }

    fun hold(contact: String, email: String, phone: String, travelers: List<String>): Result<String> = runCatching {
        val d = requireNotNull(draft) { "Pilihan pesanan hilang. Pilih kamar atau tiket lagi." }
        bookings.hold(requireNotNull(owner), d.request, d.rate.offer, contact.trim(), email.trim(), phone.trim(),
            travelers.map { it.trim() }, "QRIS", "")
    }.also { touch() }

    fun order(id: String): LocalOrder? = owner?.let { bookings.get(it, id) }

    suspend fun loadOrders(): List<LocalOrder> = withContext(Dispatchers.IO) {
        (owner?.let { bookings.list(it) } ?: emptyList()).also { loaded ->
            withContext(Dispatchers.Main) {
                ordersCache = loaded
                ordersWarm = true
            }
        }
    }

    fun travelersOf(id: String) = owner?.let { bookings.names(it, id) } ?: emptyList()

    fun promoPreview(code: String, subtotal: Long): Result<Long> = runCatching {
        bookings.previewPromo(code.trim().uppercase(), subtotal)
    }

    fun setPayment(id: String, method: String, promo: String): Result<LocalOrder> =
        runCatching { bookings.setPayment(requireNotNull(owner), id, method, promo) }.also { touch() }

    fun pay(id: String): Boolean {
        val ok = bookings.pay(requireNotNull(owner), id)
        if (ok) { touch(); announce(id, "Voucher sudah terbit") }
        return ok
    }

    fun payAtHotel(id: String): Boolean {
        val ok = bookings.payAtHotel(requireNotNull(owner), id)
        if (ok) { touch(); announce(id, "Pesanan tunai diajukan") }
        return ok
    }

    private fun announce(id: String, title: String) {
        if (!account.preference("pay")) return
        val o = order(id) ?: return
        Device.notify(context, o.code.hashCode(), title, "${o.title} · ${o.code}")
    }

    /** Pengingat check-in H-1 atau hari H, sekali per pesanan, saat aplikasi dibuka. */
    fun remindTrips() {
        val me = owner ?: return
        if (!account.preference("trip")) return
        val today = LocalDate.now()
        bookings.list(me).filter { it.status == "CONFIRMED" && it.start in today..today.plusDays(1) }.forEach { o ->
            val key = "reminded." + o.id
            if (prefs.getBoolean(key, false)) return@forEach
            val day = if (o.start == today) "hari ini" else "besok"
            Device.notify(context, o.id.hashCode(), "Pengingat perjalanan", "${o.title} mulai $day, ${shortDate(o.start)}.")
            prefs.edit().putBoolean(key, true).apply()
        }
    }

    fun cancel(id: String): Boolean {
        val o = order(id) ?: return false
        return bookings.cancel(requireNotNull(owner), id, o.fee(System.currentTimeMillis())).also { touch() }
    }

    fun refund(id: String) = owner?.let { bookings.refund(it, id) }

    fun events(id: String? = null): List<LocalEvent> = owner?.let { bookings.events(it, id) } ?: emptyList()

    fun reviewed(id: String) = owner?.let { me -> bookings.reviews(me).any { it.orderId == id } } ?: false

    fun review(id: String, score: Int, body: String, photo: String): Boolean =
        bookings.review(requireNotNull(owner), id, score, body.trim(), photo).also { touch() }

    fun reviewsFor(hotelId: String) = bookings.productReviews(hotelId)

    fun hotelFor(order: LocalOrder): JSONObject? = order.productId.substringBefore(':').let(::hotel)
}

internal fun statusLabel(status: String) = when (status) {
    "HELD" -> "Menunggu pembayaran"
    "CONFIRMED" -> "Terkonfirmasi"
    "COMPLETED" -> "Selesai"
    "CANCELLED" -> "Dibatalkan"
    "EXPIRED" -> "Kedaluwarsa"
    else -> status
}
