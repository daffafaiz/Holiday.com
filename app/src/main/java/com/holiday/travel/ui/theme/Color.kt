package com.holiday.travel.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Palet utama Holiday.com: Biru Langit (#2C99D5) + Putih (#F8FAFC)
 * dengan aksen Merah Scarlet (#E92E33) khusus promo, diskon, dan urgensi.
 */
class HolidayPalette(val dark: Boolean) {
    val DeepFill = Color(0xFF176FA3)
    val PromoText = if (dark) Color(0xFFFF989F) else Color(0xFFE92E33)
    val Deep = if (dark) Color(0xFF89D4FF) else DeepFill          // biru langit gelap: aksen teks harga, hover/tekan, gradasi
    val Brand = if (dark) Color(0xFF1573A9) else Color(0xFF2C99D5)         // biru langit utama: tombol utama, header, tab aktif
    val BrandText = if (dark) Deep else Brand
    val OnBrand = Color(0xFFFFFFFF)
    val Sky = Color(0xFF56B4E9)           // biru langit cerah: highlight dan kilau kaca
    val Mist = if (dark) Color(0xFF163854) else Color(0xFFE6F4FC)          // biru langit lembut: wadah sekunder / pilihan aktif
    val OnMist = if (dark) Color(0xFFC7EAFF) else Color(0xFF0E4D75)
    val Promo = if (dark) Color(0xFFBD2736) else Color(0xFFE92E33)         // merah scarlet: promo, diskon, flash deal, urgensi
    val OnPromo = Color(0xFFFFFFFF)
    val PromoSoft = if (dark) Color(0xFF492331) else Color(0xFFFFEBEC)     // merah lembut: latar kartu promo / lencana diskon
    val OnPromoSoft = if (dark) Color(0xFFFFC0C4) else Color(0xFFB91C1C)
    val Sand = Color(0xFFF59E0B)          // amber hangat: status menunggu pembayaran
    val OnSand = Color(0xFFFFFFFF)
    val SandSoft = if (dark) Color(0xFF422F15) else Color(0xFFFEF3C7)
    val OnSandSoft = if (dark) Color(0xFFFFDC9B) else Color(0xFF92400E)
    val Success = if (dark) Color(0xFF52DCAB) else Color(0xFF0F8A5F)
    val Warning = if (dark) Color(0xFFFFBF59) else Color(0xFFD97706)
    val Error = if (dark) Color(0xFFFF9898) else Color(0xFFDC2626)
    val OnError = if (dark) Color(0xFF40000A) else OnBrand
    val ErrorSoft = if (dark) Color(0xFF49232B) else Color(0xFFFEE2E2)
    val OnErrorSoft = if (dark) Color(0xFFFFD1D1) else Color(0xFF991B1B)
    val Background = if (dark) Color(0xFF0B1220) else Color(0xFFF8FAFC)    // putih bersih latar halaman
    val Surface = if (dark) Color(0xFF141F30) else Color(0xFFFFFFFF)       // putih murni untuk kartu
    val SurfaceLow = if (dark) Color(0xFF1D2B40) else Color(0xFFF1F5F9)
    val SurfaceHigh = if (dark) Color(0xFF293B52) else Color(0xFFE2E8F0)
    val Ink = if (dark) Color(0xFFF1F5F9) else Color(0xFF0F172A)           // teks utama gelap bersih
    val InkMuted = if (dark) Color(0xFFB4C5DA) else Color(0xFF52667A)      // teks sekunder
    val Outline = if (dark) Color(0xFF8298B2) else Color(0xFF94A3B8)
    val OutlineSoft = if (dark) Color(0xFF354961) else Color(0xFFD8E4EE)
    val WaveLight = if (dark) Color(0xFF1C425E) else Color(0xFFBAE6FD)
    val WaveMid = if (dark) Color(0xFF276489) else Color(0xFF7DD3FC)
}
