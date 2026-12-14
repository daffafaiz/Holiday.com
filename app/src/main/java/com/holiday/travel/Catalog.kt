package com.holiday.travel

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

internal val indo = Locale.forLanguageTag("id-ID")
internal fun money(n: Long) = "Rp" + NumberFormat.getIntegerInstance(indo).format(n)
internal fun shortDate(day: LocalDate) = day.format(DateTimeFormatter.ofPattern("d MMM", indo))
internal fun JSONArray.objects() = List(length()) { getJSONObject(it) }

internal class Catalog(context: Context) {
    private val raw = JSONObject(context.assets.open("catalog.json").bufferedReader().use { it.readText() })
    val cities = raw.getJSONArray("cities").objects()
    val hotels = raw.getJSONArray("hotels").objects()
    val rooms = raw.getJSONArray("rooms").objects()
    val airports = raw.getJSONArray("airports").objects()
    val stations = raw.getJSONArray("stations").objects()
    val reviews = raw.getJSONArray("reviews").objects()
    private val cityById = cities.associateBy { it.getString("id") }
    private val hotelById = hotels.associateBy { it.getString("id") }
    private val hotelCountMap = hotels.groupingBy { it.getString("k") }.eachCount()
    val popularHotels = hotels.sortedByDescending { it.getInt("ul") }.take(4)
    val popularCities = cities.filter { (hotelCountMap[it.getString("id")] ?: 0) > 0 }
    private val ticketsByKind: Map<String, List<JSONObject>> = mapOf(
        "pesawat" to raw.getJSONObject("tickets").getJSONArray("pesawat").objects(),
        "kereta" to raw.getJSONObject("tickets").getJSONArray("kereta").objects(),
    )
    val allDrawableIds = listOf(
        R.drawable.sawah, R.drawable.pantai, R.drawable.pesawat_hero, R.drawable.candi,
        R.drawable.gunung, R.drawable.kota, R.drawable.kolam, R.drawable.vila,
        R.drawable.hotel_kota, R.drawable.kamar, R.drawable.resto, R.drawable.surabaya, R.drawable.malang,
        R.drawable.pesawat_garuda, R.drawable.pesawat_batik, R.drawable.pesawat_lion, R.drawable.pesawat_citilink,
        R.drawable.pesawat_sriwijaya, R.drawable.pesawat_singapore, R.drawable.pesawat_airasia, R.drawable.pesawat_superair,
        R.drawable.kereta_argo, R.drawable.kereta_eksekutif, R.drawable.kereta_ekonomi
    )
    fun tickets(kind: String) = ticketsByKind[kind.lowercase()].orEmpty()
    fun city(id: String) = cityById[id] ?: cities.first()
    fun hotelById(id: String) = hotelById[id]
    fun hotelCount(cityId: String) = hotelCountMap[cityId] ?: 0
    fun picture(scene: String) = when (scene) {
        "laut" -> R.drawable.pantai
        "kolam" -> R.drawable.kolam
        "sawah" -> R.drawable.sawah
        "candi" -> R.drawable.candi
        "kota" -> R.drawable.kota
        "surabaya" -> R.drawable.surabaya
        "malang" -> R.drawable.malang
        "kamar" -> R.drawable.kamar
        "resto" -> R.drawable.resto
        "vila" -> R.drawable.vila
        "hotel_kota" -> R.drawable.hotel_kota
        "pesawat_hero" -> R.drawable.pesawat_hero
        "pesawat_garuda" -> R.drawable.pesawat_garuda
        "pesawat_batik" -> R.drawable.pesawat_batik
        "pesawat_lion" -> R.drawable.pesawat_lion
        "pesawat_citilink" -> R.drawable.pesawat_citilink
        "pesawat_sriwijaya" -> R.drawable.pesawat_sriwijaya
        "pesawat_singapore" -> R.drawable.pesawat_singapore
        "pesawat_airasia" -> R.drawable.pesawat_airasia
        "pesawat_superair" -> R.drawable.pesawat_superair
        "kereta_argo" -> R.drawable.kereta_argo
        "kereta_eksekutif" -> R.drawable.kereta_eksekutif
        "kereta_ekonomi" -> R.drawable.kereta_ekonomi
        else -> R.drawable.gunung
    }
}

internal data class Search(
    val kind: String = "Hotel", val city: String = "ubd", val origin: String = "CGK", val dest: String = "DPS",
    val start: LocalDate = LocalDate.now().plusDays(1), val end: LocalDate = start.plusDays(1),
    val adults: Int = 2, val children: Int = 0, val babies: Int = 0, val rooms: Int = 1,
    val roundTrip: Boolean = false, val cabin: String = "Semua kelas", val hotelId: String = ""
) {
    val hotel get() = kind == "Hotel"
    val datedReturn get() = hotel || roundTrip
    val nights get() = (end.toEpochDay() - start.toEpochDay()).coerceAtLeast(1)
    fun encode() = JSONObject().apply {
        put("kind", kind); put("city", city); put("origin", origin); put("dest", dest); put("start", start.toString())
        put("end", end.toString()); put("adults", adults); put("children", children); put("babies", babies)
        put("rooms", rooms); put("round", roundTrip); put("cabin", cabin); put("hotel", hotelId)
    }.toString()
    companion object {
        fun decode(raw: String): Search {
            val o = JSONObject(raw)
            val start = maxOf(LocalDate.now(), LocalDate.parse(o.getString("start")))
            return Search(
                o.getString("kind"), o.getString("city"), o.getString("origin"), o.getString("dest"),
                start, maxOf(start.plusDays(1), LocalDate.parse(o.getString("end"))), o.getInt("adults"), o.getInt("children"),
                o.getInt("babies"), o.getInt("rooms"), o.getBoolean("round"), o.getString("cabin"), o.optString("hotel")
            )
        }
    }
}

internal fun score(value: Double) = String.format(indo, "%.1f", value)

/** Format ringkas untuk kalender dan pin peta: 890rb atau 1,15jt. */
internal fun thousands(n: Long): String = when {
    n >= 1_000_000L -> {
        val jt = n / 1_000_000.0
        val formatted = String.format(indo, "%.2f", jt).trimEnd('0').trimEnd(',')
        "${formatted}jt"
    }
    else -> "${n / 1000}rb"
}

internal fun dateRange(a: LocalDate, b: LocalDate): String = when {
    a == b -> a.format(DateTimeFormatter.ofPattern("d MMM yyyy", indo))
    a.month == b.month && a.year == b.year -> "${a.dayOfMonth}–" + b.format(DateTimeFormatter.ofPattern("d MMM yyyy", indo))
    else -> shortDate(a) + " – " + b.format(DateTimeFormatter.ofPattern("d MMM yyyy", indo))
}

internal val JSONObject.isHotel get() = has("k") && has("area")
