package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches Harbor Secrets`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Harbor Secrets", context.getString(R.string.app_name))
    }

    @Test
    fun `main activity launches and navigates across all tabs without crashing`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("merge_grid_board").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_energy_button").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_cafe").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_album").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_merge").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("merge_grid_board").assertIsDisplayed()
    }
}
