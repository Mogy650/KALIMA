package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.QuoteEntity
import com.example.data.model.QuoteCategory
import com.example.ui.KalimaViewModel
import com.example.ui.components.KalimaBottomBar
import com.example.ui.navigation.KalimaRoutes
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuoteDesignerScreen
import com.example.ui.screens.QuoteDetailScreen
import com.example.ui.screens.QuotesListScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.KalimaTheme
import com.example.util.QuoteActions
import android.content.Intent
import com.example.notifications.DailyQuoteNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: KalimaViewModel by viewModels {
        val container = (application as KalimaApp).container
        KalimaViewModel.Factory(
            repository = container.quoteRepository,
            settingsDataStore = container.settingsDataStore
        )
    }

    private val pendingDeepLinkQuoteId = MutableStateFlow<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleNotificationIntent(intent)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val deepLinkQuoteId by pendingDeepLinkQuoteId.collectAsStateWithLifecycle()
            KalimaTheme(
                darkTheme = settings.isDarkMode,
                languageCode = settings.languageCode
            ) {
                KalimaAppRoot(
                    viewModel = viewModel,
                    deepLinkQuoteId = deepLinkQuoteId,
                    onDeepLinkConsumed = { pendingDeepLinkQuoteId.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val quoteId = intent?.getLongExtra(DailyQuoteNotificationHelper.EXTRA_QUOTE_ID, -1L) ?: -1L
        if (quoteId > 0L) {
            pendingDeepLinkQuoteId.value = quoteId
            intent?.removeExtra(DailyQuoteNotificationHelper.EXTRA_QUOTE_ID)
        }
    }
}

@Composable
private fun KalimaAppRoot(
    viewModel: KalimaViewModel,
    deepLinkQuoteId: Long?,
    onDeepLinkConsumed: () -> Unit
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allQuotes by viewModel.allQuotes.collectAsStateWithLifecycle()
    val featuredQuotes by viewModel.featuredQuotes.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val quoteOfTheDay by viewModel.quoteOfTheDay.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedSearchCategory by viewModel.selectedSearchCategory.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    val categoryCounts = remember(allQuotes) {
        allQuotes.groupingBy { it.categoryId }.eachCount()
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in setOf(
        KalimaRoutes.HOME,
        KalimaRoutes.CATEGORIES,
        KalimaRoutes.SEARCH,
        KalimaRoutes.FAVORITES
    )

    val copiedMsg = stringResource(R.string.action_copied)
    val addedFavMsg = stringResource(R.string.action_added_favorite)
    val removedFavMsg = stringResource(R.string.action_removed_favorite)
    val shareChooserTitle = stringResource(R.string.share_quote_chooser)
    val shareFooter = stringResource(R.string.share_footer)
    val favoritesClearedMsg = stringResource(R.string.settings_favorites_cleared)
    val notifDisabledMsg = stringResource(R.string.settings_notifications_disabled_msg)
    val notifTestSentMsg = stringResource(R.string.settings_notifications_test_sent)

    LaunchedEffect(deepLinkQuoteId, currentRoute) {
        if (deepLinkQuoteId != null && currentRoute != null && currentRoute != KalimaRoutes.SPLASH) {
            navController.navigate(KalimaRoutes.quoteDetail(deepLinkQuoteId))
            onDeepLinkConsumed()
        }
    }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun formatTimeForToast(hour: Int, minute: Int, languageCode: String): String {
        val isPm = hour >= 12
        val hour12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val period = if (languageCode == "ar") {
            if (isPm) "م" else "ص"
        } else {
            if (isPm) "PM" else "AM"
        }
        return String.format(Locale.US, "%02d:%02d %s", hour12, minute, period)
    }

    fun handleCopy(quote: QuoteEntity) {
        QuoteActions.copyToClipboard(context, quote.text)
        showMessage(copiedMsg)
    }

    fun handleShare(quote: QuoteEntity) {
        QuoteActions.shareText(context, quote.text, shareChooserTitle, shareFooter)
    }

    fun handleToggleFavorite(quote: QuoteEntity) {
        val adding = !quote.isFavorite
        viewModel.toggleFavorite(quote)
        showMessage(if (adding) addedFavMsg else removedFavMsg)
    }

    fun handleDesign(quote: QuoteEntity) {
        navController.navigate(KalimaRoutes.designer(quote.id))
    }

    fun handleOpenDetail(quote: QuoteEntity) {
        navController.navigate(KalimaRoutes.quoteDetail(quote.id))
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(KalimaRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = if (currentRoute == KalimaRoutes.SPLASH) {
            WindowInsets(0, 0, 0, 0)
        } else {
            WindowInsets.safeDrawing
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                KalimaBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route -> navigateTopLevel(route) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = KalimaRoutes.SPLASH,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(KalimaRoutes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(KalimaRoutes.HOME) {
                            popUpTo(KalimaRoutes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(KalimaRoutes.HOME) {
                HomeScreen(
                    quoteOfTheDay = quoteOfTheDay,
                    featuredQuotes = featuredQuotes,
                    categoryCounts = categoryCounts,
                    onNextDailyQuote = viewModel::nextDailyQuote,
                    onCategoryClick = { catId ->
                        navController.navigate(KalimaRoutes.quotesList(catId))
                    },
                    onSeeAllCategories = { navigateTopLevel(KalimaRoutes.CATEGORIES) },
                    onOpenSettings = { navController.navigate(KalimaRoutes.SETTINGS) },
                    onToggleFavorite = ::handleToggleFavorite,
                    onCopy = ::handleCopy,
                    onShare = ::handleShare,
                    onDesign = ::handleDesign,
                    onQuoteClick = ::handleOpenDetail
                )
            }

            composable(KalimaRoutes.CATEGORIES) {
                CategoriesScreen(
                    categoryCounts = categoryCounts,
                    onCategoryClick = { catId ->
                        navController.navigate(KalimaRoutes.quotesList(catId))
                    }
                )
            }

            composable(
                route = KalimaRoutes.QUOTES_LIST_PATTERN,
                arguments = listOf(
                    navArgument(KalimaRoutes.ARG_CATEGORY_ID) { type = NavType.StringType }
                )
            ) { entry ->
                val categoryId = entry.arguments?.getString(KalimaRoutes.ARG_CATEGORY_ID) ?: "wisdom"
                val category = QuoteCategory.fromId(categoryId)
                val quotesFlow = remember(categoryId) { viewModel.observeCategory(categoryId) }
                val quotes by quotesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                QuotesListScreen(
                    category = category,
                    quotes = quotes,
                    isLoading = allQuotes.isEmpty(),
                    onBack = { navController.popBackStack() },
                    onToggleFavorite = ::handleToggleFavorite,
                    onCopy = ::handleCopy,
                    onShare = ::handleShare,
                    onDesign = ::handleDesign,
                    onQuoteClick = ::handleOpenDetail
                )
            }

            composable(KalimaRoutes.FAVORITES) {
                FavoritesScreen(
                    favorites = favorites,
                    onExploreClick = { navigateTopLevel(KalimaRoutes.CATEGORIES) },
                    onToggleFavorite = ::handleToggleFavorite,
                    onCopy = ::handleCopy,
                    onShare = ::handleShare,
                    onDesign = ::handleDesign,
                    onQuoteClick = ::handleOpenDetail
                )
            }

            composable(KalimaRoutes.SEARCH) {
                SearchScreen(
                    query = searchQuery,
                    selectedCategoryId = selectedSearchCategory,
                    results = searchResults,
                    onQueryChange = viewModel::updateSearchQuery,
                    onSelectCategory = viewModel::selectSearchCategory,
                    onToggleFavorite = ::handleToggleFavorite,
                    onCopy = ::handleCopy,
                    onShare = ::handleShare,
                    onDesign = ::handleDesign,
                    onQuoteClick = ::handleOpenDetail
                )
            }

            composable(
                route = KalimaRoutes.QUOTE_DETAIL_PATTERN,
                arguments = listOf(
                    navArgument(KalimaRoutes.ARG_QUOTE_ID) { type = NavType.LongType }
                )
            ) { entry ->
                val quoteId = entry.arguments?.getLong(KalimaRoutes.ARG_QUOTE_ID) ?: -1L
                val currentQuote = remember(allQuotes, quoteId) {
                    allQuotes.firstOrNull { it.id == quoteId }
                }
                val currentIndex = remember(allQuotes, quoteId) {
                    allQuotes.indexOfFirst { it.id == quoteId }
                }
                val previousQuote = remember(allQuotes, currentIndex) {
                    if (currentIndex > 0) allQuotes[currentIndex - 1] else null
                }
                val nextQuote = remember(allQuotes, currentIndex) {
                    if (currentIndex in 0 until allQuotes.lastIndex) allQuotes[currentIndex + 1] else null
                }
                val relatedQuotes = remember(allQuotes, currentQuote) {
                    if (currentQuote == null) {
                        emptyList()
                    } else {
                        allQuotes
                            .filter { it.categoryId == currentQuote.categoryId && it.id != currentQuote.id }
                            .take(4)
                    }
                }

                QuoteDetailScreen(
                    quote = currentQuote,
                    relatedQuotes = relatedQuotes,
                    onBack = { navController.popBackStack() },
                    onCategoryClick = { catId ->
                        navController.navigate(KalimaRoutes.quotesList(catId))
                    },
                    onSelectQuote = { selected ->
                        navController.navigate(KalimaRoutes.quoteDetail(selected.id)) {
                            popUpTo(KalimaRoutes.QUOTE_DETAIL_PATTERN) { inclusive = true }
                        }
                    },
                    onPreviousQuote = previousQuote?.let { prev ->
                        {
                            navController.navigate(KalimaRoutes.quoteDetail(prev.id)) {
                                popUpTo(KalimaRoutes.QUOTE_DETAIL_PATTERN) { inclusive = true }
                            }
                        }
                    },
                    onNextQuote = nextQuote?.let { next ->
                        {
                            navController.navigate(KalimaRoutes.quoteDetail(next.id)) {
                                popUpTo(KalimaRoutes.QUOTE_DETAIL_PATTERN) { inclusive = true }
                            }
                        }
                    },
                    onToggleFavorite = ::handleToggleFavorite,
                    onCopy = ::handleCopy,
                    onShare = ::handleShare,
                    onDesign = ::handleDesign
                )
            }

            composable(
                route = KalimaRoutes.DESIGNER_PATTERN,
                arguments = listOf(
                    navArgument(KalimaRoutes.ARG_QUOTE_ID) { type = NavType.LongType }
                )
            ) { entry ->
                val quoteId = entry.arguments?.getLong(KalimaRoutes.ARG_QUOTE_ID) ?: -1L
                var quoteText by remember(quoteId) {
                    mutableStateOf(allQuotes.firstOrNull { it.id == quoteId }?.text.orEmpty())
                }
                LaunchedEffect(quoteId) {
                    if (quoteText.isBlank()) {
                        quoteText = viewModel.getQuoteById(quoteId)?.text
                            ?: allQuotes.firstOrNull()?.text.orEmpty()
                    }
                }
                QuoteDesignerScreen(
                    initialQuoteText = quoteText,
                    defaultWatermark = settings.showWatermark,
                    onBack = { navController.popBackStack() },
                    onShowMessage = ::showMessage
                )
            }

            composable(KalimaRoutes.SETTINGS) {
                val appContext = context.applicationContext
                SettingsScreen(
                    settings = settings,
                    totalQuotesCount = allQuotes.size,
                    favoritesCount = favorites.size,
                    onBack = { navController.popBackStack() },
                    onDarkModeChange = viewModel::setDarkMode,
                    onLanguageChange = viewModel::setLanguage,
                    onShowWatermarkChange = viewModel::setShowWatermark,
                    onDailyNotificationToggle = { enabled ->
                        viewModel.setDailyNotificationEnabled(enabled)
                        if (enabled) {
                            DailyQuoteNotificationHelper.scheduleDailyReminder(
                                appContext,
                                settings.notificationHour,
                                settings.notificationMinute
                            )
                            val formatted = formatTimeForToast(
                                settings.notificationHour,
                                settings.notificationMinute,
                                settings.languageCode
                            )
                            showMessage(context.getString(R.string.settings_notifications_enabled_msg, formatted))
                        } else {
                            DailyQuoteNotificationHelper.cancelDailyReminder(appContext)
                            showMessage(notifDisabledMsg)
                        }
                    },
                    onNotificationTimeChange = { hour, minute ->
                        viewModel.setNotificationTime(hour, minute)
                        if (settings.dailyNotificationEnabled) {
                            DailyQuoteNotificationHelper.scheduleDailyReminder(appContext, hour, minute)
                        }
                        val formatted = formatTimeForToast(hour, minute, settings.languageCode)
                        showMessage(context.getString(R.string.settings_notifications_enabled_msg, formatted))
                    },
                    onSendTestNotification = {
                        val quote = quoteOfTheDay ?: allQuotes.firstOrNull()
                        if (quote != null) {
                            val sent = DailyQuoteNotificationHelper.showDailyQuoteNotification(
                                context = appContext,
                                quote = quote,
                                languageCode = settings.languageCode
                            )
                            if (sent) {
                                showMessage(notifTestSentMsg)
                            }
                        }
                    },
                    onShowMessage = ::showMessage,
                    onClearFavorites = {
                        viewModel.clearAllFavorites()
                        showMessage(favoritesClearedMsg)
                    }
                )
            }
        }
    }
}
