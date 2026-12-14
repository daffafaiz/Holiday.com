package com.holiday.travel.ui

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
import com.holiday.travel.ui.screens.openTab
import com.holiday.travel.ui.theme.HolidayColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay

/** Akar aplikasi: 5 tab utama dipertahankan hangat di memori agar perpindahan menu Liquid Glass 100% instan. */
@Composable
internal fun HolidayApp(vm: HolidayViewModel = viewModel()) {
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
                        composable(Route.Booker) { BookerScreen(vm, nav) }
                        composable(Route.PriceChanged) { PriceChangedScreen(vm, nav) }
                        composable(Route.Timeout) { TimeoutScreen(vm, nav) }
                        composable("bayar/{id}") { PaymentScreen(vm, nav, it.arguments?.getString("id").orEmpty()) }
                        composable("instruksi/{id}") { InstructionScreen(vm, nav, it.arguments?.getString("id").orEmpty()) }
                        composable("sukses/{id}") { SuccessScreen(vm, nav, it.arguments?.getString("id").orEmpty()) }
                        composable("voucher/{id}") { VoucherScreen(vm, nav, it.arguments?.getString("id").orEmpty()) }
                        composable("order/{id}") { OrderDetailScreen(vm, nav, it.arguments?.getString("id").orEmpty()) }
                        composable("batal/{id}") { CancelScreen(vm, nav, it.arguments?.getString("id").orEmpty()) }
                        composable("ulasan/{id}") { ReviewScreen(vm, nav, it.arguments?.getString("id").orEmpty()) }
                        composable("ulasan-saya") { MyReviewsScreen(vm, nav) }
                        composable(Route.Notifications) { NotificationsScreen(vm, nav) }
                        composable(Route.EditProfile) { EditProfileScreen(vm, nav) }
                        composable(Route.Travelers) { TravelersScreen(vm, nav) }
                        composable(Route.Settings) { SettingsScreen(vm, nav) }
                        composable(Route.Security) { SecurityScreen(vm, nav) }
                        composable(Route.Logout) { LogoutScreen(vm, nav) }
                        composable(
                            "bantuan?order={order}",
                            arguments = listOf(navArgument("order") { type = NavType.StringType; defaultValue = "" })
                        ) {
                            HelpScreen(vm, nav, it.arguments?.getString("order").orEmpty())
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
 * Wadah 5 tab utama yang mempertahankan komposisi tab di memori.
 * Saat pengguna menekan atau menggeser Liquid Glass bottom nav, perpindahan layar terjadi murni di GPU
 * tanpa menghancurkan/membangun ulang layar, sehingga animasi gelembung kaca meluncur mulus 60/120fps.
 */
@Composable
private fun MainTabsScreen(vm: HolidayViewModel, nav: NavController) {
    val active = vm.activeTab
    val mounted = remember { mutableStateListOf(active) }

    LaunchedEffect(active) {
        if (active !in mounted) mounted.add(active)
    }

    // Hangatkan 4 tab lain secara bertahap di jeda ringan setelah frame pertama Beranda stabil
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
                                    // Cegah sentuhan di area kosong menembus ke tab tidak aktif di belakang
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
