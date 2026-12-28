package com.holiday.travel

import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToLong

internal val JSONObject.code: String get() = getString("id")
internal val JSONObject.displayName: String get() = getString("n")
internal val facilities = linkedMapOf(
    "wifi" to "Wi-Fi", "kolam" to "Kolam renang", "sarapan" to "Sarapan",
    "parkir" to "Parkir", "gym" to "Pusat kebugaran", "ac" to "AC", "kulkas" to "Kulkas"
)
internal val JSONObject.amenities: List<String> get() {
    val values = getJSONArray("f")
    return List(values.length()) { values.getString(it) }
}

internal fun String.localZone() = when (this) {
    "lbj", "ubd", "DPS", "LBJ" -> "Asia/Makassar"
    else -> "Asia/Jakarta"
}

/** Faktor harga dinamis berdasarkan hari dalam seminggu & musim liburan agar kalender dan hasil pencarian sinkron. */
internal fun datePriceFactor(day: LocalDate): Double {
    val dowFactor = when (day.dayOfWeek) {
        DayOfWeek.TUESDAY -> 0.86
        DayOfWeek.WEDNESDAY -> 0.89
        DayOfWeek.MONDAY -> 0.96
        DayOfWeek.THURSDAY -> 0.98
        DayOfWeek.FRIDAY -> 1.10
        DayOfWeek.SATURDAY -> 1.18
        DayOfWeek.SUNDAY -> 1.14
    }
    val holidayBoost = when {
        day.monthValue == 12 && day.dayOfMonth in 22..31 -> 1.14
        day.monthValue == 1 && day.dayOfMonth in 1..4 -> 1.12
        day.monthValue in 6..7 -> 1.06
        else -> 1.0
    }
    val microWave = when (day.dayOfMonth % 4) {
        0 -> 0.98
        1 -> 1.00
        2 -> 1.03
        else -> 0.97
    }
    return dowFactor * holidayBoost * microWave
}

/** Faktor jarak rute untuk tiket pesawat/kereta. */
internal fun routePriceFactor(origin: String, dest: String): Double {
    val pair = setOf(origin, dest)
    return when {
        "LBJ" in pair -> 1.24
        "DPS" in pair && "CGK" in pair -> 1.05
        "DPS" in pair && "BDO" in pair -> 1.02
        "DPS" in pair && "SUB" in pair -> 0.74
        "DPS" in pair && "YIA" in pair -> 0.82
        "CGK" in pair && "SUB" in pair -> 0.94
        "CGK" in pair && "YIA" in pair -> 0.80
        "CGK" in pair && "BDO" in pair -> 0.68
        "GMR" in pair && "BD" in pair -> 0.68
        "GMR" in pair && "YK" in pair -> 0.95
        "GMR" in pair && "SGU" in pair -> 1.18
        "GMR" in pair && "ML" in pair -> 1.24
        "YK" in pair && "SGU" in pair -> 0.76
        "SGU" in pair && "ML" in pair -> 0.58
        else -> 1.0
    }
}

private fun roundTo5k(amount: Double): Long =
    ((amount / 5_000.0).roundToLong() * 5_000L).coerceAtLeast(50_000L)

internal fun hotelNightPrice(hotel: JSONObject, day: LocalDate): Long =
    roundTo5k(hotel.getLong("h") * datePriceFactor(day))

internal fun roomNightPrice(hotel: JSONObject, room: JSONObject, day: LocalDate): Long {
    val base = BigDecimal.valueOf(hotel.getLong("h")).multiply(room.getString("m").toBigDecimal())
        .setScale(-3, RoundingMode.HALF_UP).toDouble()
    return roundTo5k(base * datePriceFactor(day))
}

internal fun ticketFareOn(
    ticket: JSONObject,
    type: String,
    origin: String,
    dest: String,
    cabinName: String,
    day: LocalDate
): Long {
    val base = ticket.getLong("h")
    val cabinBase = if (type == "pesawat" && cabinName == "Bisnis") base * 2 else base
    return roundTo5k(cabinBase * routePriceFactor(origin, dest) * datePriceFactor(day))
}

internal data class Rate(val offer: BookingOffer, val left: Int, val room: JSONObject? = null) {
    val available get() = left >= offer.quantity
}

internal data class ResultItem(val product: JSONObject, val rates: List<Rate>) {
    val cheapest get() = rates.minBy { it.offer.subtotal }
}

internal fun Search.roomOffer(hotel: JSONObject, room: JSONObject): BookingOffer {
    val nightCount = nights.toInt()
    val nightlyPrices = List(nightCount) { roomNightPrice(hotel, room, start.plusDays(it.toLong())) }
    val firstNightPrice = nightlyPrices.first()
    val totalForAllRooms = nightlyPrices.sum() * rooms.toLong()
    return BookingOffer(
        productId = hotel.code + ":" + room.code,
        kind = "hotel", title = hotel.displayName,
        detail = "${room.displayName} · $rooms kamar · $nights malam · ${adults + children} tamu",
        start = start, end = end, unitPrice = firstNightPrice, quantity = rooms,
        travelerCount = 1, capacity = room.getInt("sisa"), zoneId = hotel.getString("k").localZone(),
        freeCancellation = room.getBoolean("batal"),
        customSubtotal = totalForAllRooms
    )
}

internal fun Search.ticketClass(ticket: JSONObject): String =
    if (kind == "Pesawat" && cabin == "Bisnis") "Bisnis" else ticket.getString("kls")

internal fun Search.ticketOffer(ticket: JSONObject): BookingOffer {
    val cabinName = ticketClass(ticket)
    val type = kind.lowercase()
    val departFare = ticketFareOn(ticket, type, origin, dest, cabinName, start)
    val returnFare = if (roundTrip) ticketFareOn(ticket, type, dest, origin, cabinName, end) else null
    val travelers = adults + children + babies
    val itinerary = if (roundTrip) "$origin ke $dest (PP)" else "$origin ke $dest"
    val schedule = ticket.getString("j") + " – " + ticket.getString("t") +
        (if (ticket.optInt("esok") == 1) " (+1 hari)" else "")
    val babyText = if (babies > 0) " · $babies bayi tanpa kursi" else ""
    return BookingOffer(
        productId = "$type:${ticket.code}:$origin:$dest:$cabinName",
        kind = type, title = "${ticket.displayName} · $itinerary",
        detail = "${ticket.getString("k")} · $schedule · $cabinName$babyText",
        start = start, end = if (roundTrip) end else start.plusDays(ticket.optLong("esok")),
        unitPrice = departFare,
        quantity = adults + children, travelerCount = travelers, capacity = ticket.optInt("sisa", 24),
        zoneId = origin.localZone(), freeCancellation = true, returnTrip = roundTrip,
        returnProductId = "$type:${ticket.code}:$dest:$origin:$cabinName",
        returnUnitPrice = returnFare
    )
}

/** Satu paket: pergi naik pesawat, menginap, pulang naik kereta. Harganya jumlah ketiga bagian. */
internal data class TripPackage(val city: String, val hotel: JSONObject, val flight: JSONObject, val rate: Rate)

private class PackagePlan(val city: String, val airport: String, val station: String, val hotel: String, val flight: String, val train: String)

// Hanya kota yang punya bandara, stasiun, dan hotel di katalog.
private val packagePlans = listOf(
    PackagePlan("yog", "YIA", "YK", "h7", "p2", "k3"),
    PackagePlan("sby", "SUB", "SGU", "h13", "p2", "k1"),
    PackagePlan("bdg", "BDO", "BD", "h10", "p2", "k2"),
)

internal fun Catalog.tripPackages(start: LocalDate, end: LocalDate, people: Int): List<TripPackage> {
    val room = rooms.first { it.code == "r2" }
    val roomCount = (people + room.getInt("max") - 1) / room.getInt("max")
    return packagePlans.map { plan ->
        val hotel = requireNotNull(hotelById(plan.hotel))
        val flight = tickets("pesawat").first { it.code == plan.flight }
        val train = tickets("kereta").first { it.code == plan.train }
        val trip = Search(start = start, end = end, adults = people, rooms = roomCount)
        val parts = listOf(
            trip.copy(kind = "Pesawat", origin = "CGK", dest = plan.airport).ticketOffer(flight),
            trip.copy(kind = "Hotel", city = plan.city).roomOffer(hotel, room),
            trip.copy(kind = "Kereta", origin = plan.station, dest = "GMR", start = end).ticketOffer(train),
        )
        val total = parts.sumOf { it.subtotal }
        val offer = BookingOffer(
            productId = "paket:${plan.city}", kind = "paket",
            title = "Paket ${city(plan.city).displayName} · ${trip.nights + 1} hari ${trip.nights} malam",
            detail = "Pergi ${flight.displayName} ${flight.getString("k")}, ${flight.getString("j")} · " +
                "${hotel.displayName}, ${room.displayName}, $roomCount kamar · " +
                "Pulang ${train.displayName}, ${train.getString("j")}",
            start = start, end = end, unitPrice = total, travelerCount = people, parts = parts
        )
        TripPackage(plan.city, hotel, flight, Rate(offer, 0))
    }
}
