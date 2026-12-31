package com.maasaathi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.listSaver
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
import com.maasaathi.app.feature.NavigationModel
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
import com.maasaathi.app.feature.VisitFormScreen
import com.maasaathi.app.feature.WeekGuideScreen
import com.maasaathi.app.feature.CareScreen
import com.maasaathi.app.feature.BabyNamesScreen
import com.maasaathi.app.feature.DayByDayScreen
import com.maasaathi.app.feature.ListsScreen
import com.maasaathi.app.feature.MealPlannerScreen
import com.maasaathi.app.feature.TimelineScreen
import com.maasaathi.app.feature.UltrasoundScreen
import com.maasaathi.app.ui.components.BloomBottomBar
import com.maasaathi.app.ui.components.BloomMark
import com.maasaathi.app.ui.components.MaaDestination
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
import com.maasaathi.app.feature.StoryDeckScreen
import com.maasaathi.app.feature.AppLockScreen

class MainActivity : ComponentActivity() {
    // Route plus a nonce, so tapping the same ongoing notification twice
    // is two requests, not one state value that never changes.
    private val routeRequest =
        androidx.compose.runtime.mutableStateOf<Pair<String, Long>?>(null)

    private fun requestRoute(intent: android.content.Intent?) {
        intent?.getStringExtra(TrackerNotifications.EXTRA_ROUTE)?.let {
            routeRequest.value = it to System.nanoTime()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Edge-to-edge is enforced at targetSdk 35; opt in explicitly and
        // let the shell apply status/navigation/IME insets (see MaaApp).
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        requestRoute(intent)
        setContent { MaaApp(routeRequest.value) }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Ongoing counter notifications reopen Bloom on that counter even
        // when the activity already exists (singleTop).
        requestRoute(intent)
    }
}

@Composable
fun MaaApp(routeRequest: Pair<String, Long>? = null) {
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

    var routeName by rememberSaveable { mutableStateOf("") }
    // The stack survives process death with the route, so back returns
    // to the opener instead of exiting from a restored subpage.
    val backStack = rememberSaveable(
        saver = listSaver<MutableList<Route>, String>(
            save = { stack -> stack.map { it.name } },
            restore = { names ->
                mutableStateListOf<Route>().apply {
                    addAll(names.mapNotNull {
                        runCatching { Route.valueOf(it) }.getOrNull()
                    })
                }
            },
        )
    ) { mutableStateListOf() }
    var reselectTick by remember { mutableIntStateOf(0) }
    var lockHelp by rememberSaveable { mutableStateOf(false) }
    val stateHolder = rememberSaveableStateHolder()
    var selectedWeek by rememberSaveable { mutableIntStateOf(24) }
    var selectedTopic by rememberSaveable { mutableStateOf("") }
    var lastWasBack by remember { mutableStateOf(false) }
    var selectedRecipe by rememberSaveable { mutableStateOf("") }
    var selectedStoryId by rememberSaveable { mutableStateOf("") }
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

    val tabRoutes = NavigationModel.tabRoutes
    fun navigate(next: Route) {
        if (next == route) {
            // Tapping the current tab again scrolls its hub to the top.
            if (next in tabRoutes) reselectTick++
            return
        }
        lastWasBack = false
        if (next in tabRoutes) {
            // Hubs are roots: switching tabs does not stack history.
            backStack.clear()
        } else {
            backStack.add(route)
        }
        routeName = next.name
    }
    fun navigatePush(next: Route) {
        if (next == route) return
        lastWasBack = false
        backStack.add(route)
        routeName = next.name
    }
    fun resetTo(next: Route) {
        lastWasBack = false
        backStack.clear()
        routeName = next.name
    }
    fun goBack() {
        lastWasBack = true
        val prev = backStack.removeLastOrNull()
            ?: NavigationModel.backFallback(route)
        if (prev != null) routeName = prev.name
    }

    val locked = profile.appLockEnabled &&
        profile.appLockPinHash.isNotBlank() && !appUnlocked
    BackHandler(
        enabled = !locked &&
            (backStack.isNotEmpty() || NavigationModel.backFallback(route) != null)
    ) { goBack() }

    // Deep links: allowlisted routes only, stack seeded under the screen
    // so back lands on its tab, never bypassing onboarding.
    LaunchedEffect(routeRequest, profile.onboarded, profile.demoMode) {
        val requested = routeRequest?.first
            ?.let { runCatching { Route.valueOf(it) }.getOrNull() }
        if (requested != null && requested in NavigationModel.deepLinkRoutes &&
            (profile.onboarded || profile.demoMode)
        ) {
            lastWasBack = false
            backStack.clear()
            backStack.addAll(NavigationModel.deepLinkStack(requested))
            routeName = requested.name
        }
    }

    // Re-lock after two minutes in the background: a shared phone handed
    // back should not stay unlocked, a rotation should not punish.
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, profile.appLockEnabled) {
        var stoppedAt = 0L
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_STOP ->
                    stoppedAt = System.currentTimeMillis()
                androidx.lifecycle.Lifecycle.Event.ON_START -> {
                    if (stoppedAt > 0 &&
                        System.currentTimeMillis() - stoppedAt > 120_000
                    ) {
                        appUnlocked = false
                        lockHelp = false
                    }
                    stoppedAt = 0L
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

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
        openRecipe = { id -> selectedRecipe = id; navigate(Route.RecipeDetail) },
        openStory = { deck ->
            com.maasaathi.app.feature.NavPreselect.activeStoryDeck = deck
            selectedStoryId = deck.id
            navigate(Route.StoryDeck)
        },
        navigatePush = ::navigatePush, resetTo = ::resetTo,
        reselectTick = reselectTick,
    )
    // Help from the lock screen: warning signs and calls only. Every
    // door that would show personal records is a no-op until unlocked.
    val lockHelpEnv = AppEnv(
        context = context, dao = dao, listsDao = listsDao,
        ultrasoundDao = ultrasoundDao, journalDao = journalDao,
        appointmentDao = appointmentDao, birthPlanDao = birthPlanDao,
        hospitalBagDao = hospitalBagDao, profileStore = profileStore,
        speaker = speaker, scope = scope, profile = profile,
        navigate = {}, goBack = { lockHelp = false },
        openWeek = {}, openTopic = {},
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
      if (locked) {
          if (lockHelp) {
              Surface(
                  modifier = Modifier.fillMaxSize().statusBarsPadding(),
                  color = MaterialTheme.colorScheme.background,
              ) { DangerScreen(lockHelpEnv) }
          } else {
              AppLockScreen(
                  storedHash = profile.appLockPinHash,
                  hindi = profile.hindi,
                  onUnlocked = { appUnlocked = true },
                  onGetHelp = { lockHelp = true },
              )
          }
          return@BloomTheme
      }
      Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
      ) {
        CompositionLocalProvider(LocalDensity provides scaled) {
          val showBottomBar = (profile.onboarded || profile.demoMode) &&
              NavigationModel.showsShellHelpDoor(route)
          val navBarBottom = with(density) {
              WindowInsets.navigationBars.getBottom(density).toDp()
          }
          Box(Modifier.fillMaxSize()) {
          Box(
              Modifier.fillMaxSize().statusBarsPadding().imePadding()
                  .padding(
                      bottom = if (showBottomBar) 84.dp + navBarBottom else 0.dp,
                  )
          ) {
          BloomRouteTransition(
            targetState = route,
            rise = route !in tabRoutes,
            reverse = lastWasBack,
          ) { currentRoute ->
            stateHolder.SaveableStateProvider(currentRoute.name) {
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
            Route.StoryDeck -> StoryDeckScreen(env, selectedStoryId)
            }
            }
          }
          }
          // Help stays visible above the keyboard: the bar rides the IME
          // inset instead of hiding while the user is typing.
          if (showBottomBar) {
              val owner = NavigationModel.ownerTab(route)
              BloomBottomBar(
                  selected = when (owner) {
                      Route.Today -> MaaDestination.Today
                      Route.Learn -> MaaDestination.Learn
                      Route.Care -> MaaDestination.Care
                      Route.Prepare -> MaaDestination.Prepare
                      else -> null
                  },
                  onDestinationSelected = { dest ->
                      navigate(
                          when (dest) {
                              MaaDestination.Today -> Route.Today
                              MaaDestination.Learn -> Route.Learn
                              MaaDestination.Care -> Route.Care
                              MaaDestination.Prepare -> Route.Prepare
                          }
                      )
                  },
                  onGetHelp = {
                      if (route == Route.Danger) navigate(Route.EmergencyCard)
                      else navigate(Route.Danger)
                  },
                  hindi = profile.hindi,
                  helpLabel = if (route == Route.Danger) {
                      if (profile.hindi) "कार्ड" else "Card"
                  } else if (profile.hindi) "मदद" else "Help",
                  helpDescription = if (route == Route.Danger) {
                      if (profile.hindi) "आपातकालीन कार्ड" else "Emergency card"
                  } else if (profile.hindi) "अभी मदद लें" else "Get help now",
                  modifier = Modifier.align(Alignment.BottomCenter).imePadding(),
              )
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
