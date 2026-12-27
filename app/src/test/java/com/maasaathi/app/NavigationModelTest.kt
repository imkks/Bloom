package com.maasaathi.app

import com.maasaathi.app.feature.NavigationModel
import com.maasaathi.app.feature.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationModelTest {

    @Test
    fun everyRouteHasAnOwnerOrIsShellOwned() {
        val shellOwned = NavigationModel.onboardingRoutes +
            setOf(Route.Settings, Route.Danger, Route.AboutDisclaimer)
        Route.entries.forEach { route ->
            assertTrue(
                "$route must belong to a tab or the shell",
                NavigationModel.ownerTab(route) != null || route in shellOwned,
            )
        }
    }

    @Test
    fun tabsOwnThemselves() {
        NavigationModel.tabRoutes.forEach { tab ->
            assertEquals(tab, NavigationModel.ownerTab(tab))
        }
    }

    @Test
    fun deepLinksAreAllowlistedAndSeedTheirTab() {
        assertEquals(
            listOf(Route.Care),
            NavigationModel.deepLinkStack(Route.Contractions),
        )
        assertEquals(
            listOf(Route.Care),
            NavigationModel.deepLinkStack(Route.Appointments),
        )
        assertTrue(NavigationModel.deepLinkStack(Route.Today).isEmpty())
        assertTrue(Route.Settings !in NavigationModel.deepLinkRoutes)
        assertTrue(Route.Journal !in NavigationModel.deepLinkRoutes)
    }

    @Test
    fun backFloorIsTodayThenExit() {
        assertNull(NavigationModel.backFallback(Route.Today))
        assertNull(NavigationModel.backFallback(Route.OnboardingLanguage))
        assertEquals(Route.Today, NavigationModel.backFallback(Route.Learn))
        assertEquals(Route.Today, NavigationModel.backFallback(Route.Prepare))
        assertEquals(Route.Care, NavigationModel.backFallback(Route.Movement))
        assertEquals(Route.Learn, NavigationModel.backFallback(Route.BabyNames))
        assertEquals(
            Route.Prepare, NavigationModel.backFallback(Route.HospitalBag),
        )
        assertEquals(Route.Today, NavigationModel.backFallback(Route.Settings))
    }
}
