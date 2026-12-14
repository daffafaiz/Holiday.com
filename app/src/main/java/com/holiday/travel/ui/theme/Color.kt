package com.holiday.travel.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Palet utama Holiday.com: Biru Langit (#2C99D5) + Putih (#F8FAFC)
 * dengan aksen Merah Scarlet (#E92E33) khusus promo, diskon, dan urgensi.
 */
object HolidayColors {
    val Deep = Color(0xFF176FA3)          // biru langit gelap: aksen teks harga, hover/tekan, gradasi
    val Brand = Color(0xFF2C99D5)         // biru langit utama: tombol utama, header, tab aktif
    val OnBrand = Color(0xFFFFFFFF)
    val Sky = Color(0xFF56B4E9)           // biru langit cerah: highlight dan kilau kaca
    val Mist = Color(0xFFE6F4FC)          // biru langit lembut: wadah sekunder / pilihan aktif
    val OnMist = Color(0xFF0E4D75)
    val Promo = Color(0xFFE92E33)         // merah scarlet: promo, diskon, flash deal, urgensi
    val OnPromo = Color(0xFFFFFFFF)
    val PromoSoft = Color(0xFFFFEBEC)     // merah lembut: latar kartu promo / lencana diskon
    val OnPromoSoft = Color(0xFFB91C1C)
    val Sand = Color(0xFFF59E0B)          // amber hangat: status menunggu pembayaran
    val OnSand = Color(0xFFFFFFFF)
    val SandSoft = Color(0xFFFEF3C7)
    val OnSandSoft = Color(0xFF92400E)
    val Success = Color(0xFF0F8A5F)
    val Warning = Color(0xFFD97706)
    val Error = Color(0xFFDC2626)
    val ErrorSoft = Color(0xFFFEE2E2)
    val OnErrorSoft = Color(0xFF991B1B)
    val Background = Color(0xFFF8FAFC)    // putih bersih latar halaman
    val Surface = Color(0xFFFFFFFF)       // putih murni untuk kartu
    val SurfaceLow = Color(0xFFF1F5F9)
    val SurfaceHigh = Color(0xFFE2E8F0)
    val Ink = Color(0xFF0F172A)           // teks utama gelap bersih
    val InkMuted = Color(0xFF52667A)      // teks sekunder
    val Outline = Color(0xFF94A3B8)
    val OutlineSoft = Color(0xFFD8E4EE)
    val WaveLight = Color(0xFFBAE6FD)
    val WaveMid = Color(0xFF7DD3FC)
}
