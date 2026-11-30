package com.lt.calculator.core.di

import android.content.Context
import com.lt.calculator.core.engine.MathExpressionEngine
import com.lt.calculator.core.feedback.FeedbackManager
import com.lt.calculator.data.local.db.LtCalculatorDatabase
import com.lt.calculator.data.local.preferences.PreferencesRepository
import com.lt.calculator.data.repository.HistoryRepository
import com.lt.calculator.domain.usecase.EvaluateExpressionUseCase

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: LtCalculatorDatabase by lazy {
        LtCalculatorDatabase.getInstance(appContext)
    }

    val historyRepository: HistoryRepository by lazy {
        HistoryRepository(database.calculationHistoryDao())
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(appContext)
    }

    val mathEngine: MathExpressionEngine by lazy {
        MathExpressionEngine()
    }

    val feedbackManager: FeedbackManager by lazy {
        FeedbackManager(appContext)
    }

    val evaluateExpressionUseCase: EvaluateExpressionUseCase by lazy {
        EvaluateExpressionUseCase(mathEngine, historyRepository)
    }
}
