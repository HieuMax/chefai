package com.chefai.cooking.presentation.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.navigation.AppNavHost
import com.chefai.cooking.base.presentation.navigation.AppNavigationScaffold
import com.chefai.cooking.base.presentation.navigation.Home
import com.chefai.cooking.base.presentation.navigation.Navigator
import com.chefai.cooking.base.presentation.navigation.OnboardingGraph
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Spacing
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var navigator: Navigator

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChefAiTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                MainContent(
                    state = state,
                    navigator = navigator,
                    onRetry = { viewModel.onEvent(MainEvent.Retry) },
                )
            }
        }
    }
}

@Composable
private fun MainContent(state: MainState, navigator: Navigator, onRetry: () -> Unit) {
    when (state) {
        // Plain background while reading storage: never flash onboarding to a returning user.
        MainState.Loading -> Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        )
        MainState.Error -> StartupError(onRetry)
        MainState.Onboarding, MainState.Home -> {
            val navController = rememberNavController()
            DisposableEffect(navController) {
                navigator.setNav(navController)
                onDispose { navigator.clearNav(navController) }
            }
            AppNavigationScaffold(
                navController = navController,
                onDestinationSelected = navigator::navigateToTopLevel,
            ) {
                AppNavHost(
                    navController = navController,
                    navigator = navigator,
                    startDestination = if (state == MainState.Home) Home else OnboardingGraph,
                )
            }
        }
    }
}

@Composable
private fun StartupError(onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing4, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(Spacing.spacing6),
    ) {
        Text(
            text = stringResource(R.string.startup_error),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        PrimaryButton(text = stringResource(R.string.action_retry), onClick = onRetry)
    }
}
