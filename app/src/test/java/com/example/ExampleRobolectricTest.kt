package com.example

import android.content.Context
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.lt.calculator.core.di.AppContainer
import com.lt.calculator.data.local.db.CalculationHistoryEntity
import com.lt.calculator.data.local.db.LtCalculatorDatabase
import com.lt.calculator.ui.LtCalculatorApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: LtCalculatorDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, LtCalculatorDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `read app name from resources`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("LT Calculator", appName)
    }

    @Test
    fun `room history persistence inserts toggles and clears entries`() = runTest {
        val dao = db.calculationHistoryDao()
        val id = dao.insert(
            CalculationHistoryEntity(
                expression = "2^10",
                result = "1024",
                exactFraction = null,
                modeName = "Calculate",
                angleUnit = "DEG",
                isSaved = false
            )
        )
        val initial = dao.observeAll().first()
        assertEquals(1, initial.size)
        assertEquals("1024", initial[0].result)

        dao.setSaved(id, true)
        val saved = dao.observeSaved().first()
        assertEquals(1, saved.size)
        assertTrue(saved[0].isSaved)

        dao.clearUnsaved()
        assertEquals(1, dao.observeAll().first().size)

        dao.clearAll()
        assertTrue(dao.observeAll().first().isEmpty())
    }

    @Test
    fun `calculator main screen evaluates 7 times 8 to 56`() {
        val container = AppContainer(context)
        composeRule.setContent {
            LtCalculatorApp(appContainer = container, showSplash = false)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("key_7").performClick()
        composeRule.onNodeWithTag("key_mul").performClick()
        composeRule.onNodeWithTag("key_8").performClick()
        composeRule.onNodeWithTag("key_equals").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("calculator_result").assertTextEquals("56")
    }
}
