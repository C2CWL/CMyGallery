/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.settings

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SettingsSuggest
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dot.gallery.R
import com.dot.gallery.core.LocalEventHandler
import com.dot.gallery.core.Position
import com.dot.gallery.core.Settings
import com.dot.gallery.core.SettingsEntity
import com.dot.gallery.core.navigate
import com.dot.gallery.core.presentation.components.AppSearchField
import com.dot.gallery.feature_node.presentation.help.data.SettingsSearchRegistry
import com.dot.gallery.feature_node.presentation.settings.components.BaseSettingsScreen
import com.dot.gallery.feature_node.presentation.settings.components.SettingsAppHeader
import com.dot.gallery.feature_node.presentation.settings.components.SettingsAppHeaderCompact
import com.dot.gallery.feature_node.presentation.settings.components.SettingsItem
import com.dot.gallery.feature_node.presentation.settings.components.rememberPreference
import com.dot.gallery.cloud.core.ProviderType
import com.dot.gallery.feature_node.presentation.util.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    @Composable
    fun rememberDashboardSettings(developerMode: Boolean): SnapshotStateList<SettingsEntity> {
        val eventHandler = LocalEventHandler.current
        val appearancePref = rememberPreference(
            icon = Icons.Outlined.Palette,
            title = stringResource(R.string.settings_appearance),
            onClick = {
                eventHandler.navigate(Screen.ColorPaletteScreen())
            },
            screenPosition = Position.Top
        )
        val timelineAlbumsPref = rememberPreference(
            icon = Icons.Outlined.GridView,
            title = stringResource(R.string.settings_timeline_albums),
            onClick = {
                eventHandler.navigate(Screen.SettingsTimelineAlbumsScreen())
            },
            screenPosition = Position.Middle
        )
        val mediaViewerPref = rememberPreference(
            icon = Icons.Outlined.Fullscreen,
            title = stringResource(R.string.settings_media_viewer),
            onClick = {
                eventHandler.navigate(Screen.SettingsMediaViewerScreen())
            },
            screenPosition = Position.Bottom
        )
        val navigationPref = rememberPreference(
            icon = Icons.Outlined.Explore,
            title = stringResource(R.string.settings_navigation),
            onClick = {
                eventHandler.navigate(Screen.SettingsNavigationScreen())
            },
            screenPosition = Position.Top
        )
        val generalPref = rememberPreference(
            icon = Icons.Outlined.Dashboard,
            title = stringResource(R.string.settings_general),
            onClick = {
                eventHandler.navigate(Screen.SettingsGeneralScreen())
            },
            screenPosition = Position.Middle
        )
        val securityPref = rememberPreference(
            icon = Icons.Outlined.Shield,
            title = stringResource(R.string.settings_security),
            onClick = {
                eventHandler.navigate(Screen.SettingsSecurityScreen())
            },
            screenPosition = Position.Bottom
        )
        val backupPref = rememberPreference(
            icon = Icons.Outlined.Backup,
            title = stringResource(R.string.settings_backup),
            onClick = {
                eventHandler.navigate(Screen.SettingsBackupScreen())
            },
            screenPosition = Position.Top
        )
        val hasCloudProviders = remember { ProviderType.hasAnyRemoteProvider() }
        val cloudPref = if (hasCloudProviders) rememberPreference(
            icon = Icons.Outlined.Cloud,
            title = stringResource(R.string.settings_cloud_accounts),
            onClick = {
                eventHandler.navigate(Screen.CloudAccountsScreen())
            },
            screenPosition = Position.Middle
        ) else null
        val smartPref = rememberPreference(
            icon = Icons.Outlined.SettingsSuggest,
            title = stringResource(R.string.ai_category),
            onClick = {
                eventHandler.navigate(Screen.SettingsSmartFeaturesScreen())
            },
            screenPosition = Position.Bottom
        )
        val helpPref = rememberPreference(
            icon = Icons.AutoMirrored.Outlined.HelpOutline,
            title = stringResource(R.string.help_title),
            onClick = {
                eventHandler.navigate(Screen.HelpScreen())
            },
            screenPosition = if (developerMode) Position.Top else Position.Alone
        )
        val developerPref = if (developerMode) rememberPreference(
            icon = Icons.Outlined.BugReport,
            title = stringResource(R.string.dev_menu_title),
            onClick = {
                eventHandler.navigate(Screen.DeveloperScreen())
            },
            screenPosition = Position.Bottom
        ) else null
        return remember(
            appearancePref, timelineAlbumsPref, mediaViewerPref,
            navigationPref, generalPref, securityPref, backupPref, cloudPref, smartPref, helpPref,
            developerPref
        ) {
            mutableStateListOf<SettingsEntity>(
                appearancePref, timelineAlbumsPref, mediaViewerPref,
                navigationPref, generalPref, securityPref, backupPref,
            ).apply {
                if (cloudPref != null) add(cloudPref)
                addAll(listOf(smartPref, helpPref))
                if (developerPref != null) add(developerPref)
            }
        }
    }

    var bannerDismissed by Settings.Misc.rememberHeaderBannerDismissed()
    var developerMode by Settings.Misc.rememberDeveloperMode()
    val context = LocalContext.current
    val unlockedMessage = stringResource(R.string.dev_unlocked)
    val onDeveloperUnlocked = {
        developerMode = true
        Toast.makeText(context, unlockedMessage, Toast.LENGTH_LONG).show()
    }

    var query by rememberSaveable { mutableStateOf("") }
    val isSearching = query.isNotBlank()
    val eventHandler = LocalEventHandler.current
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val hasCloudProviders = remember { ProviderType.hasAnyRemoteProvider() }
    val registeredSettings by SettingsSearchRegistry.entries.collectAsStateWithLifecycle()
    val resources = LocalResources.current
    val rankedResults = if (isSearching) {
        val entries = remember(context, resources.configuration, hasCloudProviders, developerMode, registeredSettings) {
            buildDashboardSettingsSearchIndex(context, hasCloudProviders, developerMode)
        }
        remember(query, entries) { findSettings(entries, query) }
    } else emptyList()
    val noResults = stringResource(R.string.settings_search_empty)
    val searchSettings = remember(rankedResults, noResults, eventHandler, focusManager) {
        mutableStateListOf<SettingsEntity>().apply {
            if (rankedResults.isEmpty()) {
                add(SettingsEntity.Preference(title = noResults, enabled = false))
            } else {
                rankedResults.forEach { result ->
                    add(SettingsEntity.Preference(
                        title = result.title,
                        summary = result.section.takeUnless { it == result.title },
                        onClick = {
                            focusManager.clearFocus()
                            eventHandler.navigate(result.route)
                        }
                    ))
                }
            }
        }
    }
    BackHandler(enabled = isSearching) {
        focusManager.clearFocus()
        query = ""
    }
    LaunchedEffect(query) {
        if (isSearching) listState.scrollToItem(0)
    }

    BaseSettingsScreen(
        title = stringResource(R.string.settings_title),
        searchField = {
            AppSearchField(
                query = query,
                onQueryChange = { query = it },
                hint = stringResource(R.string.settings_search_hint),
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                    .testTag("settings_search_field"),
            )
        },
        listState = listState,
        focusFirstSetting = !isSearching,
        topContent = if (!isSearching && !bannerDismissed) {
            {
                SettingsAppHeader(
                    onDismiss = { bannerDismissed = true },
                    developerModeEnabled = developerMode,
                    onDeveloperUnlocked = onDeveloperUnlocked,
                )
            }
        } else null,
        bottomContent = if (!isSearching && bannerDismissed) {
            {
                SettingsAppHeaderCompact(
                    onRestore = { bannerDismissed = false },
                    developerModeEnabled = developerMode,
                    onDeveloperUnlocked = onDeveloperUnlocked,
                )
            }
        } else null,
        settingsList = if (isSearching) searchSettings else rememberDashboardSettings(developerMode),
        settingsBuilder = { setting, _, modifier ->
            SettingsItem(
                item = setting,
                modifier = modifier,
                customIcon = { icon, _, _ ->
                    if (icon != null) DashboardBadge(icon)
                }
            )
        }
    )
}

@Composable
private fun DashboardBadge(icon: ImageVector) {
    val background = when (icon) {
        Icons.Outlined.Palette -> Color(0xFFD4417F)
        Icons.Outlined.GridView, Icons.Outlined.Backup -> Color(0xFF346FE2)
        Icons.Outlined.Fullscreen, Icons.Outlined.SettingsSuggest -> Color(0xFF7952D9)
        Icons.Outlined.Explore, Icons.Outlined.Cloud -> Color(0xFF00877E)
        Icons.Outlined.Dashboard -> Color(0xFFCC7017)
        Icons.Outlined.Shield -> Color(0xFF299348)
        Icons.Outlined.BugReport -> Color(0xFFCE453E)
        else -> Color(0xFF586780)
    }
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(28.dp).background(background, RoundedCornerShape(8.dp)).padding(4.dp)
    )
}
