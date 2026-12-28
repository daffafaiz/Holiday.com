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
import kotlinx.coroutines.NonCancellable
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

internal enum class OtpPurpose { Login, SignUp, ChangeEmail }

private data class SeedTestAccount(
    val id: String,
    val email: String,
    val password: String,
    val fullName: String,
    val phone: String,
    val role: String
)

private val testAccounts = if (!BuildConfig.DEBUG) emptyList() else listOf(
    SeedTestAccount(
        id = "00000000-0000-4000-8000-000000000001",
        email = "admin@holiday.com",
        password = "password123",
        fullName = "Super Admin",
        phone = "+628110000001",
        role = "super_admin"
    ),
    SeedTestAccount(
        id = "00000000-0000-4000-8000-000000000002",
        email = "hakeem@holiday.com",
        password = "password123",
        fullName = "Hakeem",
        phone = "+628120000002",
        role = "user"
    ),
    SeedTestAccount(
        id = "00000000-0000-4000-8000-000000000003",
        email = "nisrinna@holiday.com",
        password = "password123",
        fullName = "Nisrinna",
        phone = "+628130000003",
        role = "user"
    )
)

internal data class PendingOtp(val email: String, val issuedAt: Long, val purpose: OtpPurpose)

internal sealed interface OtpOutcome {
    data object SignedIn : OtpOutcome
    data object NeedProfile : OtpOutcome
    data object EmailChanged : OtpOutcome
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
                if (owner != me) return@withContext
                ordersCache = loaded
                ordersWarm = true
            }
        }
    }

    // ---------- Akun & Supabase Auth ----------
    var pendingOtp by mutableStateOf<PendingOtp?>(null)
        private set
    @Volatile
    private var supabaseSession: SupabaseSession? = account.loadSupabaseSession()
    /** Rute yang dibuka setelah masuk (untuk Protected Routes), misalnya data pemesan / pesanan / ubah profil. */
    var afterLogin: String? = null

    val onboarded get() = account.onboarded
    fun finishOnboarding() { account.onboarded = true }

    fun refreshProfile() {
        val previousOwner = owner
        profile = account.current
        if (owner != previousOwner) {
            ordersCache = emptyList()
            ordersWarm = false
        }
        motionReduced = account.preference("motion")
        savedIdsCache = readSavedIds()
        touch()
    }

    fun validEmail(value: String) = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$").matches(value.trim())

    /** Pastikan JWT sesi Supabase masih valid (refresh otomatis bila hampir kedaluwarsa). */
    private suspend fun validAccessToken(): String? {
        val current = supabaseSession ?: return null
        if (!current.isExpiringSoon()) return current.accessToken
        val refreshed = SupabaseClient.refreshSession(current.refreshToken).getOrNull()
        return withContext(Dispatchers.Main) {
            if (refreshed == null || supabaseSession !== current) return@withContext null
            supabaseSession = refreshed
            account.saveSupabaseSession(refreshed)
            refreshed.accessToken
        }
    }

    /** Dipanggil saat Splash: validasi & segarkan sesi Supabase persisten sebelum membuka halaman. */
    suspend fun restoreSession(): Boolean = withContext(Dispatchers.IO) {
        val stored = supabaseSession ?: account.loadSupabaseSession()
        if (stored == null) {
            if (!BuildConfig.DEBUG && account.current != null) account.logout()
            withContext(Dispatchers.Main) { refreshProfile() }
            return@withContext profile != null
        }
        supabaseSession = stored
        val active = if (stored.isExpiringSoon()) {
            SupabaseClient.refreshSession(stored.refreshToken).getOrElse {
                // Bila refresh gagal karena token dicabut/tidak valid, bersihkan sesi agar protected route aman
                val msg = it.message.orEmpty().lowercase()
                if ("invalid" in msg || "expired" in msg || "revoked" in msg || "400" in msg) {
                    account.logout()
                    supabaseSession = null
                    withContext(Dispatchers.Main) { refreshProfile() }
                    return@withContext false
                }
                stored
            }
        } else {
            stored
        }
        applyRemoteSession(active)
        true
    }

    private suspend fun applyRemoteSession(session: SupabaseSession) = withContext(Dispatchers.IO) {
        supabaseSession = session
        account.saveSupabaseSession(session)
        val cloud = SupabaseClient.fetchProfile(session.accessToken, session.user.id)
        val saved = account.saved(session.user.id)
        // Saat server tidak terjangkau, data di HP lebih baru daripada metadata dari login terakhir.
        val local = saved.takeIf { cloud == null }
        val mergedName = cloud?.fullName?.ifBlank { null }
            ?: local?.name?.ifBlank { null }
            ?: session.user.fullName.ifBlank { null }
            ?: ""
        val mergedPhone = cloud?.phone?.ifBlank { null }
            ?: local?.phone?.ifBlank { null }
            ?: session.user.phone.ifBlank { null }
            ?: ""
        // Foto hanya disimpan di HP. Foto Google dipakai sekali, saat akun pertama masuk di HP ini.
        val mergedAvatar = if (saved != null) saved.avatar else cloud?.avatarUrl?.ifBlank { null } ?: session.user.avatarUrl
        val mergedRole = session.user.role.takeIf { it != "user" }
            ?: cloud?.role?.ifBlank { null }
            ?: "user"
        if (cloud == null) {
            // Saat pembacaan gagal, jangan menimpa perubahan profil yang sudah tersimpan.
            SupabaseClient.upsertProfile(
                session.accessToken, session.user.id, session.user.email,
                mergedName, mergedPhone, session.user.avatarUrl, insertOnly = true
            )
        }
        if (supabaseSession !== session) return@withContext
        account.syncSupabaseUser(
            remoteId = session.user.id,
            verifiedEmail = session.user.email,
            fullName = mergedName,
            phone = mergedPhone,
            avatarPath = mergedAvatar,
            role = mergedRole
        )
        withContext(Dispatchers.Main) { refreshProfile() }
    }

    suspend fun signInWithPassword(email: String, password: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        val remote = SupabaseClient.signInWithPassword(cleanEmail, password)
        if (remote.isSuccess) {
            applyRemoteSession(remote.getOrThrow())
            return Result.success(Unit)
        }
        // Akun simulasi hanya tersedia dalam build debug.
        val seeded = testAccounts.firstOrNull {
            it.email == cleanEmail && it.password == password
        }
        if (seeded != null) {
            withContext(Dispatchers.IO) {
                supabaseSession = null
                account.clearSupabaseSession()
                account.syncSupabaseUser(
                    remoteId = seeded.id,
                    verifiedEmail = seeded.email,
                    fullName = seeded.fullName,
                    phone = seeded.phone,
                    role = seeded.role
                )
            }
            withContext(Dispatchers.Main) { refreshProfile() }
            return Result.success(Unit)
        }
        return Result.failure(remote.exceptionOrNull() ?: IllegalStateException("Email atau kata sandi salah."))
    }

    /** Daftar akun baru di Supabase Auth. Return true jika langsung masuk, false jika butuh verifikasi OTP email. */
    suspend fun signUpWithPassword(email: String, password: String, fullName: String, phone: String): Result<Boolean> =
        SupabaseClient.signUpWithPassword(email, password, fullName, phone).map { outcome ->
            when (outcome) {
                is SignUpOutcome.SignedIn -> {
                    applyRemoteSession(outcome.session)
                    SupabaseClient.upsertProfile(
                        outcome.session.accessToken,
                        outcome.session.user.id,
                        outcome.session.user.email,
                        fullName,
                        phone
                    )
                    true
                }
                is SignUpOutcome.NeedsVerification -> {
                    pendingOtp = PendingOtp(outcome.email, System.currentTimeMillis(), OtpPurpose.SignUp)
                    false
                }
            }
        }

    /** Kirim kode OTP email asli lewat Supabase Auth (Login / Daftar / Ganti Email). */
    suspend fun sendSupabaseOtp(email: String, purpose: OtpPurpose): Result<Unit> {
        val clean = email.trim().lowercase()
        val res = when (purpose) {
            OtpPurpose.ChangeEmail -> {
                val jwt = validAccessToken()
                    ?: return Result.failure(IllegalStateException("Sesi login habis. Masuk ulang dulu."))
                SupabaseClient.requestEmailChange(jwt, clean)
            }
            OtpPurpose.Login, OtpPurpose.SignUp -> SupabaseClient.sendEmailOtp(clean)
        }
        return res.onSuccess {
            pendingOtp = PendingOtp(clean, System.currentTimeMillis(), purpose)
        }
    }

    /** Verifikasi 6 digit OTP asli dari Supabase Auth. */
    suspend fun verifySupabaseOtp(code: String): Result<OtpOutcome> {
        val challenge = pendingOtp ?: return Result.failure(IllegalStateException("Sesi OTP tidak ditemukan. Minta kode baru."))
        val res = when (challenge.purpose) {
            OtpPurpose.ChangeEmail -> SupabaseClient.verifyEmailChangeOtp(challenge.email, code)
            OtpPurpose.SignUp -> SupabaseClient.verifyEmailOtp(challenge.email, code, isSignUpConfirmation = true)
            OtpPurpose.Login -> SupabaseClient.verifyEmailOtp(challenge.email, code, isSignUpConfirmation = false)
        }
        return res.map { session ->
            pendingOtp = null
            applyRemoteSession(session)
            when (challenge.purpose) {
                OtpPurpose.ChangeEmail -> {
                    profile?.let { p ->
                        SupabaseClient.upsertProfile(session.accessToken, session.user.id, session.user.email, p.name, p.phone)
                    }
                    OtpOutcome.EmailChanged
                }
                OtpPurpose.Login, OtpPurpose.SignUp -> {
                    val p = profile
                    val needsProfile = p == null || p.name.isBlank() || p.name == session.user.email.substringBefore('@') || p.phone.isBlank()
                    if (needsProfile) {
                        pendingEmail = session.user.email
                        OtpOutcome.NeedProfile
                    } else {
                        OtpOutcome.SignedIn
                    }
                }
            }
        }
    }

    /** Mulai OAuth PKCE dari provider yang tersedia pada halaman masuk. */
    suspend fun prepareOAuthUrl(provider: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(provider == "google" || provider == "apple")
            val (url, verifier) = SupabaseClient.createPkceOAuthRequest(provider)
            account.savePkceVerifier(verifier)
            url
        }
    }

    /** Tangani deep link callback `holiday://auth-callback` dari Google / Apple OAuth PKCE. */
    suspend fun handleAuthCallback(uri: android.net.Uri): Result<Unit> = withContext(Dispatchers.IO) {
        finishingOAuth = true
        runCatching {
            require(uri.scheme == "holiday" && uri.authority == "auth-callback" && uri.path.orEmpty().trim('/').isEmpty())
            require(uri.getQueryParameter("error") == null)
            val code = requireNotNull(uri.getQueryParameter("code")?.takeIf { it.isNotBlank() })
            val verifier = requireNotNull(account.consumePkceVerifier())
            val session = SupabaseClient.exchangePkceCode(code, verifier).getOrThrow()
            applyRemoteSession(session)
        }.also { finishingOAuth = false }
    }

    /** Benar selama kode dari browser ditukar menjadi sesi, agar layar masuk menampilkan proses. */
    var finishingOAuth by mutableStateOf(false)
        private set

    var pendingEmail = ""
        private set

    fun completeProfile(name: String, phone: String) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        if (profile != null) {
            account.updateProfile(cleanName, cleanPhone)
        } else {
            account.signIn(pendingEmail, cleanName, cleanPhone)
        }
        refreshProfile()
        syncProfileToCloudAsync(cleanName, cleanPhone)
    }

    fun updateProfile(name: String, phone: String) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        account.updateProfile(cleanName, cleanPhone)
        refreshProfile()
        syncProfileToCloudAsync(cleanName, cleanPhone)
    }

    private fun syncProfileToCloudAsync(fullName: String, phone: String) {
        val p = profile ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val jwt = validAccessToken() ?: return@launch
            if (owner != p.id) return@launch
            SupabaseClient.updateAuthUserMetadata(jwt, fullName, phone)
            SupabaseClient.upsertProfile(jwt, p.id, p.email, fullName, phone)
        }
    }

    fun updateAvatar(path: String) {
        val old = profile?.avatar.orEmpty()
        account.setAvatar(path)
        com.holiday.travel.ui.components.PhotoCache.evictFile(old)
        if (path.isNotBlank()) com.holiday.travel.ui.components.PhotoCache.evictFile(path)
        refreshProfile()
    }

    fun logout(allDevices: Boolean = false) {
        val token = supabaseSession?.accessToken
        supabaseSession = null
        afterLogin = null
        pendingOtp = null
        pendingEmail = ""
        draft = null
        activeTab = com.holiday.travel.ui.components.Tab.Home
        account.logout()
        refreshProfile()
        if (!token.isNullOrBlank()) {
            viewModelScope.launch(Dispatchers.IO) { SupabaseClient.signOut(token, allDevices) }
        }
    }

    /**
     * Hapus akun di server lebih dulu, baru data di HP. Bila server gagal, data di HP tetap utuh.
     * Tidak bisa dibatalkan di tengah jalan agar keduanya tidak berbeda keadaan.
     */
    suspend fun deleteAccount(onDeleted: () -> Unit): Result<Unit> = withContext(NonCancellable) {
        runCatching {
            val id = requireNotNull(owner)
            // Akun simulasi pada build debug tidak punya sesi server.
            if (supabaseSession != null) {
                val jwt = requireNotNull(validAccessToken())
                SupabaseClient.deleteAccount(jwt).getOrThrow()
            }
            withContext(Dispatchers.IO) {
                bookings.anonymize(id)
                account.delete()
            }
            withContext(Dispatchers.Main.immediate) {
                supabaseSession = null
                logout()
                onDeleted()
            }
        }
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

    // ---------- Paket ----------
    /** Paket untuk tanggal dan jumlah orang ini beserta sisa stoknya. Kosong bila pesawat hari ini sudah berangkat. */
    suspend fun loadTripPackages(start: LocalDate, end: LocalDate, people: Int): List<TripPackage> = withContext(Dispatchers.IO) {
        catalog.tripPackages(start, end, people).filter {
            LocalDateTime.of(start, LocalTime.parse(it.flight.getString("j").replace('.', ':')))
                .isAfter(LocalDateTime.now(ZoneId.of("Asia/Jakarta")))
        }.map { it.copy(rate = it.rate.copy(left = bookings.available(it.rate.offer))) }
    }

    // ---------- Pemesanan ----------
    fun startBooking(query: Search, product: JSONObject, rate: Rate) { draft = Draft(query, product, rate) }

    /** Harga terkini untuk pilihan di draft. Berbeda dari draft berarti harga berubah. */
    fun freshPrice(d: Draft): Long = if (d.rate.offer.parts.isNotEmpty()) d.rate.offer.unitPrice else
        d.rate.room?.let { d.query.roomOffer(d.product, it).unitPrice } ?: d.query.ticketOffer(d.product).unitPrice

    fun acceptFreshPrice() {
        val d = draft ?: return
        val offer = d.rate.room?.let { d.query.roomOffer(d.product, it) } ?: d.query.ticketOffer(d.product)
        draft = d.copy(rate = d.rate.copy(offer = offer), request = UUID.randomUUID().toString())
    }

    fun hold(contact: String, email: String, phone: String, travelers: List<String>): Result<String> = runCatching {
        val d = requireNotNull(draft) { "Pilihan pesanan hilang. Pilih kamar atau tiket lagi." }
        bookings.hold(requireNotNull(owner), d.request, d.rate.offer, contact.trim(), email.trim(), phone.trim(),
            travelers.map { it.trim() }, "", "")
    }.also { orderChanged() }

    fun order(id: String): LocalOrder? = owner?.let { bookings.get(it, id) }

    suspend fun loadOrders(): List<LocalOrder> = withContext(Dispatchers.IO) {
        val me = owner ?: return@withContext emptyList()
        val loaded = bookings.list(me)
        withContext(Dispatchers.Main) {
            if (owner != me) emptyList() else {
                ordersCache = loaded
                ordersWarm = true
                loaded
            }
        }
    }

    fun travelersOf(id: String) = owner?.let { bookings.names(it, id) } ?: emptyList()

    fun promoPreview(id: String, code: String, subtotal: Long): Result<Long> = runCatching {
        bookings.previewPromo(requireNotNull(owner), id, code.trim().uppercase(), subtotal)
    }

    /** Sisa pemakaian per kode. Tamu yang belum masuk melihat jatah penuh. */
    fun promoLeft(): Map<String, Int> = bookings.promoLeft(owner.orEmpty())

    fun setPayment(id: String, method: String, promo: String): Result<LocalOrder> =
        runCatching { bookings.setPayment(requireNotNull(owner), id, method, promo) }.also { touch() }

    fun pay(id: String): Boolean {
        val ok = bookings.pay(requireNotNull(owner), id)
        if (ok) {
            orderChanged()
            announce(id, "Voucher sudah terbit")
        }
        return ok
    }

    fun payAtHotel(id: String): Boolean {
        val ok = bookings.payAtHotel(requireNotNull(owner), id)
        if (ok) {
            orderChanged()
            announce(id, "Pesanan tunai diajukan")
        }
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
        return bookings.cancel(requireNotNull(owner), id, o.fee(System.currentTimeMillis())).also { orderChanged() }
    }

    fun refund(id: String) = owner?.let { bookings.refund(it, id) }

    fun events(id: String? = null): List<LocalEvent> = owner?.let { bookings.events(it, id) } ?: emptyList()

    private fun orderChanged() {
        touch()
        viewModelScope.launch { pushLog() }
    }

    /** Salin log HP ke Supabase. Yang gagal terkirim ikut lagi pada pesanan berikutnya atau saat log dibuka. */
    private suspend fun pushLog(): String? {
        val me = owner ?: return null
        val jwt = validAccessToken() ?: return null
        // Akun bisa berganti selama token disegarkan; log tidak boleh masuk ke akun lain.
        if (supabaseSession?.user?.id != me) return null
        val events = withContext(Dispatchers.IO) { bookings.events(me) }
        if (events.isNotEmpty() && SupabaseClient.pushBookingLogs(jwt, events).isFailure) return null
        return jwt
    }

    /** Log dari akun (true) atau, bila server tidak terjangkau, dari HP ini saja (false). */
    suspend fun bookingLog(): Pair<List<LocalEvent>, Boolean> {
        val cloud = pushLog()?.let { SupabaseClient.fetchBookingLogs(it).getOrNull() }
        return if (cloud != null) cloud to true else withContext(Dispatchers.IO) { events() } to false
    }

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
