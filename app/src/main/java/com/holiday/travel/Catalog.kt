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
internal data class HotelPhoto(val image: Int, val title: String)

private val hotelPhotos = mapOf(
    "h1" to listOf(
        HotelPhoto(R.drawable.stay_2506988, "Resor tepi laut"),
        HotelPhoto(R.drawable.stay_262048, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_1358912, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_1080721, "Dapur"),
        HotelPhoto(R.drawable.stay_261181, "Kolam renang"),
    ),
    "h2" to listOf(
        HotelPhoto(R.drawable.stay_2102587, "Pondok"),
        HotelPhoto(R.drawable.stay_271643, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_1910472, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_1599791, "Dapur"),
    ),
    "h3" to listOf(
        HotelPhoto(R.drawable.stay_258154, "Hotel saat senja"),
        HotelPhoto(R.drawable.stay_237371, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_6585601, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_2635038, "Dapur"),
        HotelPhoto(R.drawable.stay_2034335, "Kolam renang"),
    ),
    "h4" to listOf(
        HotelPhoto(R.drawable.stay_271618, "Kamar standar"),
        HotelPhoto(R.drawable.stay_210604, "Pilihan kamar"),
        HotelPhoto(R.drawable.stay_1457847, "Kamar mandi"),
    ),
    "h5" to listOf(
        HotelPhoto(R.drawable.stay_2480608, "Vila"),
        HotelPhoto(R.drawable.stay_2082087, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_6585758, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_2062426, "Dapur"),
        HotelPhoto(R.drawable.stay_189296, "Kolam renang"),
    ),
    "h6" to listOf(
        HotelPhoto(R.drawable.stay_261101, "Taman tropis"),
        HotelPhoto(R.drawable.stay_279746, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_2079698, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_3214064, "Dapur"),
        HotelPhoto(R.drawable.stay_261105, "Kolam renang"),
    ),
    "h7" to listOf(
        HotelPhoto(R.drawable.stay_2869215, "Lobi"),
        HotelPhoto(R.drawable.stay_164595, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_6585755, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_262047, "Ruang makan"),
        HotelPhoto(R.drawable.stay_261102, "Kolam renang"),
    ),
    "h8" to listOf(
        HotelPhoto(R.drawable.stay_2029694, "Kamar standar"),
        HotelPhoto(R.drawable.stay_271624, "Pilihan kamar"),
        HotelPhoto(R.drawable.stay_1571462, "Kamar mandi"),
    ),
    "h9" to listOf(
        HotelPhoto(R.drawable.stay_2351649, "Pondok"),
        HotelPhoto(R.drawable.stay_1838554, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_6585757, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_534151, "Dapur"),
    ),
    "h10" to listOf(
        HotelPhoto(R.drawable.stay_271816, "Resepsionis"),
        HotelPhoto(R.drawable.stay_6587907, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_1454805, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_6587908, "Dapur"),
    ),
    "h11" to listOf(
        HotelPhoto(R.drawable.stay_260931, "Lobi"),
        HotelPhoto(R.drawable.stay_1457842, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_6585604, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_1643384, "Dapur"),
        HotelPhoto(R.drawable.stay_2506990, "Kolam renang"),
    ),
    "h12" to listOf(
        HotelPhoto(R.drawable.stay_1029599, "Penginapan"),
        HotelPhoto(R.drawable.stay_1743229, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_1571461, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_2724749, "Dapur"),
    ),
    "h13" to listOf(
        HotelPhoto(R.drawable.stay_260922, "Restoran"),
        HotelPhoto(R.drawable.stay_6782567, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_1454804, "Kamar mandi"),
        HotelPhoto(R.drawable.stay_280232, "Dapur"),
    ),
    "h14" to listOf(
        HotelPhoto(R.drawable.stay_1454806, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_6585765, "Kamar mandi"),
    ),
    "h15" to listOf(
        HotelPhoto(R.drawable.stay_271897, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_271800, "Kamar mandi"),
    ),
    "h16" to listOf(
        HotelPhoto(R.drawable.stay_6585762, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_6316062, "Kamar mandi"),
    ),
    "h17" to listOf(
        HotelPhoto(R.drawable.stay_210265, "Kamar tidur"),
        HotelPhoto(R.drawable.stay_6316064, "Kamar mandi"),
    ),
)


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
    fun cover(hotel: JSONObject): Int =
        hotelPhotos[hotel.getString("id")]?.first()?.image ?: picture(hotel.getString("s"))

    fun gallery(hotel: JSONObject): List<HotelPhoto> =
        hotelPhotos[hotel.getString("id")] ?: listOf(HotelPhoto(cover(hotel), "Penginapan"))

    val homePhotos = listOf(R.drawable.city_ubud, R.drawable.city_labuan_bajo) + popularHotels.take(2).map(::cover)

    fun tickets(kind: String) = ticketsByKind[kind.lowercase()].orEmpty()
    fun city(id: String) = cityById[id] ?: cities.first()
    fun hotelById(id: String) = hotelById[id]
    fun hotelCount(cityId: String) = hotelCountMap[cityId] ?: 0
    fun picture(scene: String) = when (scene) {
        "laut" -> R.drawable.city_labuan_bajo
        "kolam" -> R.drawable.kolam
        "sawah" -> R.drawable.city_ubud
        "candi" -> R.drawable.city_yogyakarta
        "kota" -> R.drawable.city_jakarta
        "surabaya" -> R.drawable.city_surabaya
        "malang" -> R.drawable.city_malang
        "kamar" -> R.drawable.kamar
        "resto" -> R.drawable.resto
        "vila" -> R.drawable.vila
        "hotel_kota" -> R.drawable.hotel_kota
        "pesawat_hero" -> R.drawable.trip_flight
        "kereta_hero" -> R.drawable.trip_train
        "logo_garuda" -> R.drawable.logo_garuda
        "logo_batik" -> R.drawable.logo_batik
        "logo_lion" -> R.drawable.logo_lion
        "logo_citilink" -> R.drawable.logo_citilink
        "logo_sriwijaya" -> R.drawable.logo_sriwijaya
        "logo_singapore" -> R.drawable.logo_singapore
        "logo_airasia" -> R.drawable.logo_airasia
        "logo_superair" -> R.drawable.logo_superair
        "logo_kai" -> R.drawable.logo_kai
        else -> R.drawable.city_bandung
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
