package com.holiday.travel

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class AccountProfile(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val avatar: String,
    val role: String = "user"
) {
    val isAdmin: Boolean get() = role == "super_admin" || role == "admin"
    val roleLabel: String get() = when (role) {
        "super_admin" -> "Super Admin"
        "admin" -> "Admin"
        else -> "Pengguna"
    }
}
data class SavedTraveler(val id: String, val name: String, val birthDate: String, val idType: String, val identity: String)
data class HelpRequest(val orderId: String, val message: String, val createdAt: Long)

private class AccountDb(context: Context) : SQLiteOpenHelper(context, "accounts.db", null, 2) {
    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
        db.enableWriteAheadLogging()
    }
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE users(id TEXT PRIMARY KEY, email TEXT NOT NULL UNIQUE COLLATE NOCASE, name TEXT NOT NULL, phone TEXT NOT NULL, avatar TEXT NOT NULL DEFAULT '', role TEXT NOT NULL DEFAULT 'user')")
        db.execSQL("CREATE TABLE sessions(token_hash TEXT PRIMARY KEY, user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE, expires INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE travelers(id TEXT PRIMARY KEY, user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE, name TEXT NOT NULL, birth_date TEXT NOT NULL, id_type TEXT NOT NULL, id_number_enc TEXT NOT NULL)")
        db.execSQL("CREATE TABLE support(id INTEGER PRIMARY KEY, user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE, order_id TEXT NOT NULL, message TEXT NOT NULL, created_at INTEGER NOT NULL)")
        db.execSQL("CREATE INDEX travelers_user ON travelers(user_id)")
        db.execSQL("CREATE INDEX support_user ON support(user_id, created_at)")
    }
    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {
        if (old < 2) {
            db.execSQL("ALTER TABLE users ADD COLUMN role TEXT NOT NULL DEFAULT 'user'")
        }
    }
}

class AccountStore(private val context: Context) {
    private val handle = AccountDb(context.applicationContext)
    private val db get() = handle.writableDatabase
    private val settings = context.getSharedPreferences("holiday_account_session", Context.MODE_PRIVATE)
    private val random = SecureRandom()
    private var cachedToken: String? = null
    @Volatile private var cachedProfile: AccountProfile? = null
    @Volatile private var profileLoaded: Boolean = false
    private fun invalidateProfile() { profileLoaded = false; cachedProfile = null }
    private val key: SecretKey by lazy {
        val name = "holiday.private.v1"
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        store.getKey(name, null) as? SecretKey ?: KeyGenerator.getInstance("AES", "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(name, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
            generateKey()
        }
    }
    private fun encode(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        return Base64.encodeToString(cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
    }
    private fun decode(value: String): String {
        val data = Base64.decode(value, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, data, 0, 12))
        return String(cipher.doFinal(data, 12, data.size - 12), Charsets.UTF_8)
    }
    private fun hash(token: String) = Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(token.toByteArray()), Base64.NO_WRAP)
    private fun tokenHash(): String? {
        cachedToken?.let { return it }
        val stored = settings.getString("token", null) ?: return null
        return runCatching { hash(decode(stored)) }.getOrNull()?.also { cachedToken = it }
    }
    var onboarded: Boolean
        get() = settings.getBoolean("onboarded", false)
        set(value) { settings.edit().putBoolean("onboarded", value).apply() }
    val current: AccountProfile?
        get() {
            if (profileLoaded) return cachedProfile
            val token = tokenHash() ?: run {
                cachedProfile = null
                profileLoaded = true
                return null
            }
            val found = handle.readableDatabase.rawQuery(
                "SELECT u.id,u.name,u.email,u.phone,u.avatar,u.role FROM users u JOIN sessions s ON s.user_id=u.id WHERE s.token_hash=? AND s.expires>?",
                arrayOf(token, System.currentTimeMillis().toString())
            ).use {
                if (it.moveToFirst()) AccountProfile(it.getString(0), it.getString(1), it.getString(2), it.getString(3), it.getString(4), it.getString(5)) else null
            }
            cachedProfile = found
            profileLoaded = true
            return found
        }
    /** Profil yang pernah masuk di HP ini, termasuk setelah keluar. */
    fun saved(id: String): AccountProfile? =
        handle.readableDatabase.rawQuery("SELECT id,name,email,phone,avatar,role FROM users WHERE id=?", arrayOf(id)).use {
            if (it.moveToFirst()) AccountProfile(it.getString(0), it.getString(1), it.getString(2), it.getString(3), it.getString(4), it.getString(5)) else null
        }
    val userId: String? get() = current?.id
    val name: String get() = current?.name.orEmpty()
    val email: String get() = current?.email.orEmpty()
    fun find(email: String): String? = db.rawQuery("SELECT id FROM users WHERE email=?", arrayOf(email.trim())).use { if(it.moveToFirst()) it.getString(0) else null }

    /** Sinkronkan akun Supabase (Auth UUID) ke cache SQLite lokal agar pesanan & profil offline tetap terhubung. */
    internal fun syncSupabaseUser(
        remoteId: String,
        verifiedEmail: String,
        fullName: String = "",
        phone: String = "",
        avatarPath: String = "",
        role: String = "user"
    ) {
        val address = verifiedEmail.trim().lowercase(Locale.ROOT)
        val cleanRole = role.ifBlank { "user" }
        val token = Base64.encodeToString(ByteArray(32).also(random::nextBytes), Base64.NO_WRAP)
        val encrypted = encode(token)
        val digest = hash(token)
        db.beginTransaction()
        try {
            val existingById = db.rawQuery("SELECT name,phone,avatar FROM users WHERE id=?", arrayOf(remoteId)).use {
                if (it.moveToFirst()) Triple(it.getString(0), it.getString(1), it.getString(2)) else null
            }
            if (existingById == null) {
                val existingEmailId = find(address)
                val fallbackName = fullName.ifBlank { address.substringBefore('@') }
                if (existingEmailId != null && existingEmailId != remoteId) {
                    db.execSQL("DELETE FROM users WHERE id=?", arrayOf(existingEmailId))
                }
                db.execSQL(
                    "INSERT INTO users(id,email,name,phone,avatar,role) VALUES(?,?,?,?,?,?)",
                    arrayOf(remoteId, address, fallbackName, phone, avatarPath, cleanRole)
                )
            } else {
                val mergedName = fullName.ifBlank { existingById.first }
                val mergedPhone = phone.ifBlank { existingById.second }
                val mergedAvatar = avatarPath.ifBlank { existingById.third }
                db.execSQL(
                    "UPDATE users SET email=?,name=?,phone=?,avatar=?,role=? WHERE id=?",
                    arrayOf(address, mergedName, mergedPhone, mergedAvatar, cleanRole, remoteId)
                )
            }
            db.execSQL("DELETE FROM sessions WHERE user_id=? OR expires<=?", arrayOf(remoteId, System.currentTimeMillis()))
            db.execSQL("INSERT INTO sessions VALUES(?,?,?)", arrayOf(digest, remoteId, System.currentTimeMillis() + 30L * 86400000))
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
        settings.edit().putString("token", encrypted).apply()
        cachedToken = digest
        invalidateProfile()
    }

    internal fun saveSupabaseSession(session: SupabaseSession) {
        val json = org.json.JSONObject()
            .put("access", session.accessToken)
            .put("refresh", session.refreshToken)
            .put("exp", session.expiresAtSec)
            .put("uid", session.user.id)
            .put("email", session.user.email)
            .put("name", session.user.fullName)
            .put("phone", session.user.phone)
            .put("avatar", session.user.avatarUrl)
            .put("role", session.user.role)
            .toString()
        settings.edit().putString("sb_session", encode(json)).apply()
    }

    internal fun loadSupabaseSession(): SupabaseSession? {
        val raw = settings.getString("sb_session", null) ?: return null
        return runCatching {
            val o = org.json.JSONObject(decode(raw))
            SupabaseSession(
                accessToken = o.getString("access"),
                refreshToken = o.getString("refresh"),
                expiresAtSec = o.getLong("exp"),
                user = SupabaseUser(
                    id = o.getString("uid"),
                    email = o.optString("email"),
                    fullName = o.optString("name"),
                    phone = o.optString("phone"),
                    avatarUrl = o.optString("avatar"),
                    role = o.optString("role").ifBlank { "user" }
                )
            )
        }.getOrNull()
    }

    internal fun clearSupabaseSession() {
        settings.edit().remove("sb_session").remove("pkce_verifier").apply()
    }

    internal fun savePkceVerifier(verifier: String) {
        settings.edit().putString("pkce_verifier", encode(verifier)).apply()
    }

    internal fun consumePkceVerifier(): String? {
        val raw = settings.getString("pkce_verifier", null) ?: return null
        settings.edit().remove("pkce_verifier").apply()
        return runCatching { decode(raw) }.getOrNull()
    }

    internal fun signIn(verifiedEmail: String, fullName: String = "", phone: String = "") {
        val address = verifiedEmail.trim().lowercase(Locale.ROOT)
        val token = Base64.encodeToString(ByteArray(32).also(random::nextBytes), Base64.NO_WRAP)
        val encrypted = encode(token)
        val digest = hash(token)
        db.beginTransaction()
        try {
            val id = find(address) ?: UUID.randomUUID().toString().also {
                require(fullName.isNotBlank())
                db.execSQL("INSERT INTO users(id,email,name,phone) VALUES(?,?,?,?)", arrayOf(it,address,fullName,phone))
            }
            db.execSQL("DELETE FROM sessions WHERE user_id=? OR expires<=?", arrayOf(id,System.currentTimeMillis()))
            db.execSQL("INSERT INTO sessions VALUES(?,?,?)", arrayOf(digest,id,System.currentTimeMillis()+30L*86400000))
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
        settings.edit().putString("token", encrypted).apply()
        cachedToken = digest
        invalidateProfile()
    }

    fun updateProfile(fullName: String, phone: String) {
        db.execSQL("UPDATE users SET name=?,phone=? WHERE id=?", arrayOf(fullName,phone,requireNotNull(userId)))
        invalidateProfile()
    }
    internal fun updateEmail(verifiedEmail: String) {
        db.execSQL("UPDATE users SET email=? WHERE id=?", arrayOf(verifiedEmail.trim().lowercase(Locale.ROOT),requireNotNull(userId)))
        invalidateProfile()
    }
    fun setAvatar(path: String) {
        val profile = requireNotNull(current)
        db.execSQL("UPDATE users SET avatar=? WHERE id=?", arrayOf(path, profile.id))
        if(profile.avatar != path && profile.avatar.isNotEmpty()) File(profile.avatar).delete()
        invalidateProfile()
    }
    fun logout() {
        tokenHash()?.let { db.delete("sessions","token_hash=?", arrayOf(it)) }
        clearSession()
    }
    private fun clearSession() {
        cachedToken = null
        invalidateProfile()
        settings.edit().remove("token").remove("sb_session").remove("pkce_verifier").apply()
    }
    fun delete() {
        val profile = requireNotNull(current)
        db.delete("users","id=?",arrayOf(profile.id))
        if(profile.avatar.isNotEmpty()) File(profile.avatar).delete()
        settings.edit().apply { settings.all.keys.filter { it.startsWith(profile.id+".") }.forEach { remove(it) } }.apply()
        clearSession()
    }
    private fun scoped(key: String) = (userId ?: "guest") + "." + key
    fun preference(key: String) = settings.getBoolean(scoped(key), key == "trip" || key == "pay")
    fun preference(key: String, value: Boolean) { settings.edit().putBoolean(scoped(key),value).apply() }
    fun travelers(): List<SavedTraveler> {
        val owner = userId ?: return emptyList()
        return db.rawQuery("SELECT id,name,birth_date,id_type,id_number_enc FROM travelers WHERE user_id=? ORDER BY name COLLATE NOCASE",arrayOf(owner)).use { rows ->
            buildList { while(rows.moveToNext()) add(SavedTraveler(rows.getString(0), rows.getString(1), rows.getString(2), rows.getString(3), decode(rows.getString(4)))) }
        }
    }
    fun saveTraveler(record: SavedTraveler) {
        val owner = requireNotNull(userId)
        val values = ContentValues().apply {
            put("name",record.name); put("birth_date",record.birthDate); put("id_type",record.idType); put("id_number_enc",encode(record.identity))
        }
        if(record.id.isEmpty()) {
            values.put("id",UUID.randomUUID().toString())
            values.put("user_id",owner)
            db.insertOrThrow("travelers",null,values)
        } else {
            check(db.update("travelers",values,"id=? AND user_id=?",arrayOf(record.id,owner)) == 1)
        }
    }
    fun removeTraveler(id: String) { db.delete("travelers","id=? AND user_id=?",arrayOf(id,requireNotNull(userId))) }
    fun help(orderId: String?, message: String) {
        db.execSQL("INSERT INTO support(user_id,order_id,message,created_at) VALUES(?,?,?,?)",arrayOf(requireNotNull(userId),orderId.orEmpty(),message,System.currentTimeMillis()))
    }
    fun requests(): List<HelpRequest> {
        val owner = userId ?: return emptyList()
        return db.rawQuery("SELECT order_id,message,created_at FROM support WHERE user_id=? ORDER BY created_at DESC",arrayOf(owner)).use { rows ->
            buildList { while(rows.moveToNext()) add(HelpRequest(rows.getString(0),rows.getString(1),rows.getLong(2))) }
        }
    }
}
