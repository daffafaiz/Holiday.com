package com.holiday.travel.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import com.holiday.travel.ui.components.GlassNav
import com.holiday.travel.ui.components.LocalNavInset
import com.holiday.travel.ui.components.LocalReduceMotion
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.holiday.travel.HolidayViewModel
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
import com.holiday.travel.ui.screens.SuccessScreen
import com.holiday.travel.ui.screens.TimeoutScreen
import com.holiday.travel.ui.screens.TravelersScreen
import com.holiday.travel.ui.screens.VoucherScreen
import com.holiday.travel.ui.screens.openTab
import com.holiday.travel.ui.theme.HolidayColors

/** Akar aplikasi: satu NavHost, navigasi bawah hanya di layar tab dan layar jelajah. */
@Composable
internal fun HolidayApp(vm: HolidayViewModel = viewModel()) {
    val nav = rememberNavController()
    val snack = remember { SnackbarHostState() }
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tab = Tab.entries.firstOrNull { it.route == route } ?: if (route == Route.Results || route == Route.Map) Tab.Explore else null
    val still = vm.motionReduced
    val haze = remember { HazeState() }
    val tabRoutes = remember { Tab.entries.map { it.route }.toSet() }
    val pushEase = remember { tween<IntOffset>(210, easing = FastOutSlowInEasing) }
    val fadeFast = remember { tween<Float>(130) }
    val fadeOutFast = remember { tween<Float>(90) }
    CompositionLocalProvider(LocalSnackbar provides snack, LocalReduceMotion provides still,
        LocalNavInset provides if (tab != null) 98.dp else 0.dp) {
        Scaffold(
            containerColor = HolidayColors.Background,
            contentWindowInsets = WindowInsets(0),
            snackbarHost = { SnackbarHost(snack, Modifier.navigationBarsPadding().padding(bottom = if (tab != null) 98.dp else 0.dp)) },
        ) { padding ->
          Box(Modifier.fillMaxSize().padding(padding)) {
            Box(Modifier.fillMaxSize().hazeSource(haze)) {
              NavHost(
                  nav, startDestination = Route.Splash,
                  modifier = Modifier.fillMaxSize(),
                  // Pindah antar tab bawah pakai crossfade ringan 130ms agar instan & tidak patah; detail pakai slide 210ms.
                  enterTransition = {
                      when {
                          still -> EnterTransition.None
                          initialState.destination.route in tabRoutes && targetState.destination.route in tabRoutes -> fadeIn(fadeFast)
                          else -> slideInHorizontally(pushEase) { it / 5 } + fadeIn(tween(170))
                      }
                  },
                  exitTransition = {
                      when {
                          still -> ExitTransition.None
                          initialState.destination.route in tabRoutes && targetState.destination.route in tabRoutes -> fadeOut(fadeOutFast)
                          else -> slideOutHorizontally(pushEase) { -it / 10 } + fadeOut(tween(130))
                      }
                  },
                  popEnterTransition = {
                      when {
                          still -> EnterTransition.None
                          initialState.destination.route in tabRoutes && targetState.destination.route in tabRoutes -> fadeIn(fadeFast)
                          else -> slideInHorizontally(pushEase) { -it / 10 } + fadeIn(tween(170))
                      }
                  },
                  popExitTransition = {
                      when {
                          still -> ExitTransition.None
                          initialState.destination.route in tabRoutes && targetState.destination.route in tabRoutes -> fadeOut(fadeOutFast)
                          else -> slideOutHorizontally(pushEase) { it / 5 } + fadeOut(tween(130))
                      }
                  },
              ) {
                composable(Route.Splash) { SplashScreen(vm, nav) }
                composable(Route.Onboarding) { OnboardingScreen(vm, nav) }
                composable(Route.Login) { LoginScreen(vm, nav) }
                composable(Route.Otp) { OtpScreen(vm, nav) }
                composable(Route.NewProfile) { NewProfileScreen(vm, nav) }
                composable(Tab.Home.route) { HomeScreen(vm, nav) }
                composable(Tab.Orders.route) { OrdersScreen(vm, nav) }
                composable(Tab.Explore.route) { ExploreScreen(vm, nav) }
                composable(Tab.Saved.route) { SavedScreen(vm, nav) }
                composable(Tab.Account.route) { AccountScreen(vm, nav) }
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
                composable("bantuan?order={order}", arguments = listOf(navArgument("order") { type = NavType.StringType; defaultValue = "" })) {
                    HelpScreen(vm, nav, it.arguments?.getString("order").orEmpty())
                }
              }
            }
            AnimatedVisibility(tab != null, Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                GlassNav(tab, haze) { nav.openTab(it) }
            }
          }
        }
    }
}
