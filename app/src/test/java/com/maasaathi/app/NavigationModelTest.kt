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
    fun helpDoorOnEverySubpageIncludingExploreLibraryMeal() {
        // Explore / Library / Meal sub-screens carry no Help code of
        // their own; the shell bar is their Help door. Pin it.
        listOf(
            Route.FaqHub, Route.IllustratedGuides, Route.PracticalGuides,
            Route.UniversalSearch, Route.QuickTips, Route.MealPlans,
            Route.RecipeDetail, Route.WeekGuide, Route.TopicDetail,
            Route.Questions, Route.BirthPlan, Route.Danger, Route.StoryDeck,
        ).forEach { route ->
            assertTrue("$route must show the shell Help door",
                NavigationModel.showsShellHelpDoor(route))
        }
        // Tab roots use MaaScaffold's bar; onboarding has neither.
        NavigationModel.tabRoutes.forEach { tab ->
            assertTrue(!NavigationModel.showsShellHelpDoor(tab))
        }
        NavigationModel.onboardingRoutes.forEach { route ->
            assertTrue(!NavigationModel.showsShellHelpDoor(route))
        }
        // Invariant: no other route may lose the door.
        Route.entries.forEach { route ->
            val expected = route !in NavigationModel.tabRoutes &&
                route !in NavigationModel.onboardingRoutes
            assertEquals("$route Help-door rule", expected,
                NavigationModel.showsShellHelpDoor(route))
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
        assertEquals(Route.Learn, NavigationModel.ownerTab(Route.StoryDeck))
        assertEquals(Route.Learn, NavigationModel.backFallback(Route.StoryDeck))
        assertEquals(
            Route.Prepare, NavigationModel.backFallback(Route.HospitalBag),
        )
        assertEquals(Route.Today, NavigationModel.backFallback(Route.Settings))
    }
}
