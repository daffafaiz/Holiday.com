package com.holiday.travel

import android.app.Application
import android.net.Uri
import android.util.Base64
import androidx.navigation.NavHostController
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.composable
import androidx.navigation.createGraph
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.holiday.travel.ui.components.Tab
import com.holiday.travel.ui.screens.Route
import com.holiday.travel.ui.screens.afterSignIn
import com.holiday.travel.ui.screens.resetToLogin
import java.security.MessageDigest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HolidayRegressionTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app = instrumentation.targetContext.applicationContext as Application

    @Test
    fun logoutCannotBeReopenedByLoginOrBack() {
        instrumentation.runOnMainSync {
            val vm = HolidayViewModel(app)
            val nav = NavHostController(app)
            nav.navigatorProvider.addNavigator(ComposeNavigator())
            nav.graph = nav.createGraph(startDestination = Tab.Home.route) {
                composable(Tab.Home.route) {}
                composable(Route.Login) {}
                composable(Route.Logout) {}
                composable(Route.Booker) {}
            }
            repeat(3) {
                nav.navigate(Route.Logout)
                nav.resetToLogin()
                assertEquals(Route.Login, nav.currentDestination?.route)
                assertNull(nav.previousBackStackEntry)
                // Reproduksi tujuan lama yang tertinggal saat layar keluar ditutup.
                vm.afterLogin = Route.Logout
                nav.afterSignIn(vm)
                assertNull(vm.afterLogin)
                assertEquals(Tab.Home.route, nav.currentDestination?.route)
                assertNull(nav.previousBackStackEntry)
            }
            nav.navigate(Route.Login)
            vm.afterLogin = Route.Booker
            nav.afterSignIn(vm)
            assertEquals(Route.Booker, nav.currentDestination?.route)
        }
    }

    @Test
    fun switchingAccountsKeepsEachProfileAndSurvivesRestart() {
        fun newViewModel(): HolidayViewModel {
            lateinit var vm: HolidayViewModel
            instrumentation.runOnMainSync { vm = HolidayViewModel(app) }
            return vm
        }
        val vm = newViewModel()
        val owners = mutableSetOf<String>()
        val accounts = listOf("admin@holiday.com" to "Super Admin", "hakeem@holiday.com" to "Hakeem", "nisrinna@holiday.com" to "Nisrinna")
        for ((email, name) in accounts) {
            assertTrue(runBlocking { vm.signInWithPassword(email, "password123") }.isSuccess)
            assertEquals(name, vm.profile?.name)
            assertTrue(owners.add(requireNotNull(vm.owner)))
            // ViewModel baru membaca sesi tersimpan, sama seperti membuka ulang aplikasi.
            assertEquals(email, newViewModel().profile?.email)
            vm.afterLogin = Route.Logout
            instrumentation.runOnMainSync { vm.logout() }
            assertFalse(vm.signedIn)
            assertNull(vm.afterLogin)
            assertFalse(newViewModel().signedIn)
        }
        assertTrue(runBlocking { vm.signInWithPassword("hakeem@holiday.com", "salah-sandi") }.isFailure)
        assertFalse(vm.signedIn)
    }

    @Test
    fun deletingAnAccountRemovesItsProfileAndSignsOut() {
        lateinit var vm: HolidayViewModel
        instrumentation.runOnMainSync { vm = HolidayViewModel(app) }
        assertTrue(runBlocking { vm.signInWithPassword("nisrinna@holiday.com", "password123") }.isSuccess)
        val id = requireNotNull(vm.owner)
        assertNotNull(vm.account.saved(id))
        var signedInAtCallback = true
        assertTrue(runBlocking { vm.deleteAccount { signedInAtCallback = vm.signedIn } }.isSuccess)
        assertFalse(signedInAtCallback)
        assertFalse(vm.signedIn)
        assertNull(vm.account.saved(id))
        // Tanpa akun aktif tidak ada yang dihapus dan layar tidak berpindah.
        assertTrue(runBlocking { vm.deleteAccount { fail("Tidak boleh dipanggil") } }.isFailure)
    }

    @Test
    fun galleriesMatchCatalogAndDoNotReuseImages() {
        val catalog = Catalog(app)
        val seen = mutableSetOf<Int>()
        for (hotel in catalog.hotels) {
            val gallery = catalog.gallery(hotel)
            assertEquals(catalog.cover(hotel), gallery.first().image)
            assertTrue(gallery.any { it.title == "Kamar mandi" })
            assertTrue(gallery.any { it.title.startsWith("Kamar ") && it.title != "Kamar mandi" })
            val facilities = hotel.getJSONArray("f")
            val pool = (0 until facilities.length()).any { facilities.getString(it) == "kolam" }
            assertEquals(pool, gallery.any { it.title == "Kolam renang" })
            for (photo in gallery) {
                assertTrue("Foto ganda pada ${hotel.getString("n")}", seen.add(photo.image))
                app.resources.openRawResource(photo.image).use { assertTrue(it.read() >= 0) }
            }
        }
    }

    @Test
    fun oauthSendsOnlyTheChallengeAndCorrectRedirect() {
        val verifiers = mutableSetOf<String>()
        for (provider in listOf("google", "apple")) {
            val (url, verifier) = SupabaseClient.createPkceOAuthRequest(provider)
            val uri = Uri.parse(url)
            assertTrue(verifiers.add(verifier))
            assertFalse(url.contains(verifier))
            assertEquals(provider, uri.getQueryParameter("provider"))
            assertEquals("holiday://auth-callback", uri.getQueryParameter("redirect_to"))
            assertEquals("s256", uri.getQueryParameter("code_challenge_method"))
            assertEquals(if (provider == "google") "select_account" else null, uri.getQueryParameter("prompt"))
            val hash = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray())
            val expected = Base64.encodeToString(hash, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            assertEquals(expected, uri.getQueryParameter("code_challenge"))
        }
    }
}
