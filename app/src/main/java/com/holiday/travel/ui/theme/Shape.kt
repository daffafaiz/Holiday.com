package com.holiday.travel.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Skala radius Stitch: sm 8, default 12, md 16, lg 20, xl 24, 2xl 28. */
object Radius {
    val Sm = RoundedCornerShape(8.dp)      // badge skor, logo kecil
    val Md = RoundedCornerShape(16.dp)     // kolom isian, ubin foto kecil
    val Lg = RoundedCornerShape(20.dp)     // thumbnail galeri
    val Xl = RoundedCornerShape(24.dp)     // kartu
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val Pill = RoundedCornerShape(50)      // tombol dan tab: satu-satunya bentuk kapsul
}

val HolidayShapes = Shapes(
    extraSmall = Radius.Sm,
    small = RoundedCornerShape(12.dp),
    medium = Radius.Md,
    large = Radius.Xl,
    extraLarge = RoundedCornerShape(28.dp),
)

/** Skala jarak (dp). Tepi halaman 20. */
object Space {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 20.dp
    val Xxl = 24.dp
    val Section = 32.dp
    val Page = 20.dp
}
