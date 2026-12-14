package com.holiday.travel.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.holiday.travel.HolidayViewModel
import com.holiday.travel.ui.components.GlassNav
import com.holiday.travel.ui.components.LocalManageStatusBar
import com.holiday.travel.ui.components.LocalNavInset
import com.holiday.travel.ui.components.LocalReduceMotion
import com.holiday.travel.ui.components.LocalSnackbar
import com.holiday.travel.ui.components.Tab
import com.holiday.travel.ui.screens.AccountScreen
import com.holiday.travel.ui.screens.BookerScreen
import com.holiday.travel.ui.screens.CalendarScreen
import com.holiday.travel.ui.screens.CancelScreen
import com.holiday.travel.ui.screens.DetailScreen
import com.holiday.travel.ui.screens.EditProfileScreen
import com.holiday.travel.ui.screens.ExploreScreen
import com.holiday.travel.ui.screens.HelpScreen
import com.holiday.travel.ui.screens.HomeScreen
import com.holiday.travel.ui.screens.InstructionScreen
import com.holiday.travel.ui.screens.LoginScreen
import com.holiday.travel.ui.screens.LogoutScreen
import com.holiday.travel.ui.screens.MapScreen
import com.holiday.travel.ui.screens.MyReviewsScreen
import com.holiday.travel.ui.screens.NewProfileScreen
import com.holiday.travel.ui.screens.NotificationsScreen
import com.holiday.travel.ui.screens.OnboardingScreen
import com.holiday.travel.ui.screens.OrderDetailScreen
import com.holiday.travel.ui.screens.OrdersScreen
import com.holiday.travel.ui.screens.OtpScreen
import com.holiday.travel.ui.screens.PaymentScreen
import com.holiday.travel.ui.screens.PriceChangedScreen
import com.holiday.travel.ui.screens.ResultsScreen
import com.holiday.travel.ui.screens.ReviewScreen
import com.holiday.travel.ui.screens.Route
import com.holiday.travel.ui.screens.SavedScreen
import com.holiday.travel.ui.screens.SecurityScreen
import com.holiday.travel.ui.screens.SettingsScreen
import com.holiday.travel.ui.screens.SplashScreen
import com.holiday.travel.ui.screens.StatusIcons
import com.holiday.travel.ui.screens.SuccessScreen
import com.holiday.travel.ui.screens.TimeoutScreen
import com.holiday.travel.ui.screens.TravelersScreen
import com.holiday.travel.ui.screens.VoucherScreen
import com.holiday.travel.ui.screens.afterSignIn
import com.holiday.travel.ui.screens.openTab
import com.holiday.travel.ui.theme.HolidayColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay

/**
 * Akar aplikasi:
 * - Menangani callback OAuth PKCE Supabase (`holiday://auth-callback`)
 * - Menjaga seluruh rute terproteksi lewat guard `RequireAuth`
 * - Mempertahankan 5 tab utama hangat di memori untuk Liquid Glass bottom nav 60/120fps
 */
@Composable
internal fun HolidayApp(
    vm: HolidayViewModel = viewModel(),
    authCallback: Uri? = null,
    onAuthCallbackConsumed: () -> Unit = {}
) {
    val nav = rememberNavController()
    val snack = remember { SnackbarHostState() }
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tab = when (route) {
        Tab.Home.route -> vm.activeTab
        Route.Results, Route.Map -> Tab.Explore
        else -> null
    }
    val still = vm.motionReduced
    val haze = remember { HazeState() }
    val pushEase = remember { tween<IntOffset>(210, easing = FastOutSlowInEasing) }

    // Tangani callback OAuth Google/Apple Supabase (`holiday://auth-callback?code=...`)
    LaunchedEffect(authCallback) {
        val uri = authCallback ?: return@LaunchedEffect
        onAuthCallbackConsumed()
        vm.handleAuthCallback(uri)
            .onSuccess {
                snack.showSnackbar("Berhasil masuk ke akun Holiday.com")
                nav.afterSignIn(vm)
            }
            .onFailure {
                snack.showSnackbar(it.message ?: "Login OAuth gagal. Coba lagi.")
            }
    }

    CompositionLocalProvider(
        LocalSnackbar provides snack,
        LocalReduceMotion provides still,
        LocalNavInset provides if (tab != null) 98.dp else 0.dp
    ) {
        Scaffold(
            containerColor = HolidayColors.Background,
            contentWindowInsets = WindowInsets(0),
            snackbarHost = {
                SnackbarHost(snack, Modifier.navigationBarsPadding().padding(bottom = if (tab != null) 98.dp else 0.dp))
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                Box(Modifier.fillMaxSize().hazeSource(haze)) {
                    NavHost(
                        nav, startDestination = Route.Splash,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = {
                            if (still) EnterTransition.None else slideInHorizontally(pushEase) { it / 5 } + fadeIn(tween(170))
                        },
                        exitTransition = {
                            if (still) ExitTransition.None else slideOutHorizontally(pushEase) { -it / 10 } + fadeOut(tween(130))
                        },
                        popEnterTransition = {
                            if (still) EnterTransition.None else slideInHorizontally(pushEase) { -it / 10 } + fadeIn(tween(170))
                        },
                        popExitTransition = {
                            if (still) ExitTransition.None else slideOutHorizontally(pushEase) { it / 5 } + fadeOut(tween(130))
                        },
                    ) {
                        // ---------- Rute Publik ----------
                        composable(Route.Splash) { SplashScreen(vm, nav) }
                        composable(Route.Onboarding) { OnboardingScreen(vm, nav) }
                        composable(Route.Login) { LoginScreen(vm, nav) }
                        composable(Route.Otp) { OtpScreen(vm, nav) }
                        composable(Route.NewProfile) { NewProfileScreen(vm, nav) }
                        composable(Tab.Home.route) { MainTabsScreen(vm, nav) }
                        composable(Route.Results) { ResultsScreen(vm, nav) }
                        composable(Route.Calendar) { CalendarScreen(vm, nav) }
                        composable(Route.Map) { MapScreen(vm, nav) }
                        composable("hotel/{id}", deepLinks = listOf(navDeepLink { uriPattern = "holiday://hotel/{id}" })) {
                            DetailScreen(vm, nav, it.arguments?.getString("id").orEmpty())
                        }
                        composable(
                            "bantuan?order={order}",
                            arguments = listOf(navArgument("order") { type = NavType.StringType; defaultValue = "" })
                        ) {
                            HelpScreen(vm, nav, it.arguments?.getString("order").orEmpty())
                        }

                        // ---------- Rute Terproteksi (Wajib Supabase Auth) ----------
                        composable(Route.Booker) {
                            RequireAuth(vm, nav, Route.Booker) { BookerScreen(vm, nav) }
                        }
                        composable(Route.PriceChanged) {
                            RequireAuth(vm, nav, Route.PriceChanged) { PriceChangedScreen(vm, nav) }
                        }
                        composable(Route.Timeout) {
                            RequireAuth(vm, nav, Route.Timeout) { TimeoutScreen(vm, nav) }
                        }
                        composable("bayar/{id}") { back ->
                            val id = back.arguments?.getString("id").orEmpty()
                            RequireAuth(vm, nav, Route.payment(id)) { PaymentScreen(vm, nav, id) }
                        }
                        composable("instruksi/{id}") { back ->
                            val id = back.arguments?.getString("id").orEmpty()
                            RequireAuth(vm, nav, Route.instruction(id)) { InstructionScreen(vm, nav, id) }
                        }
                        composable("sukses/{id}") { back ->
                            val id = back.arguments?.getString("id").orEmpty()
                            RequireAuth(vm, nav, Route.success(id)) { SuccessScreen(vm, nav, id) }
                        }
                        composable("voucher/{id}") { back ->
                            val id = back.arguments?.getString("id").orEmpty()
                            RequireAuth(vm, nav, Route.voucher(id)) { VoucherScreen(vm, nav, id) }
                        }
                        composable("order/{id}") { back ->
                            val id = back.arguments?.getString("id").orEmpty()
                            RequireAuth(vm, nav, Route.order(id)) { OrderDetailScreen(vm, nav, id) }
                        }
                        composable("batal/{id}") { back ->
                            val id = back.arguments?.getString("id").orEmpty()
                            RequireAuth(vm, nav, Route.cancel(id)) { CancelScreen(vm, nav, id) }
                        }
                        composable("ulasan/{id}") { back ->
                            val id = back.arguments?.getString("id").orEmpty()
                            RequireAuth(vm, nav, Route.review(id)) { ReviewScreen(vm, nav, id) }
                        }
                        composable("ulasan-saya") {
                            RequireAuth(vm, nav, "ulasan-saya") { MyReviewsScreen(vm, nav) }
                        }
                        composable(Route.Notifications) {
                            RequireAuth(vm, nav, Route.Notifications) { NotificationsScreen(vm, nav) }
                        }
                        composable(Route.EditProfile) {
                            RequireAuth(vm, nav, Route.EditProfile) { EditProfileScreen(vm, nav) }
                        }
                        composable(Route.Travelers) {
                            RequireAuth(vm, nav, Route.Travelers) { TravelersScreen(vm, nav) }
                        }
                        composable(Route.Settings) {
                            RequireAuth(vm, nav, Route.Settings) { SettingsScreen(vm, nav) }
                        }
                        composable(Route.Security) {
                            RequireAuth(vm, nav, Route.Security) { SecurityScreen(vm, nav) }
                        }
                        composable(Route.Logout) {
                            RequireAuth(vm, nav, Route.Logout) { LogoutScreen(vm, nav) }
                        }
                    }
                }
                AnimatedVisibility(
                    visible = tab != null,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    enter = slideInVertically { it } + fadeIn(tween(180)),
                    exit = slideOutVertically { it } + fadeOut(tween(140))
                ) {
                    GlassNav(tab, haze) { nav.openTab(vm, it) }
                }
            }
        }
    }
}

/**
 * Guard rute terproteksi: memastikan pengguna memiliki sesi autentikasi aktif sebelum
 * merender layar sensitif (checkout, pembayaran, e-tiket, pesanan, profil, pengaturan).
 * Bila belum login, otomatis dialihkan ke Login dan dikembalikan ke `returnRoute` setelah masuk.
 */
@Composable
private fun RequireAuth(
    vm: HolidayViewModel,
    nav: NavController,
    returnRoute: String,
    content: @Composable () -> Unit
) {
    val signedIn = vm.signedIn
    LaunchedEffect(signedIn, returnRoute) {
        if (!signedIn) {
            vm.afterLogin = returnRoute
            val blockedRoute = nav.currentDestination?.route
            nav.navigate(Route.Login) {
                if (blockedRoute != null && blockedRoute != Route.Login) {
                    popUpTo(blockedRoute) { inclusive = true }
                }
                launchSingleTop = true
            }
        }
    }
    if (signedIn) content()
}

@Composable
private fun MainTabsScreen(vm: HolidayViewModel, nav: NavController) {
    val active = vm.activeTab
    val mounted = remember { mutableStateListOf(active) }

    LaunchedEffect(active) {
        if (active !in mounted) mounted.add(active)
    }

    LaunchedEffect(Unit) {
        delay(380)
        Tab.entries.forEach { t ->
            if (t !in mounted) {
                mounted.add(t)
                delay(70)
            }
        }
    }

    BackHandler(enabled = active != Tab.Home) { vm.activeTab = Tab.Home }
    StatusIcons(dark = active != Tab.Home)

    CompositionLocalProvider(LocalManageStatusBar provides false) {
        Box(Modifier.fillMaxSize()) {
            mounted.forEach { tab ->
                key(tab) {
                    val isCurrent = tab == active
                    Box(
                        Modifier
                            .fillMaxSize()
                            .zIndex(if (isCurrent) 1f else 0f)
                            .graphicsLayer { alpha = if (isCurrent) 1f else 0f }
                            .then(
                                if (isCurrent) {
                                    Modifier.pointerInput(Unit) {
                                        awaitPointerEventScope {
                                            while (true) {
                                                awaitPointerEvent(PointerEventPass.Main).changes.forEach { it.consume() }
                                            }
                                        }
                                    }
                                } else {
                                    Modifier.clearAndSetSemantics {}
                                }
                            )
                    ) {
                        when (tab) {
                            Tab.Home -> HomeScreen(vm, nav, isActive = isCurrent)
                            Tab.Orders -> OrdersScreen(vm, nav)
                            Tab.Explore -> ExploreScreen(vm, nav)
                            Tab.Saved -> SavedScreen(vm, nav)
                            Tab.Account -> AccountScreen(vm, nav)
                        }
                    }
                }
            }
        }
    }
}
