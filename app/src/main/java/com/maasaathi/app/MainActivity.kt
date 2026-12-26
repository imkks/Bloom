package com.maasaathi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import com.maasaathi.app.data.MaaDatabase
import com.maasaathi.app.data.Profile
import com.maasaathi.app.data.ProfileStore
import com.maasaathi.app.data.AnniversaryWorker
import com.maasaathi.app.data.ReminderWorker
import com.maasaathi.app.widget.WidgetRefreshWorker
import com.maasaathi.app.data.Speaker
import com.maasaathi.app.feature.AppEnv
import com.maasaathi.app.feature.Route
import com.maasaathi.app.feature.AncPlannerScreen
import com.maasaathi.app.feature.ContractionScreen
import com.maasaathi.app.feature.DangerScreen
import com.maasaathi.app.feature.EmergencyCardScreen
import com.maasaathi.app.feature.HealthLogsScreen
import com.maasaathi.app.feature.HospitalBagScreen
import com.maasaathi.app.feature.LearnScreen
import com.maasaathi.app.feature.MovementScreen
import com.maasaathi.app.feature.OnboardingDateScreen
import com.maasaathi.app.feature.OnboardingLanguageScreen
import com.maasaathi.app.feature.PrepareScreen
import com.maasaathi.app.feature.QuestionsScreen
import com.maasaathi.app.feature.SettingsScreen
import com.maasaathi.app.feature.SymptomLogScreen
import com.maasaathi.app.feature.TodayScreen
import com.maasaathi.app.feature.TopicDetailScreen
import com.maasaathi.app.feature.TrackersScreen
import com.maasaathi.app.feature.VisitFormScreen
import com.maasaathi.app.feature.WeekGuideScreen
import com.maasaathi.app.feature.CareScreen
import com.maasaathi.app.feature.BabyNamesScreen
import com.maasaathi.app.feature.DayByDayScreen
import com.maasaathi.app.feature.ListsScreen
import com.maasaathi.app.feature.MealPlannerScreen
import com.maasaathi.app.feature.TimelineScreen
import com.maasaathi.app.feature.UltrasoundScreen
import com.maasaathi.app.ui.components.BloomMark
import com.maasaathi.app.ui.components.BloomRing
import com.maasaathi.app.ui.components.BloomRouteTransition
import com.maasaathi.app.ui.theme.BloomTheme
import com.maasaathi.app.ui.theme.BloomThemeMode
import com.maasaathi.app.feature.AboutDisclaimerScreen
import com.maasaathi.app.feature.DoctorSummaryScreen
import com.maasaathi.app.feature.OnboardingConsentScreen
import com.maasaathi.app.feature.OnboardingNotifyScreen
import com.maasaathi.app.feature.PartnerScreen
import com.maasaathi.app.feature.RecipeDetailScreen
import com.maasaathi.app.feature.ShareWeekScreen
import com.maasaathi.app.feature.AppointmentsScreen
import com.maasaathi.app.feature.BumpScreen
import com.maasaathi.app.feature.JournalScreen
import com.maasaathi.app.feature.LifecycleScreen
import com.maasaathi.app.feature.KegelScreen
import com.maasaathi.app.feature.WeightScreen
import com.maasaathi.app.feature.TrackerNotifications
import com.maasaathi.app.feature.BabyStudioScreen
import com.maasaathi.app.feature.BirthPlanScreen
import com.maasaathi.app.feature.FaqHubScreen
import com.maasaathi.app.feature.IllustratedGuidesScreen
import com.maasaathi.app.feature.PracticalGuidesScreen
import com.maasaathi.app.feature.UniversalSearchScreen
import com.maasaathi.app.feature.QuickTipsScreen
import com.maasaathi.app.feature.AppLockScreen

class MainActivity : ComponentActivity() {
    private val routeRequest = androidx.compose.runtime.mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        routeRequest.value =
            intent?.getStringExtra(TrackerNotifications.EXTRA_ROUTE)
        setContent { MaaApp(routeRequest.value) }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Ongoing counter notifications reopen Bloom on that counter even
        // when the activity already exists (singleTop).
        routeRequest.value =
            intent.getStringExtra(TrackerNotifications.EXTRA_ROUTE)
    }
}

@Composable
fun MaaApp(routeRequest: String? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { MaaDatabase.get(context) }
    val dao = remember { db.dao() }
    val listsDao = remember { db.listsDao() }
    val ultrasoundDao = remember { db.ultrasoundDao() }
    val journalDao = remember { db.journalDao() }
    val appointmentDao = remember { db.appointmentDao() }
    val birthPlanDao = remember { db.birthPlanDao() }
    val hospitalBagDao = remember { db.hospitalBagDao() }
    val profileStore = remember { ProfileStore(context) }
    val speaker = remember { Speaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }

    val profileState by profileStore.profile.collectAsState(initial = null)
    val profile: Profile? = profileState

    // Ongoing counter notifications reopen Bloom on that counter.
    var routeName by rememberSaveable { mutableStateOf(routeRequest ?: "") }
    LaunchedEffect(routeRequest) {
        if (!routeRequest.isNullOrEmpty()) routeName = routeRequest
    }
    val backStack = remember { mutableStateListOf<Route>() }
    var selectedWeek by rememberSaveable { mutableIntStateOf(24) }
    var selectedTopic by rememberSaveable { mutableStateOf("") }
    var lastWasBack by remember { mutableStateOf(false) }
    var selectedRecipe by rememberSaveable { mutableStateOf("") }
    var appUnlocked by rememberSaveable { mutableStateOf(false) }

    if (profile == null) {
        // Branded opening: the ring at rest, no bare spinner on ivory.
        BloomTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BloomRing(
                            currentWeek = 0, size = 132.dp,
                            showWeekLabel = false, animate = false,
                            contentDescription = "Bloom",
                        )
                        Spacer(Modifier.height(16.dp))
                        BloomMark(Modifier.size(28.dp))
                    }
                }
            }
        }
        return
    }

    // Lane D: demo mode browses Today with a sample week (labelled).
    val startRoute = if (profile.onboarded || profile.demoMode) Route.Today
    else Route.OnboardingLanguage
    val route = routeName.takeIf { it.isNotEmpty() }
        ?.let { runCatching { Route.valueOf(it) }.getOrNull() } ?: startRoute

    fun navigate(next: Route) {
        if (next == route) return
        lastWasBack = false
        backStack.add(route)
        routeName = next.name
    }
    fun goBack() {
        lastWasBack = true
        val prev = backStack.removeLastOrNull()
        routeName = (prev ?: startRoute).name
    }

    BackHandler(enabled = backStack.isNotEmpty()) { goBack() }

    LaunchedEffect(
        profile.remindersEnabled, profile.anniversaryEnabled,
        profile.discreetNotifications, profile.language
    ) {
        if (profile.onboarded) {
            ReminderWorker.schedule(
                context, profile.remindersEnabled,
                profile.discreetNotifications, profile.language == "hi"
            )
            AnniversaryWorker.schedule(
                context, profile.remindersEnabled && profile.anniversaryEnabled
            )
            WidgetRefreshWorker.schedule(context)
            WidgetRefreshWorker.refreshAll(context)
            if (profile.firstSeenEpochDay == null) {
                profileStore.update(
                    { it.copy(firstSeenEpochDay = java.time.LocalDate.now().toEpochDay()) },
                    profile
                )
            }
        }
    }

    val env = AppEnv(
        context = context, dao = dao, listsDao = listsDao,
        ultrasoundDao = ultrasoundDao, journalDao = journalDao,
        appointmentDao = appointmentDao, birthPlanDao = birthPlanDao,
        hospitalBagDao = hospitalBagDao, profileStore = profileStore,
        speaker = speaker, scope = scope, profile = profile,
        navigate = ::navigate, goBack = ::goBack,
        openWeek = { week -> selectedWeek = week; navigate(Route.WeekGuide) },
        openTopic = { id -> selectedTopic = id; navigate(Route.TopicDetail) },
        openRecipe = { id -> selectedRecipe = id; navigate(Route.RecipeDetail) }
    )

    // User text-size preference multiplies system font scale.
    val density = LocalDensity.current
    val scaled = remember(density, profile.textScale) {
        Density(density.density, density.fontScale * profile.textScale)
    }
    val darkTheme = when (BloomThemeMode.fromStorage(profile.themeMode)) {
        BloomThemeMode.System -> isSystemInDarkTheme()
        BloomThemeMode.Light -> false
        BloomThemeMode.Dark -> true
    }
    BloomTheme(darkTheme = darkTheme, reducedMotion = profile.reducedMotion) {
      if (profile.appLockEnabled && profile.appLockPinHash.isNotBlank() && !appUnlocked) {
          AppLockScreen(
              storedHash = profile.appLockPinHash,
              hindi = profile.hindi,
              onUnlocked = { appUnlocked = true },
          )
          return@BloomTheme
      }
      Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
      ) {
        CompositionLocalProvider(LocalDensity provides scaled) {
          val tabRoutes = setOf(Route.Today, Route.Learn, Route.Care, Route.Prepare)
          BloomRouteTransition(
            targetState = route,
            rise = route !in tabRoutes,
            reverse = lastWasBack,
          ) { currentRoute ->
            when (currentRoute) {
            Route.OnboardingLanguage -> OnboardingLanguageScreen(env)
            Route.OnboardingDate -> OnboardingDateScreen(env)
            Route.Today -> TodayScreen(env)
            Route.Learn -> LearnScreen(env)
            Route.WeekGuide -> WeekGuideScreen(env, selectedWeek)
            Route.TopicDetail -> TopicDetailScreen(env, selectedTopic)
            Route.Care -> CareScreen(env)
            Route.AncPlanner -> AncPlannerScreen(env)
            Route.VisitForm -> VisitFormScreen(env)
            Route.Questions -> QuestionsScreen(env)
            Route.Trackers -> TrackersScreen(env)
            Route.Movement -> MovementScreen(env)
            Route.Contractions -> ContractionScreen(env)
            Route.HealthLogs -> HealthLogsScreen(env)
            Route.SymptomLog -> SymptomLogScreen(env)
            Route.Prepare -> PrepareScreen(env)
            Route.HospitalBag -> HospitalBagScreen(env)
            Route.EmergencyCard -> EmergencyCardScreen(env)
            Route.Danger -> DangerScreen(env)
            Route.Settings -> SettingsScreen(env)
            Route.MealPlans -> MealPlannerScreen(env)
            Route.BabyNames -> BabyNamesScreen(env)
            Route.DayByDay -> DayByDayScreen(env)
            Route.Lists -> ListsScreen(env)
            Route.Ultrasound -> UltrasoundScreen(env)
            Route.Timeline -> TimelineScreen(env)
            Route.Kegel -> KegelScreen(env)
            Route.Weight -> WeightScreen(env)
            Route.Journal -> JournalScreen(env)
            Route.Bump -> BumpScreen(env)
            Route.Lifecycle -> LifecycleScreen(env)
            Route.Appointments -> AppointmentsScreen(env)
            Route.OnboardingConsent -> OnboardingConsentScreen(env)
            Route.OnboardingNotify -> OnboardingNotifyScreen(env)
            Route.Partner -> PartnerScreen(env)
            Route.ShareWeek -> ShareWeekScreen(env)
            Route.DoctorSummary -> DoctorSummaryScreen(env)
            Route.RecipeDetail -> RecipeDetailScreen(env, selectedRecipe)
            Route.AboutDisclaimer -> AboutDisclaimerScreen(env)
            Route.BabyStudio -> BabyStudioScreen(env)
            Route.BirthPlan -> BirthPlanScreen(env)
            Route.FaqHub -> FaqHubScreen(env)
            Route.IllustratedGuides -> IllustratedGuidesScreen(env)
            Route.PracticalGuides -> PracticalGuidesScreen(env)
            Route.UniversalSearch -> UniversalSearchScreen(env)
            Route.QuickTips -> QuickTipsScreen(env)
            }
          }
        }
      }
    }
}

@Composable
fun ScreenTitle(hi: String, en: String, env: AppEnv, modifier: Modifier = Modifier) {
    Text(
        text = env.primary(hi, en),
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 8.dp)
    )
}
