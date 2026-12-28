package com.holiday.travel

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.Callable
import java.util.concurrent.Executors

@RunWith(AndroidJUnit4::class)
class BookingStoreTest {
    private val time = object : Clock() {
        var now = Instant.parse("2027-01-04T02:00:00Z")
        override fun instant() = now
        override fun getZone() = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = Clock.fixed(now, zone)
    }
    private lateinit var store: BookingStore
    private val checkIn = LocalDate.of(2027, 1, 10)
    private val offer = BookingOffer(
        "h1:r1", "hotel", "Hotel uji", "Kamar uji",
        checkIn, checkIn.plusDays(2), 500_000L, capacity = 1, zoneId = "Asia/Makassar"
    )

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        store = BookingStore(context, databaseName = null, clock = time)
    }

    @After
    fun close() = store.close()

    private fun hold(
        key: String = "request-1",
        product: BookingOffer = offer,
        promo: String = ""
    ) = store.hold("owner", key, product, "Tamu", "test@example.com", "0800000000", listOf("Tamu"), "QRIS", promo)

    @Test
    fun oneRoomCanOnlyBeReservedOnceUnderContention() {
        val workers = Executors.newFixedThreadPool(12)
        try {
            val requests = (1..100).map { request ->
                Callable {
                    try {
                        hold("request-" + request)
                        true
                    } catch (_: IllegalArgumentException) {
                        false
                    }
                }
            }
            assertEquals(1, workers.invokeAll(requests).count { it.get() })
            assertEquals(1, store.list("owner").size)
            assertEquals(0, store.available(offer))
        } finally {
            workers.shutdownNow()
        }
    }

    @Test
    fun partialHoldRollsBackAndDepartureDayStaysFree() {
        hold(product = offer.copy(start = checkIn.plusDays(1)))
        val error = runCatching { hold("other") }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
        assertEquals(1, store.list("owner").size)
        assertEquals(1, store.available(offer.copy(end = checkIn.plusDays(1))))
        assertEquals(1, store.available(offer.copy(start = offer.end, end = offer.end.plusDays(1))))
    }

    @Test
    fun paymentAndRefundDoNotDuplicateOnRetries() {
        val id = hold(promo = "LIBURAN10")
        assertEquals(id, hold(promo = "LIBURAN10"))
        repeat(5) { assertTrue(store.pay("owner", id)) }
        val order = requireNotNull(store.get("owner", id))
        assertEquals(1_000_000L, order.subtotal)
        assertEquals(900_000L, order.total)
        assertEquals(2, store.events("owner", id).size)
        assertFalse(store.cancel("owner", id, 1L))
        repeat(5) { assertTrue(store.cancel("owner", id, 0L)) }
        assertEquals(900_000L to 0L, store.refund("owner", id))
        assertEquals(3, store.events("owner", id).size)
        assertEquals(1, store.available(offer))
        assertFalse(store.pay("owner", id))
    }

    @Test
    fun cancellationQuoteUsesPropertyTimeAndRequiresReconfirmation() {
        val id = hold()
        assertTrue(store.pay("owner", id))
        val paid = requireNotNull(store.get("owner", id))
        time.now = Instant.parse("2027-01-08T15:59:59Z")
        assertEquals(0L, paid.fee(time.millis()))
        time.now = time.now.plusSeconds(1)
        assertEquals(250_000L, paid.fee(time.millis()))
        assertFalse(store.cancel("owner", id, 0L))
        assertTrue(store.cancel("owner", id, 250_000L))
        assertEquals(750_000L to 250_000L, store.refund("owner", id))
    }

    @Test
    fun holdExpiresAtFifteenMinutesAndReleasesEveryNight() {
        val id = hold()
        time.now = time.now.plusSeconds(899)
        assertEquals(0, store.available(offer))
        time.now = time.now.plusSeconds(1)
        assertFalse(store.pay("owner", id))
        assertEquals("EXPIRED", store.get("owner", id)?.status)
        assertEquals(1, store.available(offer))
        assertNotNull(hold("again"))
    }

    @Test
    fun privateDataAndOperationsAreScopedToTheOwner() {
        val id = hold()
        assertTrue(store.list("other").isEmpty())
        assertNull(store.get("other", id))
        assertTrue(store.names("other", id).isEmpty())
        assertTrue(store.events("other", id).isEmpty())
        assertFalse(store.pay("other", id))
        assertFalse(store.cancel("other", id, 0L))
        assertNull(store.refund("other", id))
        store.anonymize("owner")
        assertEquals(1, store.available(offer))
        assertNull(store.get("owner", id))
    }

    @Test
    fun onlyCompletedHotelStaysAcceptOneReview() {
        val id = hold()
        assertTrue(store.pay("owner", id))
        assertFalse(store.review("owner", id, 9, "Bersih", ""))
        time.now = Instant.ofEpochMilli(offer.endTime)
        assertFalse(store.review("other", id, 9, "Bersih", ""))
        assertFalse(store.review("owner", id, 11, "Bersih", ""))
        assertTrue(store.review("owner", id, 9, "Bersih", ""))
        assertFalse(store.review("owner", id, 10, "Ulangan", ""))
        assertEquals(listOf(9 to "Bersih"), store.productReviews("h1"))
    }

    @Test
    fun returnFlightReservesTheReverseRoute() {
        val flight = offer.copy(
            productId = "flight:CGK:DPS", kind = "pesawat", returnTrip = true, returnProductId = "flight:DPS:CGK"
        )
        val outbound = flight.copy(returnTrip = false, start = flight.end)
        val inbound = outbound.copy(productId = flight.returnProductId)
        val id = hold(product = flight)
        assertEquals(1, store.available(outbound))
        assertEquals(0, store.available(inbound))
        assertTrue(store.cancel("owner", id, 0L))
        assertEquals(1, store.available(inbound))
    }

    @Test
    fun promoRunsOutPerAccountAndCancellationReturnsIt() {
        fun use(n: Int) = hold("promo-$n", offer.copy(productId = "h$n:r1"), "HEMAT50")
        val ids = (1..PROMO_LIMIT).map(::use)
        assertEquals(0, store.promoLeft("owner")["HEMAT50"])
        assertEquals(PROMO_LIMIT, store.promoLeft("other")["HEMAT50"])
        assertTrue(runCatching { use(9) }.exceptionOrNull() is IllegalArgumentException)
        // Pesanan yang sudah memakai jatah terakhir tetap bisa dilanjutkan ke pembayaran.
        assertEquals(50_000L, store.previewPromo("owner", ids.last(), "HEMAT50", 1_000_000L))
        assertEquals(50_000L, store.setPayment("owner", ids.last(), "QRIS", "HEMAT50").discount)
        assertTrue(store.cancel("owner", ids.first(), 0L))
        assertEquals(1, store.promoLeft("owner")["HEMAT50"])
        assertNotNull(use(9))
    }

    @Test
    fun packageHoldsAndReleasesHotelFlightAndTrainTogether() {
        val catalog = Catalog(InstrumentationRegistry.getInstrumentation().targetContext)
        val pack = catalog.tripPackages(checkIn, checkIn.plusDays(2), 3).first().rate.offer
        val (flight, hotel, train) = pack.parts
        assertEquals(listOf("pesawat", "hotel", "kereta"), pack.parts.map { it.kind })
        assertEquals(listOf(3, 2, 3), pack.parts.map { it.quantity })
        assertEquals(checkIn.plusDays(2), train.start)
        assertEquals(flight.subtotal + hotel.subtotal + train.subtotal, pack.subtotal)
        val before = pack.parts.map(store::available)
        fun book(key: String) = store.hold("owner", key, pack, "Tamu", "test@example.com", "0800000000", listOf("A", "B", "C"), "QRIS", "")
        val id = book("paket-1")
        assertEquals(before.zip(pack.parts) { left, part -> left - part.quantity }, pack.parts.map(store::available))
        // Kamar tinggal satu: paket kedua gagal utuh tanpa menahan kursi.
        assertEquals(0, store.available(pack))
        val held = pack.parts.map(store::available)
        assertTrue(runCatching { book("paket-2") }.exceptionOrNull() is IllegalArgumentException)
        assertEquals(held, pack.parts.map(store::available))
        assertTrue(store.pay("owner", id))
        assertTrue(store.cancel("owner", id, 0L))
        assertEquals(before, pack.parts.map(store::available))
    }

    @Test
    fun upgradingAnOldDatabaseKeepsOrdersAndAppliesThePromoLimit() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "upgrade-test.db"
        context.deleteDatabase(name)
        try {
            BookingStore(context, name, time).use { old ->
                old.hold("owner", "lama", offer, "Tamu", "test@example.com", "0800000000", listOf("Tamu"), "QRIS", "HEMAT50")
                old.writableDatabase.execSQL("UPDATE promos SET quota=100")
                old.writableDatabase.version = 2
            }
            BookingStore(context, name, time).use { new ->
                assertEquals(1, new.list("owner").size)
                assertEquals(PROMO_LIMIT - 1, new.promoLeft("owner")["HEMAT50"])
            }
        } finally { context.deleteDatabase(name) }
    }
}
