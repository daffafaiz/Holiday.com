package com.holiday.travel

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.UUID

data class BookingOffer(
    val productId: String,
    val kind: String,
    val title: String,
    val detail: String,
    val start: LocalDate,
    val end: LocalDate,
    val unitPrice: Long,
    val quantity: Int = 1,
    val travelerCount: Int = 1,
    val capacity: Int = 8,
    val zoneId: String = "Asia/Jakarta",
    val freeCancellation: Boolean = true,
    val returnTrip: Boolean = false,
    val returnProductId: String = productId,
    val returnUnitPrice: Long? = null,
    val customSubtotal: Long? = null,
    /** Isi paket. Tiap bagian mengunci stoknya sendiri; kosong untuk pesanan biasa. */
    val parts: List<BookingOffer> = emptyList()
) {
    val isHotel get() = kind.equals("hotel", true)
    val units: Long get() = when {
        isHotel -> ChronoUnit.DAYS.between(start, end)
        returnTrip -> 2L
        else -> 1L
    }
    val subtotal: Long get() = customSubtotal ?: when {
        !isHotel && returnTrip && returnUnitPrice != null ->
            Math.multiplyExact(unitPrice + returnUnitPrice, quantity.toLong())
        else -> Math.multiplyExact(Math.multiplyExact(unitPrice, quantity.toLong()), units)
    }
    val cancelDeadline: Long get() = start.minusDays(1).atStartOfDay(ZoneId.of(zoneId)).toInstant().toEpochMilli()
    val endTime: Long get() = (if (isHotel) end.atTime(12, 0) else end.plusDays(1).atStartOfDay())
        .atZone(ZoneId.of(zoneId)).toInstant().toEpochMilli()
    val inventoryDays: List<Pair<String, LocalDate>> get() = when {
        isHotel -> List(units.toInt()) { productId to start.plusDays(it.toLong()) }
        returnTrip -> listOf(productId to start, returnProductId to end)
        else -> listOf(productId to start)
    }
}

internal data class LocalOrder(
    val id: String, val code: String, val title: String, val detail: String, val kind: String,
    val start: LocalDate, val end: LocalDate, val total: Long, val subtotal: Long, val discount: Long,
    val status: String, val method: String, val deadline: Long, val freeUntil: Long,
    val feePercent: Long, val zone: String, val productId: String, val quantity: Int, val promo: String,
    val unitPrice: Long
) {
    fun fee(now: Long) = when {
        status == "HELD" || method == "Tunai" || now < freeUntil -> 0L
        else -> total * feePercent / 100L
    }
}

internal data class LocalEvent(val orderId: String, val title: String, val message: String, val time: Long, val zone: String,
                               val seq: Long, val code: String, val total: Long)
internal data class LocalReview(val orderId: String, val title: String, val score: Int, val body: String, val photo: String)

/** Berapa kali satu akun boleh memakai kode promo yang sama. */
internal const val PROMO_LIMIT = 3

internal class BookingStore(
    context: Context,
    databaseName: String? = "reservations.db",
    private val clock: Clock = Clock.systemUTC()
) : SQLiteOpenHelper(context.applicationContext, databaseName, null, 3) {
    @Volatile private var nextExpiryAt: Long = 0L

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
        if (databaseName != null) {
            db.enableWriteAheadLogging()
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE orders (
            id TEXT PRIMARY KEY, code TEXT NOT NULL UNIQUE, owner TEXT NOT NULL, request_key TEXT NOT NULL,
            title TEXT NOT NULL, detail TEXT NOT NULL, kind TEXT NOT NULL, product TEXT NOT NULL,
            start TEXT NOT NULL, end TEXT NOT NULL, quantity INTEGER NOT NULL, unit_price INTEGER NOT NULL,
            subtotal INTEGER NOT NULL, discount INTEGER NOT NULL, promo TEXT NOT NULL, total INTEGER NOT NULL,
            currency TEXT NOT NULL DEFAULT 'IDR', zone TEXT NOT NULL, free_until INTEGER NOT NULL,
            fee_pct INTEGER NOT NULL, method TEXT NOT NULL, status TEXT NOT NULL, deadline INTEGER NOT NULL,
            ends_at INTEGER NOT NULL, contact TEXT NOT NULL, email TEXT NOT NULL, phone TEXT NOT NULL,
            created_at INTEGER NOT NULL, UNIQUE(owner,request_key))""")
        db.execSQL("CREATE INDEX owner_date ON orders(owner,start)")
        db.execSQL("CREATE INDEX pending_deadline ON orders(status,deadline)")
        db.execSQL("""CREATE TABLE room_inventory(product TEXT,day TEXT,total INTEGER NOT NULL,
            held INTEGER NOT NULL DEFAULT 0,booked INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(product,day),
            CHECK(held>=0 AND booked>=0 AND held+booked<=total))""")
        db.execSQL("""CREATE TABLE inventory_holds(id INTEGER PRIMARY KEY,order_id TEXT NOT NULL REFERENCES orders,
            product TEXT NOT NULL,day TEXT NOT NULL,quantity INTEGER NOT NULL,
            FOREIGN KEY(product,day) REFERENCES room_inventory(product,day))""")
        db.execSQL("CREATE TABLE booking_travelers(order_id TEXT NOT NULL REFERENCES orders,name TEXT NOT NULL)")
        db.execSQL("CREATE TABLE payments(order_id TEXT PRIMARY KEY REFERENCES orders,method TEXT NOT NULL,amount INTEGER NOT NULL,paid_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE refunds(order_id TEXT PRIMARY KEY REFERENCES payments,amount INTEGER NOT NULL CHECK(amount>=0),fee INTEGER NOT NULL,processed_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE status_history(id INTEGER PRIMARY KEY,order_id TEXT NOT NULL REFERENCES orders,message TEXT NOT NULL,time INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE reviews(order_id TEXT PRIMARY KEY REFERENCES orders,score INTEGER CHECK(score BETWEEN 1 AND 10),body TEXT NOT NULL,photo TEXT NOT NULL)")
        db.execSQL("CREATE TABLE promos(code TEXT PRIMARY KEY,minimum INTEGER NOT NULL,quota INTEGER NOT NULL,ends_at INTEGER NOT NULL)")
        val end = clock.instant().plus(365, ChronoUnit.DAYS).toEpochMilli()
        db.execSQL(
            "INSERT INTO promos VALUES('LIBURAN10',500000,$PROMO_LIMIT,?),('HEMAT50',400000,$PROMO_LIMIT,?),('TERBANG15',800000,$PROMO_LIMIT,?),('WEEKEND75',600000,$PROMO_LIMIT,?)",
            arrayOf(end, end, end, end)
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            val end = clock.instant().plus(365, ChronoUnit.DAYS).toEpochMilli()
            db.execSQL(
                "INSERT OR IGNORE INTO promos VALUES('LIBURAN10',500000,100,?),('HEMAT50',400000,100,?),('TERBANG15',800000,100,?),('WEEKEND75',600000,100,?)",
                arrayOf(end, end, end, end)
            )
        }
        // Kuota lama 100 dihitung bersama satu HP. Sejak versi 3 kuota berlaku per akun.
        if (oldVersion < 3) db.execSQL("UPDATE promos SET quota=$PROMO_LIMIT")
    }

    private fun <T> transaction(block: SQLiteDatabase.() -> T): T {
        val db = writableDatabase
        db.beginTransactionNonExclusive()
        try {
            db.expire()
            val result = db.block()
            db.refreshNextExpiry()
            db.setTransactionSuccessful()
            return result
        } finally { db.endTransaction() }
    }

    /** Baca cepat tanpa write-lock atau fsync bila tidak ada pesanan yang jatuh tempo. */
    private fun <T> read(block: SQLiteDatabase.() -> T): T {
        if (clock.millis() >= nextExpiryAt) {
            return transaction(block)
        }
        return readableDatabase.block()
    }

    private fun SQLiteDatabase.refreshNextExpiry() {
        val minHeld = rows("SELECT MIN(deadline) FROM orders WHERE status='HELD'") {
            if (it.isNull(0)) Long.MAX_VALUE else it.getLong(0)
        }.firstOrNull() ?: Long.MAX_VALUE
        val minConfirmed = rows("SELECT MIN(ends_at) FROM orders WHERE status='CONFIRMED'") {
            if (it.isNull(0)) Long.MAX_VALUE else it.getLong(0)
        }.firstOrNull() ?: Long.MAX_VALUE
        nextExpiryAt = minOf(minHeld, minConfirmed)
    }

    private fun <T> SQLiteDatabase.rows(sql: String, vararg args: String, read: (Cursor) -> T): List<T> =
        rawQuery(sql,args).use { c -> buildList { while (c.moveToNext()) add(read(c)) } }

    private fun SQLiteDatabase.expire() {
        val now = clock.millis().toString()
        rows("SELECT id FROM orders WHERE status='HELD' AND deadline<=?", now) { it.getString(0) }.forEach { id ->
            moveStock(id, "held=held-?")
            status(id, "EXPIRED", "Waktu pembayaran habis. Stok dilepas.")
        }
        rows("SELECT id FROM orders WHERE status='CONFIRMED' AND ends_at<=?", now) { it.getString(0) }.forEach { id ->
            status(id,"COMPLETED","Perjalanan selesai")
        }
    }

    private fun SQLiteDatabase.moveStock(id: String, change: String) {
        rows("SELECT quantity,product,day FROM inventory_holds WHERE order_id=?", id) {
            Triple(it.getInt(0), it.getString(1), it.getString(2))
        }.forEach { (q, product, day) ->
            val params: Array<Any> = if (change.contains(',')) arrayOf(q,q,product,day) else arrayOf(q,product,day)
            execSQL("UPDATE room_inventory SET " + change + " WHERE product=? AND day=?", params)
        }
    }

    private fun SQLiteDatabase.status(id: String, state: String, message: String) {
        execSQL("UPDATE orders SET status=? WHERE id=?", arrayOf(state,id))
        execSQL("INSERT INTO status_history(order_id,message,time) VALUES(?,?,?)", arrayOf(id,message,clock.millis()))
    }

    private fun validate(o: BookingOffer) {
        require(o.start >= LocalDate.now(clock.withZone(ZoneId.of(o.zoneId)))) { "Tanggal berangkat sudah lewat. Pilih tanggal baru." }
        require(o.units in 1..365 && o.end >= o.start && o.unitPrice > 0 && o.quantity > 0 && o.capacity > 0 && o.travelerCount > 0) { "Pilihan tanggal atau jumlah perjalanan tidak valid." }
    }

    fun available(o: BookingOffer): Int = if (o.parts.isNotEmpty()) o.parts.minOf { available(it) / it.quantity } else read {
        validate(o)
        val needed = o.inventoryDays.groupingBy { it }.eachCount()
        needed.minOf { (slot, count) ->
            val (product, day) = slot
            val left = rows("SELECT total-held-booked FROM room_inventory WHERE product=? AND day=?", product, day.toString()) { it.getInt(0) }.firstOrNull()
            (left ?: o.capacity) / count
        }
    }

    /** Ambil seluruh sisa stok terpakai sekaligus dalam 1 query untuk mempercepat kalender harga. */
    fun inventorySnapshot(): Map<Pair<String, LocalDate>, Int> = read {
        val map = HashMap<Pair<String, LocalDate>, Int>()
        rawQuery("SELECT product, day, total-held-booked FROM room_inventory", null).use { c ->
            while (c.moveToNext()) {
                map[c.getString(0) to LocalDate.parse(c.getString(1))] = c.getInt(2)
            }
        }
        map
    }

    fun availableFromSnapshot(o: BookingOffer, snapshot: Map<Pair<String, LocalDate>, Int>): Int {
        validate(o)
        val needed = o.inventoryDays.groupingBy { it }.eachCount()
        return needed.minOf { (slot, count) ->
            (snapshot[slot] ?: o.capacity) / count
        }
    }

    /**
     * Sisa pemakaian tiap kode untuk satu akun. Pesanan batal atau kedaluwarsa mengembalikan jatahnya.
     * `except` adalah pesanan yang sedang dibayar, agar kodenya sendiri tidak dihitung dua kali.
     * shortcut: limit dihitung dari database HP dan kembali penuh setelah pasang ulang, pindahkan ke server bila promo bernilai uang.
     */
    private fun SQLiteDatabase.promoLeft(owner: String, except: String = ""): Map<String, Int> =
        rows("""SELECT code, max(0, quota - (SELECT count(*) FROM orders WHERE owner=? AND promo=promos.code AND id<>?
            AND status IN ('HELD','CONFIRMED','COMPLETED'))) FROM promos WHERE ends_at>?""",
            owner,except,clock.millis().toString()) { it.getString(0) to it.getInt(1) }.toMap()

    fun promoLeft(owner: String): Map<String, Int> = read { promoLeft(owner, "") }

    private fun SQLiteDatabase.discount(owner: String, code: String, subtotal: Long, except: String = ""): Long {
        if (code.isEmpty()) return 0
        val left = promoLeft(owner, except)[code]
        require(left != null) { "Kode tidak tersedia. Periksa kode atau hapus untuk lanjut." }
        require(left > 0) { "Kode $code sudah habis. Batasnya $PROMO_LIMIT kali per akun." }
        val minimum = rows("SELECT minimum FROM promos WHERE code=?",code) { it.getLong(0) }.first()
        require(subtotal >= minimum) { "Minimum transaksi untuk kode ini belum tercapai." }
        return when (code) {
            "HEMAT50" -> 50_000L
            "WEEKEND75" -> 75_000L
            "TERBANG15" -> minOf(200_000L, (subtotal * 15 + 50) / 100)
            else -> minOf(150_000L, (subtotal + 5) / 10)
        }
    }

    fun previewPromo(owner: String, id: String, code: String, subtotal: Long): Long = read { discount(owner, code, subtotal, id) }

    fun hold(owner: String, request: String, o: BookingOffer, contact: String, email: String, phone: String,
             travelers: List<String>, method: String, promo: String): String = transaction {
        val existing = rows("SELECT id FROM orders WHERE owner=? AND request_key=?",owner,request) { it.getString(0) }.firstOrNull()
        if (existing != null) return@transaction existing
        validate(o)
        require(owner.isNotBlank() && travelers.size == o.travelerCount && travelers.all { it.isNotBlank() }) { "Lengkapi data setiap tamu atau penumpang." }
        val id = UUID.randomUUID().toString()
        val code = "HC" + UUID.randomUUID().toString().replace("-","").take(10).uppercase()
        val disc = discount(owner,promo,o.subtotal)
        val now = clock.millis()
        execSQL("""INSERT INTO orders(id,code,owner,request_key,title,detail,kind,product,start,end,quantity,
            unit_price,subtotal,discount,promo,total,zone,free_until,fee_pct,method,status,deadline,ends_at,contact,email,phone,created_at)
            VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)""",
            arrayOf(id,code,owner,request,o.title,o.detail,o.kind,o.productId,o.start.toString(),o.end.toString(),o.quantity,
                o.unitPrice,o.subtotal,disc,promo,o.subtotal-disc,o.zoneId,if (o.freeCancellation) o.cancelDeadline else 0L,
                if (o.freeCancellation) 25 else 100,method,"HELD",now+900000L,o.endTime,contact,email,phone,now))
        o.parts.ifEmpty { listOf(o) }.forEach { part ->
            part.inventoryDays.forEach { (product, day) ->
                execSQL("INSERT OR IGNORE INTO room_inventory(product,day,total) VALUES(?,?,?)",arrayOf(product,day.toString(),part.capacity))
                val count = compileStatement("UPDATE room_inventory SET held=held+? WHERE product=? AND day=? AND total-held-booked>=?").use {
                    it.bindLong(1,part.quantity.toLong()); it.bindString(2,product); it.bindString(3,day.toString()); it.bindLong(4,part.quantity.toLong())
                    it.executeUpdateDelete()
                }
                require(count == 1) { "Stok untuk tanggal ini tidak mencukupi. Pilih tanggal atau jumlah lain." }
                execSQL("INSERT INTO inventory_holds(order_id,product,day,quantity) VALUES(?,?,?,?)",arrayOf(id,product,day.toString(),part.quantity))
            }
        }
        travelers.forEach { execSQL("INSERT INTO booking_travelers VALUES(?,?)",arrayOf(id,it)) }
        status(id,"HELD","Pesanan dibuat. Menunggu pembayaran.")
        id
    }

    private fun parse(c: Cursor): LocalOrder {
        fun s(n: String) = c.getString(c.getColumnIndexOrThrow(n))
        fun n(n: String) = c.getLong(c.getColumnIndexOrThrow(n))
        return LocalOrder(s("id"),s("code"),s("title"),s("detail"),s("kind"),LocalDate.parse(s("start")),LocalDate.parse(s("end")),
            n("total"),n("subtotal"),n("discount"),s("status"),s("method"),n("deadline"),n("free_until"),n("fee_pct"),
            s("zone"),s("product"),n("quantity").toInt(),s("promo"),n("unit_price"))
    }

    private fun SQLiteDatabase.find(owner: String,id: String) = rows("SELECT * FROM orders WHERE owner=? AND id=?",owner,id,read=::parse).firstOrNull()
    fun get(owner: String,id: String) = read { find(owner,id) }
    fun list(owner: String) = read { rows("SELECT * FROM orders WHERE owner=? ORDER BY start,created_at DESC",owner,read=::parse) }

    fun pay(owner: String,id: String): Boolean = transaction {
        val o = find(owner,id) ?: return@transaction false
        if (o.status == "CONFIRMED" || o.status == "COMPLETED") return@transaction true
        if (o.status != "HELD") return@transaction false
        execSQL("INSERT INTO payments VALUES(?,?,?,?)",arrayOf(id,o.method,o.total,clock.millis()))
        moveStock(id,"held=held-?,booked=booked+?")
        status(id,"CONFIRMED","Pembayaran simulasi diterima. E-tiket terbit.")
        true
    }

    /** Ganti metode bayar atau kode promo selama pesanan masih ditahan. */
    fun setPayment(owner: String, id: String, method: String, promo: String): LocalOrder = transaction {
        val o = find(owner,id) ?: error("Pesanan tidak ditemukan.")
        require(o.status == "HELD") { "Waktu pembayaran habis. Cari ulang untuk memesan." }
        val disc = discount(owner, promo.trim().uppercase(), o.subtotal, id)
        execSQL("UPDATE orders SET method=?,promo=?,discount=?,total=? WHERE id=?",
            arrayOf(method,promo.trim().uppercase(),disc,o.subtotal-disc,id))
        requireNotNull(find(owner,id))
    }

    /** Bayar tunai di hotel: stok dikunci, tidak ada catatan pembayaran. */
    fun payAtHotel(owner: String, id: String): Boolean = transaction {
        val o = find(owner,id) ?: return@transaction false
        if (o.status == "CONFIRMED") return@transaction true
        if (o.status != "HELD") return@transaction false
        moveStock(id,"held=held-?,booked=booked+?")
        status(id,"CONFIRMED","Pesanan tunai diajukan. Bayar di resepsionis saat check-in.")
        true
    }

    fun cancel(owner: String,id: String,expectedFee: Long): Boolean = transaction {
        val o = find(owner,id) ?: return@transaction false
        if (o.status == "CANCELLED") return@transaction true
        if (o.status !in setOf("HELD","CONFIRMED")) return@transaction false
        val now = clock.millis()
        val fee = o.fee(now)
        if (fee != expectedFee) return@transaction false
        val paid = rows("SELECT 1 FROM payments WHERE order_id=?",id) { 1 }.isNotEmpty()
        if (o.status == "HELD") moveStock(id,"held=held-?") else {
            moveStock(id,"booked=booked-?")
            if (paid) execSQL("INSERT INTO refunds VALUES(?,?,?,?)",arrayOf(id,o.total-fee,fee,now))
        }
        status(id,"CANCELLED", when {
            o.status == "HELD" -> "Tagihan dibatalkan"
            paid -> "Pesanan dibatalkan. Refund simulasi selesai."
            else -> "Pesanan tunai dibatalkan. Tidak ada dana yang perlu dikembalikan."
        })
        true
    }

    fun refund(owner: String,id: String) = read {
        rows("SELECT r.amount,r.fee FROM refunds r JOIN orders o ON o.id=r.order_id WHERE o.owner=? AND o.id=?",owner,id) { it.getLong(0) to it.getLong(1) }.firstOrNull()
    }

    fun events(owner: String,id: String? = null): List<LocalEvent> = read {
        val where = if (id == null) "" else " AND o.id=?"
        val params = if (id == null) arrayOf(owner) else arrayOf(owner,id)
        rows("SELECT o.id,o.title,h.message,h.time,o.zone,h.id,o.code,o.total FROM orders o JOIN status_history h ON h.order_id=o.id WHERE owner=?" + where + " ORDER BY h.id DESC",*params) {
            LocalEvent(it.getString(0),it.getString(1),it.getString(2),it.getLong(3),it.getString(4),
                it.getLong(5),it.getString(6),it.getLong(7))
        }
    }

    fun names(owner: String,id: String) = read {
        rows("SELECT t.name FROM booking_travelers t JOIN orders o ON o.id=t.order_id WHERE o.owner=? AND o.id=? ORDER BY t.rowid",owner,id) { it.getString(0) }
    }

    fun review(owner: String,id: String,score: Int,body: String,photo: String): Boolean = transaction {
        val o = find(owner,id) ?: return@transaction false
        if (o.status != "COMPLETED" || !o.kind.equals("hotel",true) || score !in 1..10 || body.isBlank()) return@transaction false
        compileStatement("INSERT OR IGNORE INTO reviews VALUES(?,?,?,?)").use {
            it.bindString(1,id); it.bindLong(2,score.toLong()); it.bindString(3,body); it.bindString(4,photo)
            it.executeInsert() != -1L
        }
    }

    fun reviews(owner: String) = read {
        rows("SELECT r.order_id,o.title,r.score,r.body,r.photo FROM reviews r JOIN orders o ON o.id=r.order_id WHERE o.owner=? ORDER BY r.rowid DESC",owner) {
            LocalReview(it.getString(0),it.getString(1),it.getInt(2),it.getString(3),it.getString(4))
        }
    }

    fun productReviews(product: String) = read {
        rows("""SELECT r.score,r.body FROM reviews r JOIN orders o ON o.id=r.order_id
            WHERE o.product=? OR substr(o.product,1,length(?)+1)=? || ':' ORDER BY r.rowid DESC""", product,product,product) {
            it.getInt(0) to it.getString(1)
        }
    }

    fun anonymize(owner: String) = transaction {
        rows("SELECT id,status FROM orders WHERE owner=?",owner) { it.getString(0) to it.getString(1) }.forEach { (id,state) ->
            if (state == "HELD") { moveStock(id,"held=held-?"); status(id,"CANCELLED","Akun dihapus") }
            execSQL("DELETE FROM reviews WHERE order_id=?",arrayOf(id))
            execSQL("DELETE FROM booking_travelers WHERE order_id=?",arrayOf(id))
        }
        execSQL("UPDATE orders SET owner=?,contact='',email='',phone='' WHERE owner=?",arrayOf("anon-"+UUID.randomUUID(),owner))
    }
}
