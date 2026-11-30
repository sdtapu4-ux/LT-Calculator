package com.lt.calculator.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lt.calculator.core.di.AppContainer
import com.lt.calculator.core.model.CalculatorMode
import com.lt.calculator.presentation.CalculatorViewModel
import com.lt.calculator.presentation.navigation.LtRoutes
import com.lt.calculator.ui.calculator.CalculatorScreen
import com.lt.calculator.ui.calculator.ModesHubScreen
import com.lt.calculator.ui.equation.DifferentiationScreen
import com.lt.calculator.ui.equation.EquationScreen
import com.lt.calculator.ui.equation.InequalityScreen
import com.lt.calculator.ui.equation.IntegrationScreen
import com.lt.calculator.ui.equation.TableScreen
import com.lt.calculator.ui.history.HistoryScreen
import com.lt.calculator.ui.matrix.MatrixScreen
import com.lt.calculator.ui.scientific.BaseNScreen
import com.lt.calculator.ui.scientific.ComplexScreen
import com.lt.calculator.ui.scientific.ScientificToolsScreen
import com.lt.calculator.ui.scientific.VectorScreen
import com.lt.calculator.ui.settings.SettingsScreen
import com.lt.calculator.ui.statistics.StatisticsScreen
import com.lt.calculator.ui.theme.AmbientLightingBackground
import com.lt.calculator.ui.theme.CinematicSplashOverlay
import com.lt.calculator.ui.theme.LTCalculatorTheme

@Composable
fun LtCalculatorApp(
    appContainer: AppContainer,
    showSplash: Boolean = true
) {
    val calcViewModel: CalculatorViewModel = viewModel(
        factory = CalculatorViewModel.Factory(appContainer)
    )
    val prefs by calcViewModel.preferences.collectAsStateWithLifecycle()
    var splashVisible by remember { mutableStateOf(showSplash) }
    val navController = rememberNavController()

    LTCalculatorTheme(
        themeMode = prefs.themeMode,
        reducedMotion = prefs.reducedMotion
    ) {
        AmbientLightingBackground(
            reducedMotion = prefs.reducedMotion,
            showParticles = prefs.showParticles
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = LtRoutes.CALCULATE,
                    enterTransition = {
                        if (prefs.reducedMotion) fadeIn(tween(0))
                        else fadeIn(tween(220)) + slideInHorizontally(tween(240)) { it / 12 }
                    },
                    exitTransition = {
                        if (prefs.reducedMotion) fadeOut(tween(0))
                        else fadeOut(tween(180))
                    },
                    popEnterTransition = {
                        if (prefs.reducedMotion) fadeIn(tween(0))
                        else fadeIn(tween(200))
                    },
                    popExitTransition = {
                        if (prefs.reducedMotion) fadeOut(tween(0))
                        else fadeOut(tween(200)) + slideOutHorizontally(tween(220)) { it / 12 }
                    }
                ) {
                    composable(LtRoutes.CALCULATE) {
                        CalculatorScreen(
                            viewModel = calcViewModel,
                            onOpenModes = { navController.navigate(LtRoutes.MODES) },
                            onOpenTools = { navController.navigate(LtRoutes.TOOLS) },
                            onOpenHistory = { navController.navigate(LtRoutes.HISTORY) },
                            onOpenSettings = { navController.navigate(LtRoutes.SETTINGS) }
                        )
                    }

                    composable(LtRoutes.MODES) {
                        ModesHubScreen(
                            onSelectMode = { mode ->
                                val target = when (mode) {
                                    CalculatorMode.CALCULATE -> {
                                        navController.popBackStack()
                                        return@ModesHubScreen
                                    }
                                    CalculatorMode.COMPLEX -> LtRoutes.COMPLEX
                                    CalculatorMode.BASE_N -> LtRoutes.BASE_N
                                    CalculatorMode.MATRIX -> LtRoutes.MATRIX
                                    CalculatorMode.VECTOR -> LtRoutes.VECTOR
                                    CalculatorMode.STATISTICS -> LtRoutes.STATISTICS
                                    CalculatorMode.EQUATION -> LtRoutes.EQUATION
                                    CalculatorMode.INEQUALITY -> LtRoutes.INEQUALITY
                                    CalculatorMode.TABLE -> LtRoutes.TABLE
                                    CalculatorMode.INTEGRATION -> LtRoutes.INTEGRATION
                                    CalculatorMode.DIFFERENTIATION -> LtRoutes.DIFFERENTIATION
                                }
                                navController.navigate(target)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LtRoutes.COMPLEX) {
                        ComplexScreen(angleUnit = prefs.angleUnit, onBack = { navController.popBackStack() })
                    }
                    composable(LtRoutes.BASE_N) {
                        BaseNScreen(onBack = { navController.popBackStack() })
                    }
                    composable(LtRoutes.MATRIX) {
                        MatrixScreen(onBack = { navController.popBackStack() })
                    }
                    composable(LtRoutes.VECTOR) {
                        VectorScreen(angleUnit = prefs.angleUnit, onBack = { navController.popBackStack() })
                    }
                    composable(LtRoutes.STATISTICS) {
                        StatisticsScreen(onBack = { navController.popBackStack() })
                    }
                    composable(LtRoutes.EQUATION) {
                        EquationScreen(angleUnit = prefs.angleUnit, onBack = { navController.popBackStack() })
                    }
                    composable(LtRoutes.INEQUALITY) {
                        InequalityScreen(onBack = { navController.popBackStack() })
                    }
                    composable(LtRoutes.TABLE) {
                        TableScreen(angleUnit = prefs.angleUnit, onBack = { navController.popBackStack() })
                    }
                    composable(LtRoutes.INTEGRATION) {
                        IntegrationScreen(angleUnit = prefs.angleUnit, onBack = { navController.popBackStack() })
                    }
                    composable(LtRoutes.DIFFERENTIATION) {
                        DifferentiationScreen(angleUnit = prefs.angleUnit, onBack = { navController.popBackStack() })
                    }

                    composable(LtRoutes.TOOLS) {
                        ScientificToolsScreen(
                            angleUnit = prefs.angleUnit,
                            onInsertConstant = { value ->
                                calcViewModel.insertFromExternal(value)
                                navController.popBackStack(LtRoutes.CALCULATE, inclusive = false)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LtRoutes.HISTORY) {
                        HistoryScreen(
                            viewModel = calcViewModel,
                            onSelectExpression = { expr ->
                                calcViewModel.loadExpressionFromHistory(expr)
                                navController.popBackStack(LtRoutes.CALCULATE, inclusive = false)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LtRoutes.SETTINGS) {
                        SettingsScreen(
                            viewModel = calcViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                if (splashVisible) {
                    CinematicSplashOverlay(
                        reducedMotion = prefs.reducedMotion,
                        onFinished = { splashVisible = false }
                    )
                }
            }
        }
    }
}
