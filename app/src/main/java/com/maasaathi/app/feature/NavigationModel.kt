package com.maasaathi.app.feature

/**
 * Navigation model — the rules every door follows, in one place.
 *
 * Four tabs are user jobs, not feature buckets:
 * Today = glance and do today's one thing. Learn = find an answer.
 * Care = body, clinic, records. Prepare = get ready for birth.
 * Every subpage belongs to exactly one tab (its owner), so the bottom
 * bar can stay visible everywhere, back always has a sensible floor,
 * and a deep link can seed the stack under the screen it opens.
 */
object NavigationModel {

    val tabRoutes: Set<Route> =
        setOf(Route.Today, Route.Learn, Route.Care, Route.Prepare)

    val onboardingRoutes: Set<Route> = setOf(
        Route.OnboardingLanguage, Route.OnboardingDate,
        Route.OnboardingConsent, Route.OnboardingNotify,
    )

    /** The tab a route belongs to; null for onboarding, settings, help. */
    fun ownerTab(route: Route): Route? = when (route) {
        Route.Today, Route.Learn, Route.Care, Route.Prepare -> route
        Route.WeekGuide, Route.TopicDetail, Route.MealPlans, Route.BabyNames,
        Route.DayByDay, Route.BabyStudio, Route.FaqHub, Route.QuickTips,
        Route.IllustratedGuides, Route.PracticalGuides, Route.UniversalSearch,
        Route.ShareWeek, Route.RecipeDetail, Route.StoryDeck -> Route.Learn
        Route.AncPlanner, Route.VisitForm, Route.Questions,
        Route.Movement, Route.Contractions, Route.HealthLogs, Route.SymptomLog,
        Route.Ultrasound, Route.Timeline, Route.Kegel, Route.Weight,
        Route.Journal, Route.Bump, Route.Appointments, Route.DoctorSummary ->
            Route.Care
        Route.HospitalBag, Route.BirthPlan, Route.Lists, Route.EmergencyCard,
        Route.Partner, Route.Lifecycle -> Route.Prepare
        Route.OnboardingLanguage, Route.OnboardingDate, Route.OnboardingConsent,
        Route.OnboardingNotify, Route.Settings, Route.Danger,
        Route.AboutDisclaimer -> null
    }

    /**
     * The one Help rule: every subpage gets the shell bottom bar with
     * the 1-tap Help (Danger) door — Explore/Library/Meal sub-screens
     * included, even though their own files contain no Help code.
     * Tab roots get the same bar from MaaScaffold instead, and
     * onboarding gets neither (consent/urgent core lives on the gate).
     * Screens must not add a second in-screen Help button.
     */
    fun showsShellHelpDoor(route: Route): Boolean =
        route !in tabRoutes && route !in onboardingRoutes

    /**
     * Routes an external intent (notification, widget) may open. Anything
     * else is ignored, so another app cannot bypass onboarding or the
     * paused/loss fencing by naming a route.
     */
    val deepLinkRoutes: Set<Route> = setOf(
        Route.Today, Route.Movement, Route.Contractions, Route.Appointments,
    )

    /** Stack seeded under a deep-linked screen, so back lands on its tab. */
    fun deepLinkStack(route: Route): List<Route> = when (route) {
        Route.Movement, Route.Contractions, Route.Appointments ->
            listOf(Route.Care)
        else -> emptyList()
    }

    /**
     * Where back goes when the stack is empty: a non-Today tab returns to
     * Today, a subpage returns to its owning tab, Today and onboarding
     * exit. System back and the in-app back button share this floor.
     */
    fun backFallback(route: Route): Route? = when {
        route in onboardingRoutes || route == Route.Today -> null
        route in tabRoutes -> Route.Today
        else -> ownerTab(route) ?: Route.Today
    }
}
