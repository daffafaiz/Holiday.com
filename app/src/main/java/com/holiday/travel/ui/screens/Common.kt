package com.holiday.travel.ui.screens

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import android.app.Activity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.NavController
import com.holiday.travel.HolidayViewModel
import com.holiday.travel.ui.components.LocalManageStatusBar
import com.holiday.travel.ui.components.Tab
import com.holiday.travel.ui.theme.HolidayColors

/** Nama rute. Argumen ditulis di pola, contoh `hotel/{id}`. */
internal object Route {
    const val Splash = "splash"
    const val Onboarding = "perkenalan"
    const val Login = "masuk"
    const val Otp = "otp"
    const val NewProfile = "profil-baru"
    const val Results = "hasil"
    const val Calendar = "kalender"
    const val Map = "peta"
    const val Packages = "paket"
    const val BookingLog = "log-pemesanan"
    const val Booker = "pemesan"
    const val PriceChanged = "harga-berubah"
    const val Timeout = "waktu-habis"
    const val Notifications = "notifikasi"
    const val EditProfile = "ubah-profil"
    const val Travelers = "penumpang"
    const val Settings = "pengaturan"
    const val Security = "keamanan"
    const val Logout = "keluar"
    fun hotel(id: String) = "hotel/$id"
    fun payment(id: String) = "bayar/$id"
    fun instruction(id: String) = "instruksi/$id"
    fun success(id: String) = "sukses/$id"
    fun voucher(id: String) = "voucher/$id"
    fun order(id: String) = "order/$id"
    fun cancel(id: String) = "batal/$id"
    fun review(id: String) = "ulasan/$id"
    fun help(orderId: String = "") = "bantuan?order=$orderId"
}

/** Berpindah antar 5 tab utama secara instan (0ms re-inflation saat sudah di root, pop bersih bila dari layar detail). */
internal fun NavController.openTab(vm: HolidayViewModel, tab: Tab) {
    vm.activeTab = tab
    if (currentDestination?.route != Tab.Home.route) {
        val popped = popBackStack(Tab.Home.route, inclusive = false)
        if (!popped) {
            navigate(Tab.Home.route) {
                popUpTo(graph.id) { inclusive = true; saveState = false }
                launchSingleTop = true
                restoreState = false
            }
        }
    }
}

/** Masuk ke aplikasi utama: tumpukan layar dikosongkan total, Beranda jadi akar bersih. */
internal fun NavController.goHome(vm: HolidayViewModel) {
    vm.activeTab = Tab.Home
    navigate(Tab.Home.route) {
        popUpTo(graph.id) { inclusive = true; saveState = false }
        launchSingleTop = true
        restoreState = false
    }
}

/** Masuk ke tab Pesanan setelah pembayaran selesai: bersihkan seluruh alur checkout agar tombol kembali/Beranda langsung ke Beranda. */
internal fun NavController.goOrdersReset(vm: HolidayViewModel) {
    vm.activeTab = Tab.Orders
    navigate(Tab.Home.route) {
        popUpTo(graph.id) { inclusive = true; saveState = false }
        launchSingleTop = true
        restoreState = false
    }
}

internal fun NavController.resetToLogin() {
    navigate(Route.Login) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

/** Minta masuk dulu, lalu buka `then` setelah berhasil. */
internal fun NavController.needLogin(vm: HolidayViewModel, then: String) {
    vm.afterLogin = then
    navigate(Route.Login)
}

/** Setelah masuk: kembali ke tujuan yang tertunda (tab atau rute), atau ke Beranda. */
internal fun NavController.afterSignIn(vm: HolidayViewModel) {
    val target = vm.afterLogin?.takeUnless { it == Route.Logout || it == Route.Login }
    vm.afterLogin = null
    if (target == null) {
        goHome(vm)
        return
    }
    val tab = Tab.entries.firstOrNull { it.route == target }
    if (tab != null) {
        vm.activeTab = tab
        if (!popBackStack(Tab.Home.route, inclusive = false)) {
            navigate(Tab.Home.route) {
                popUpTo(graph.id) { inclusive = true; saveState = false }
                launchSingleTop = true
                restoreState = false
            }
        }
    } else {
        navigate(target) { popUpTo(Route.Login) { inclusive = true } }
    }
}

/** Ikon status bar terang untuk layar berlatar biru. */
@Composable
internal fun LightStatusIcons() {
    if (!LocalManageStatusBar.current) return
    StatusIcons(dark = false)
}

/**
 * Warna ikon status bar. Layar yang baru masuk yang menentukan, jadi tidak ada
 * pemulihan saat layar lama dibuang (keduanya hidup bersamaan selama transisi).
 */
@Composable
internal fun StatusIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(dark) {
        val window = (view.context as Activity).window
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = dark
        onDispose { }
    }
}

/** Latar tetap di belakang jam dan ikon, untuk layar yang isinya bergulir sampai tepi atas. */
@Composable
internal fun StatusBarStrip() {
    Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(HolidayColors.Brand))
}

@Composable
internal fun InfoDialog(title: String, body: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Mengerti") } },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted) },
        containerColor = HolidayColors.Surface
    )
}

@Composable
internal fun ConfirmDialog(title: String, body: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm, color = HolidayColors.Error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium, color = HolidayColors.InkMuted) },
        containerColor = HolidayColors.Surface
    )
}

/** Lisensi CC mewajibkan nama pembuat dan lisensi tampil. Foto dipotong dan dikecilkan. */
private const val PHOTO_CREDITS = "Foto kota (dipotong): Pulau Padar oleh Yus Juliadi, CC BY-SA 4.0. Pura Taman Saraswati oleh Jorge Láscar, " +
    "CC BY 2.0. Prambanan oleh Jakub Hałun, CC BY-SA 4.0. Kampung Warna-Warni oleh Christophe95, CC BY-SA 4.0. " +
    "Tugu Pahlawan oleh P. Hughes, CC BY 4.0. Gedung Sate oleh leemey, CC BY 2.0. Monas oleh Bonar Gultom, CC BY 2.0."

internal const val TERMS_NOTE = "Holiday.com versi ini adalah aplikasi tugas kuliah. Pemesanan, pembayaran, dan refund " +
    "hanya simulasi. Nama, email, nomor HP, dan log pemesanan (kode, judul, status, total) tersimpan di Supabase. " +
    "Data penumpang, voucher, ulasan, dan foto " +
    "yang kamu unggah hanya tersimpan di HP ini.\n\n" + PHOTO_CREDITS
