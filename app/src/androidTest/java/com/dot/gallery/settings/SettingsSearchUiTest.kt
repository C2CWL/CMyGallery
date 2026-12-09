package com.dot.gallery.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.dot.gallery.R
import com.dot.gallery.core.DefaultEventHandler
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.feature_node.domain.model.UIEvent
import com.dot.gallery.feature_node.presentation.settings.SettingsScreen
import com.dot.gallery.feature_node.presentation.util.Screen
import com.dot.gallery.ui.theme.GalleryTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsSearchUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun dashboardClearsEmptySearchAndOpensMatchingSettingsScreen() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val events = DefaultEventHandler()
        composeRule.setContent {
            GalleryTheme {
                CompositionLocalProvider(LocalEventHandler provides events) {
                    SettingsScreen()
                }
            }
        }

        val search = composeRule.onNodeWithTag("settings_search_field")
        search.performTextInput("不存在abcde")
        composeRule.onNodeWithText(context.getString(R.string.settings_search_empty)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(context.getString(R.string.help_search_clear)).performClick()

        search.performTextInput("隐藏相册")
        composeRule.onNodeWithText(context.getString(R.string.ignored_albums)).performClick()
        val event = runBlocking { withTimeout(2_000) { events.updaterFlow.first() } }
        assertEquals(UIEvent.NavigationRouteEvent(Screen.IgnoredScreen()), event)
    }

    @Test
    fun dashboardVideoAutoplaySearchOpensPlaybackOptions() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val events = DefaultEventHandler()
        composeRule.setContent {
            GalleryTheme {
                CompositionLocalProvider(LocalEventHandler provides events) {
                    SettingsScreen()
                }
            }
        }

        composeRule.onNodeWithTag("settings_search_field").performTextInput("autoplay")
        composeRule.onNodeWithText(context.getString(R.string.auto_play_video)).performClick()
        val event = runBlocking { withTimeout(2_000) { events.updaterFlow.first() } }
        assertEquals(UIEvent.NavigationRouteEvent(Screen.VideoPlaybackSettingsScreen()), event)
    }
}
