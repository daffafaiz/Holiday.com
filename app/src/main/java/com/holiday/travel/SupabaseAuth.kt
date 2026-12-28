package com.holiday.travel

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.time.OffsetDateTime

internal data class SupabaseUser(
    val id: String,
    val email: String,
    val fullName: String,
    val phone: String,
    val avatarUrl: String,
    val role: String = "user"
)

internal data class SupabaseSession(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtSec: Long,
    val user: SupabaseUser
) {
    fun isExpiringSoon(nowSec: Long = System.currentTimeMillis() / 1000L): Boolean =
        nowSec >= (expiresAtSec - 60L)
}

internal sealed interface SignUpOutcome {
    data class SignedIn(val session: SupabaseSession) : SignUpOutcome
    data class NeedsVerification(val email: String) : SignUpOutcome
}

internal data class CloudProfile(
    val id: String,
    val email: String,
    val fullName: String,
    val phone: String,
    val avatarUrl: String,
    val role: String = "user"
)

/**
 * Klien ringan resmi ke Supabase Auth dan profil akun tanpa dependensi pihak ketiga berat.
 * Mematuhi standar keamanan publishable key (`sb_publishable_...`):
 * - `apikey` header selalu berisi publishable key.
 * - `Authorization: Bearer <jwt>` HANYA diisi JWT sesi pengguna yang sudah autentikasi.
 */
internal object SupabaseClient {
    const val REDIRECT_URI = "holiday://auth-callback"

    private val baseUrl: String get() = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val publishableKey: String get() = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim()
    private val random = SecureRandom()

    val configured: Boolean get() = baseUrl.startsWith("https://") && publishableKey.isNotBlank()

    // ---------- Auth: Email + Kata Sandi ----------

    suspend fun signInWithPassword(email: String, password: String): Result<SupabaseSession> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val body = JSONObject()
                .put("email", email.trim().lowercase())
                .put("password", password)
            val json = requestJson("POST", "/auth/v1/token?grant_type=password", body = body.toString())
            parseSession(json)
        }
    }

    suspend fun signUpWithPassword(
        email: String,
        password: String,
        fullName: String,
        phone: String
    ): Result<SignUpOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val meta = JSONObject()
                .put("full_name", fullName.trim())
                .put("phone", phone.trim())
            val body = JSONObject()
                .put("email", email.trim().lowercase())
                .put("password", password)
                .put("data", meta)
            val json = requestJson("POST", "/auth/v1/signup", body = body.toString())
            if (json.has("access_token") && json.optString("access_token").isNotBlank()) {
                SignUpOutcome.SignedIn(parseSession(json))
            } else {
                SignUpOutcome.NeedsVerification(email.trim().lowercase())
            }
        }
    }

    // ---------- Auth: Email OTP ----------

    suspend fun sendEmailOtp(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val body = JSONObject()
                .put("email", email.trim().lowercase())
                .put("create_user", true)
            requestJson("POST", "/auth/v1/otp", body = body.toString())
            Unit
        }
    }

    suspend fun verifyEmailOtp(email: String, code: String, isSignUpConfirmation: Boolean = false): Result<SupabaseSession> =
        withContext(Dispatchers.IO) {
            runCatching {
                requireConfigured()
                val cleanEmail = email.trim().lowercase()
                val primaryType = if (isSignUpConfirmation) "signup" else "email"
                val fallbackType = if (isSignUpConfirmation) "email" else "signup"
                val first = runCatching {
                    val body = JSONObject()
                        .put("email", cleanEmail)
                        .put("token", code.trim())
                        .put("type", primaryType)
                    parseSession(requestJson("POST", "/auth/v1/verify", body = body.toString()))
                }
                first.getOrElse {
                    val body = JSONObject()
                        .put("email", cleanEmail)
                        .put("token", code.trim())
                        .put("type", fallbackType)
                    parseSession(requestJson("POST", "/auth/v1/verify", body = body.toString()))
                }
            }
        }

    suspend fun requestEmailChange(accessToken: String, newEmail: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val body = JSONObject().put("email", newEmail.trim().lowercase())
            requestJson("PUT", "/auth/v1/user", accessToken = accessToken, body = body.toString())
            Unit
        }
    }

    suspend fun verifyEmailChangeOtp(newEmail: String, code: String): Result<SupabaseSession> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val body = JSONObject()
                .put("email", newEmail.trim().lowercase())
                .put("token", code.trim())
                .put("type", "email_change")
            parseSession(requestJson("POST", "/auth/v1/verify", body = body.toString()))
        }
    }

    // ---------- Auth: Sesi JWT, Validasi & Logout ----------

    suspend fun refreshSession(refreshToken: String): Result<SupabaseSession> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val body = JSONObject().put("refresh_token", refreshToken)
            val json = requestJson("POST", "/auth/v1/token?grant_type=refresh_token", body = body.toString())
            parseSession(json)
        }
    }

    suspend fun getUser(accessToken: String): Result<SupabaseUser> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val json = requestJson("GET", "/auth/v1/user", accessToken = accessToken)
            parseUser(json)
        }
    }

    suspend fun updateAuthUserMetadata(accessToken: String, fullName: String, phone: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                requireConfigured()
                val body = JSONObject().put(
                    "data",
                    JSONObject().put("full_name", fullName.trim()).put("phone", phone.trim())
                )
                requestJson("PUT", "/auth/v1/user", accessToken = accessToken, body = body.toString())
                Unit
            }
        }

    /** Revokasi sesi di server Supabase terlebih dahulu sebelum menghapus sesi lokal. */
    suspend fun signOut(accessToken: String, allDevices: Boolean = false): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val scope = if (allDevices) "global" else "local"
            requestRaw("POST", "/auth/v1/logout?scope=$scope", accessToken = accessToken, body = "")
            Unit
        }
    }

    // ---------- Auth: OAuth PKCE (Google & Apple) ----------

    suspend fun enabledProviders(): Set<String> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val json = requestJson("GET", "/auth/v1/settings")
            val external = json.optJSONObject("external")
            setOf("google", "apple").filterTo(mutableSetOf()) { external?.optBoolean(it) == true }
        }.getOrDefault(emptySet())
    }

    /** Membuat URL otorisasi OAuth PKCE S256 beserta code_verifier rahasia lokal. */
    fun createPkceOAuthRequest(provider: String): Pair<String, String> {
        val verifierBytes = ByteArray(32).also(random::nextBytes)
        val verifier = Base64.encodeToString(verifierBytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        val challenge = Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val redirect = URLEncoder.encode(REDIRECT_URI, "UTF-8")
        // Tanpa pemilih akun, Google langsung memakai akun browser terakhir setelah pengguna keluar.
        val prompt = if (provider.equals("google", ignoreCase = true)) "&prompt=select_account" else ""
        val url = "$baseUrl/auth/v1/authorize?provider=${provider.lowercase()}" +
            "&redirect_to=$redirect&code_challenge=$challenge&code_challenge_method=s256$prompt"
        return url to verifier
    }

    suspend fun exchangePkceCode(authCode: String, codeVerifier: String): Result<SupabaseSession> =
        withContext(Dispatchers.IO) {
            runCatching {
                requireConfigured()
                val body = JSONObject()
                    .put("auth_code", authCode)
                    .put("code_verifier", codeVerifier)
                val json = requestJson("POST", "/auth/v1/token?grant_type=pkce", body = body.toString())
                parseSession(json)
            }
        }

    // ---------- PostgREST: Profil Akun ----------

    suspend fun fetchProfile(accessToken: String, userId: String): CloudProfile? = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val raw = requestRaw(
                "GET",
                "/rest/v1/profiles?id=eq.$userId&select=id,email,full_name,phone,avatar_url,role&limit=1",
                accessToken = accessToken
            )
            val arr = JSONArray(raw.ifBlank { "[]" })
            if (arr.length() == 0) return@runCatching null
            val o = arr.getJSONObject(0)
            CloudProfile(
                id = o.optString("id"),
                email = o.optString("email"),
                fullName = o.optString("full_name"),
                phone = o.optString("phone"),
                avatarUrl = o.optString("avatar_url"),
                role = o.optString("role").ifBlank { "user" }
            )
        }.getOrNull()
    }

    suspend fun upsertProfile(
        accessToken: String,
        userId: String,
        email: String,
        fullName: String,
        phone: String,
        avatarUrl: String? = null,
        insertOnly: Boolean = false
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val body = JSONObject()
                .put("id", userId)
                .put("email", email.trim().lowercase())
                .put("full_name", fullName.trim())
                .put("phone", phone.trim())
                .apply { if (avatarUrl != null) put("avatar_url", avatarUrl) }
            val resolution = if (insertOnly) "ignore-duplicates" else "merge-duplicates"
            requestRaw(
                "POST",
                "/rest/v1/profiles?on_conflict=id",
                accessToken = accessToken,
                body = body.toString(),
                extraHeaders = mapOf("Prefer" to "resolution=$resolution,return=minimal")
            )
            Unit
        }
    }

    /** Hapus akun pemilik token. Aman diulang bila balasan sebelumnya hilang di jalan. */
    suspend fun deleteAccount(accessToken: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            requestRaw("POST", "/rest/v1/rpc/delete_own_account", accessToken = accessToken, body = "{}")
            Unit
        }
    }

    // ---------- PostgREST: Log pemesanan ----------

    /** Baris yang sudah ada dilewati server, jadi seluruh log HP aman dikirim ulang. */
    suspend fun pushBookingLogs(accessToken: String, events: List<LocalEvent>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val rows = events.map {
                JSONObject().put("order_id", it.orderId).put("seq", it.seq).put("code", it.code).put("title", it.title)
                    .put("message", it.message).put("total", it.total).put("zone", it.zone)
                    .put("logged_at", Instant.ofEpochMilli(it.time).toString())
            }
            requestRaw(
                "POST", "/rest/v1/booking_logs?on_conflict=order_id,seq", accessToken = accessToken,
                body = JSONArray(rows).toString(),
                extraHeaders = mapOf("Prefer" to "resolution=ignore-duplicates,return=minimal")
            )
            Unit
        }
    }

    suspend fun fetchBookingLogs(accessToken: String): Result<List<LocalEvent>> = withContext(Dispatchers.IO) {
        runCatching {
            requireConfigured()
            val raw = requestRaw(
                "GET", "/rest/v1/booking_logs?select=order_id,seq,code,title,message,total,zone,logged_at" +
                    "&order=logged_at.desc,seq.desc&limit=100", accessToken = accessToken
            )
            JSONArray(raw).objects().map {
                LocalEvent(it.getString("order_id"), it.getString("title"), it.getString("message"),
                    OffsetDateTime.parse(it.getString("logged_at")).toInstant().toEpochMilli(), it.getString("zone"),
                    it.getLong("seq"), it.getString("code"), it.getLong("total"))
            }
        }
    }

    // ---------- HTTP & JSON Helpers ----------

    private fun requireConfigured() {
        require(configured) { "Layanan masuk sedang tidak tersedia. Coba lagi nanti." }
    }

    private fun requestJson(
        method: String,
        path: String,
        accessToken: String? = null,
        body: String? = null,
        extraHeaders: Map<String, String> = emptyMap()
    ): JSONObject {
        val raw = requestRaw(method, path, accessToken, body, extraHeaders)
        return if (raw.isBlank()) JSONObject() else JSONObject(raw)
    }

    private fun requestRaw(
        method: String,
        path: String,
        accessToken: String? = null,
        body: String? = null,
        extraHeaders: Map<String, String> = emptyMap()
    ): String {
        val conn = (URL(baseUrl + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("apikey", publishableKey)
            setRequestProperty("Accept", "application/json")
            // PENTING: Hanya kirim Authorization Bearer dengan JWT user yang sah (bukan publishable key!)
            if (!accessToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
        }
        return try {
            if (body != null) {
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val text = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            if (code !in 200..299) {
                throw IllegalStateException(friendlyError(code, text))
            }
            text
        } catch (e: IOException) {
            throw IllegalStateException("Tidak bisa terhubung. Periksa koneksi internet lalu coba lagi.", e)
        } finally {
            conn.disconnect()
        }
    }

    private fun readStream(stream: java.io.InputStream?): String {
        if (stream == null) return ""
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
    }

    private fun parseSession(json: JSONObject): SupabaseSession {
        val access = json.optString("access_token")
        val refresh = json.optString("refresh_token")
        require(access.isNotBlank() && refresh.isNotBlank()) { "Sesi login tidak lengkap dari server." }
        val expiresAt = if (json.has("expires_at")) {
            json.optLong("expires_at")
        } else {
            (System.currentTimeMillis() / 1000L) + json.optLong("expires_in", 3600L)
        }
        val userObj = json.optJSONObject("user") ?: error("Data akun tidak ditemukan dari Supabase.")
        return SupabaseSession(access, refresh, expiresAt, parseUser(userObj))
    }

    private fun parseUser(userObj: JSONObject): SupabaseUser {
        val meta = userObj.optJSONObject("user_metadata")
        // PENTING: Role otorisasi HANYA dibaca dari app_metadata (server-only), bukan user_metadata!
        val appMeta = userObj.optJSONObject("app_metadata")
        val role = appMeta?.optString("role").orEmpty().ifBlank { "user" }
        return SupabaseUser(
            id = userObj.getString("id"),
            email = userObj.optString("email"),
            fullName = meta?.optString("full_name").orEmpty().ifBlank { meta?.optString("name").orEmpty() },
            phone = meta?.optString("phone").orEmpty().ifBlank { userObj.optString("phone") },
            avatarUrl = meta?.optString("avatar_url").orEmpty().ifBlank { meta?.optString("picture").orEmpty() },
            role = role
        )
    }

    private fun friendlyError(httpCode: Int, raw: String): String {
        val obj = runCatching { JSONObject(raw) }.getOrNull()
        val code = obj?.optString("error_code").orEmpty().lowercase()
        val msg = listOfNotNull(
            obj?.optString("msg")?.takeIf { it.isNotBlank() },
            obj?.optString("error_description")?.takeIf { it.isNotBlank() },
            obj?.optString("message")?.takeIf { it.isNotBlank() }
        ).firstOrNull().orEmpty()
        val low = "$code $msg".lowercase()
        return when {
            "invalid_credentials" in low || "invalid login credentials" in low ->
                "Email atau kata sandi salah. Periksa kembali lalu coba lagi."
            "email_not_confirmed" in low || "email not confirmed" in low ->
                "Email belum diverifikasi. Cek inbox email untuk kode verifikasi."
            "user_already_exists" in low || "already registered" in low ->
                "Email ini sudah terdaftar. Silakan masuk di tab Masuk."
            "otp_expired" in low || "token has expired" in low || "invalid otp" in low ->
                "Kode OTP salah atau sudah kedaluwarsa. Minta kode baru."
            httpCode == 429 || "rate_limit" in low || "rate limit" in low ->
                "Batas pengiriman email sementara tercapai. Tunggu sebentar atau masuk dengan kata sandi."
            "weak_password" in low || "at least 6" in low ->
                "Kata sandi minimal 6 karakter."
            "provider is not enabled" in low ->
                "Cara masuk ini sedang tidak tersedia. Gunakan email."
            msg.isNotBlank() -> msg
            else -> "Server sedang bermasalah. Coba lagi nanti. (HTTP $httpCode)"
        }
    }
}
