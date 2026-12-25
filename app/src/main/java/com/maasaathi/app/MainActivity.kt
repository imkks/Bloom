package com.maasaathi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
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
import com.maasaathi.app.data.ReminderWorker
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
import com.maasaathi.app.ui.theme.MaaSaathiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaaSaathiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MaaApp()
                }
            }
        }
    }
}

@Composable
fun MaaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { MaaDatabase.get(context) }
    val dao = remember { db.dao() }
    val listsDao = remember { db.listsDao() }
    val ultrasoundDao = remember { db.ultrasoundDao() }
    val profileStore = remember { ProfileStore(context) }
    val speaker = remember { Speaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }

    val profileState by profileStore.profile.collectAsState(initial = null)
    val profile: Profile? = profileState

    var routeName by rememberSaveable { mutableStateOf("") }
    val backStack = remember { mutableStateListOf<Route>() }
    var selectedWeek by rememberSaveable { mutableIntStateOf(24) }
    var selectedTopic by rememberSaveable { mutableStateOf("") }

    if (profile == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val startRoute = if (profile.onboarded) Route.Today else Route.OnboardingLanguage
    val route = routeName.takeIf { it.isNotEmpty() }
        ?.let { runCatching { Route.valueOf(it) }.getOrNull() } ?: startRoute

    fun navigate(next: Route) {
        if (next == route) return
        backStack.add(route)
        routeName = next.name
    }
    fun goBack() {
        val prev = backStack.removeLastOrNull()
        routeName = (prev ?: startRoute).name
    }

    BackHandler(enabled = backStack.isNotEmpty()) { goBack() }

    LaunchedEffect(profile.remindersEnabled, profile.discreetNotifications, profile.language) {
        if (profile.onboarded) {
            ReminderWorker.schedule(
                context, profile.remindersEnabled,
                profile.discreetNotifications, profile.language == "hi"
            )
        }
    }

    val env = AppEnv(
        context = context, dao = dao, listsDao = listsDao,
        ultrasoundDao = ultrasoundDao, profileStore = profileStore,
        speaker = speaker, scope = scope, profile = profile,
        navigate = ::navigate, goBack = ::goBack,
        openWeek = { week -> selectedWeek = week; navigate(Route.WeekGuide) },
        openTopic = { id -> selectedTopic = id; navigate(Route.TopicDetail) }
    )

    // User text-size preference multiplies system font scale.
    val density = LocalDensity.current
    val scaled = remember(density, profile.textScale) {
        Density(density.density, density.fontScale * profile.textScale)
    }
    CompositionLocalProvider(LocalDensity provides scaled) {
        when (route) {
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
