package ru.pushelectrotrans.pushkinskoemetro.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import ru.pushelectrotrans.pushkinskoemetro.BuildConfig
import ru.pushelectrotrans.pushkinskoemetro.R
import ru.pushelectrotrans.pushkinskoemetro.data.AppPreferences
import ru.pushelectrotrans.pushkinskoemetro.data.RouteCalculator
import ru.pushelectrotrans.pushkinskoemetro.model.Station
import ru.pushelectrotrans.pushkinskoemetro.update.UpdateCheckResult
import ru.pushelectrotrans.pushkinskoemetro.update.UpdateManager
import ru.pushelectrotrans.pushkinskoemetro.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetroApp() {
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }

    var english by remember { mutableStateOf(prefs.english) }
    var themeMode by remember { mutableStateOf(prefs.themeMode) }

    LocaleHelper.apply(context, english)

    var tab by remember { mutableIntStateOf(0) }
    var futureTab by remember { mutableStateOf(false) }

    var selectedStation by remember { mutableStateOf<Station?>(null) }
    var detailsStation by remember { mutableStateOf<Station?>(null) }
    var schemeStation by remember { mutableStateOf<Station?>(null) }
    var showStationScheme by remember { mutableStateOf(false) }

    var routeFrom by remember { mutableStateOf<Station?>(null) }
    var routeTo by remember { mutableStateOf<Station?>(null) }

    var favorites by remember { mutableStateOf(prefs.favorites) }
    var visited by remember { mutableStateOf(prefs.visited) }

    var showSplash by remember { mutableStateOf(true) }
    var availableUpdate by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        when (val result = UpdateManager(context).check()) {
            is UpdateCheckResult.Available -> availableUpdate = result.info.versionName
            else -> Unit
        }
    }

    LaunchedEffect(english) { prefs.english = english }
    LaunchedEffect(themeMode) { prefs.themeMode = themeMode }
    LaunchedEffect(favorites) { prefs.favorites = favorites }
    LaunchedEffect(visited) { prefs.visited = visited }

    LaunchedEffect(Unit) {
        delay(1_800)
        showSplash = false
    }

    fun toggleFavorite(station: Station) {
        val updated = if (station.id in favorites) {
            favorites - station.id
        } else {
            favorites + station.id
        }
        favorites = updated
        prefs.favorites = updated
    }

    fun toggleVisited(station: Station) {
        val updated = if (station.id in visited) {
            visited - station.id
        } else {
            visited + station.id
        }
        visited = updated
        prefs.visited = updated
    }

    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    DisposableEffect(darkTheme) {
        (context as? Activity)?.window?.let { window ->
            window.statusBarColor = if (darkTheme) {
                NightBackground.toArgb()
            } else {
                Navy.toArgb()
            }
            window.navigationBarColor = if (darkTheme) {
                NightBackground.toArgb()
            } else {
                Color.White.toArgb()
            }

            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
        onDispose { }
    }

    val routePath = remember(routeFrom, routeTo) {
        RouteCalculator.route(routeFrom, routeTo)
    }

    BackHandler(
        enabled = !showSplash && detailsStation == null &&
            selectedStation == null && !showStationScheme
    ) {
        if (tab != 0) tab = 0
    }

    MaterialTheme(colorScheme = metroColorScheme(darkTheme)) {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    stringResource(R.string.app_name),
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                                Text(
                                    stringResource(
                                        R.string.version_format,
                                        BuildConfig.VERSION_NAME
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = tab == 0,
                            onClick = { tab = 0; selectedStation = null; detailsStation = null },
                            icon = { Icon(Icons.Default.Home, null) },
                            label = { Text(stringResource(R.string.nav_home)) }
                        )
                        NavigationBarItem(
                            selected = tab == 1,
                            onClick = { tab = 1; selectedStation = null; detailsStation = null },
                            icon = { Icon(Icons.Default.Map, null) },
                            label = { Text(stringResource(R.string.nav_map)) }
                        )
                        NavigationBarItem(
                            selected = tab == 2,
                            onClick = { tab = 2; selectedStation = null; detailsStation = null },
                            icon = { Icon(Icons.Default.Train, null) },
                            label = { Text(stringResource(R.string.nav_stations)) }
                        )
                        NavigationBarItem(
                            selected = tab == 3,
                            onClick = { tab = 3; selectedStation = null; detailsStation = null },
                            icon = { Icon(Icons.Default.Settings, null) },
                            label = { Text(stringResource(R.string.nav_settings)) }
                        )
                    }
                }
            ) { padding ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    AnimatedContent(
                        targetState = tab,
                        transitionSpec = {
                            (
                                fadeIn(tween(250)) + slideInHorizontally(
                                    initialOffsetX = { it / 14 },
                                    animationSpec = tween(250)
                                )
                            ).togetherWith(
                                fadeOut(tween(180)) + slideOutHorizontally(
                                    targetOffsetX = { -it / 14 },
                                    animationSpec = tween(180)
                                )
                            )
                        },
                        label = "tab_transition"
                    ) { currentTab ->
                        when (currentTab) {
                            0 -> HomeScreen(
                                english = english,
                                routeFrom = routeFrom,
                                routeTo = routeTo,
                                favorites = favorites,
                                visited = visited,
                                updateVersion = availableUpdate,
                                onOpenSettings = { tab = 3 },
                                onOpenMap = {
                                    futureTab = false
                                    tab = 1
                                },
                                onOpenStations = { tab = 2 },
                                onOpenFuture = {
                                    futureTab = true
                                    tab = 1
                                },
                                onBuildRoute = { from, to ->
                                    routeFrom = from
                                    routeTo = to
                                    futureTab = false
                                    tab = 1
                                }
                            )

                            1 -> MapScreen(
                                english = english,
                                future = futureTab,
                                onFutureChange = { futureTab = it },
                                routeFrom = routeFrom,
                                routeTo = routeTo,
                                routePath = routePath,
                                onClearRoute = {
                                    routeFrom = null
                                    routeTo = null
                                },
                                onSwapRoute = {
                                    val temporary = routeFrom
                                    routeFrom = routeTo
                                    routeTo = temporary
                                },
                                onStationClick = { selectedStation = it }
                            )

                            2 -> {
                                val station = detailsStation
                                if (station == null) {
                                    StationListScreen(
                                        english = english,
                                        favorites = favorites,
                                        visited = visited,
                                        onSelect = { detailsStation = it }
                                    )
                                } else {
                                    StationDetailsScreen(
                                        station = station,
                                        english = english,
                                        isFavorite = station.id in favorites,
                                        isVisited = station.id in visited,
                                        onBack = { detailsStation = null },
                                        onScheme = {
                                            schemeStation = station
                                            showStationScheme = true
                                        },
                                        onFavoriteToggle = { toggleFavorite(station) },
                                        onVisitToggle = { toggleVisited(station) }
                                    )
                                }
                            }

                            3 -> SettingsScreen(
                                english = english,
                                themeMode = themeMode,
                                onLanguage = { value ->
                                    LocaleHelper.apply(context, value)
                                    prefs.english = value
                                    english = value
                                },
                                onTheme = { themeMode = it }
                            )
                        }
                    }
                }
            }

            val station = selectedStation
            if (station != null) {
                StationInfoDialog(
                    station = station,
                    english = english,
                    isFavorite = station.id in favorites,
                    onDismiss = { selectedStation = null },
                    onFrom = {
                        routeFrom = station
                        selectedStation = null
                        futureTab = false
                        tab = 1
                    },
                    onTo = {
                        routeTo = station
                        selectedStation = null
                        futureTab = false
                        tab = 1
                    },
                    onScheme = {
                        schemeStation = station
                        selectedStation = null
                        showStationScheme = true
                    },
                    onFavoriteToggle = { toggleFavorite(station) }
                )
            }

            val scheme = schemeStation
            if (showStationScheme && scheme != null) {
                StationSchemeViewer(
                    station = scheme,
                    english = english,
                    darkTheme = darkTheme,
                    onDismiss = {
                        showStationScheme = false
                        schemeStation = null
                    }
                )
            }

            if (showSplash) {
                SplashScreen(
                    darkTheme = darkTheme,
                    onSkip = { showSplash = false }
                )
            }
        }
    }
}
