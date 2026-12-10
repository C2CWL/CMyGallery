package com.dot.gallery.feature_node.presentation.settings.subsettings

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.dot.gallery.BuildConfig
import com.dot.gallery.R
import com.dot.gallery.core.Position
import com.dot.gallery.core.Settings
import com.dot.gallery.core.SettingsEntity
import com.dot.gallery.core.presentation.components.NavigationBackButton
import com.dot.gallery.feature_node.presentation.location.MapAppearance
import com.dot.gallery.feature_node.presentation.settings.components.ChooserPreferenceDetailScreen
import com.dot.gallery.feature_node.presentation.settings.components.PreferenceOption
import com.dot.gallery.feature_node.presentation.settings.components.RequestInitialSettingsFocus
import com.dot.gallery.feature_node.presentation.settings.components.SettingsItem
import com.dot.gallery.feature_node.presentation.settings.components.SwitchPreferenceDetailScreen
import com.dot.gallery.feature_node.presentation.settings.components.rememberPreference
import com.dot.gallery.feature_node.presentation.settings.components.rememberSwitchPreference
import com.dot.gallery.feature_node.presentation.util.shouldShowManualCartoKeySetting
import com.dot.gallery.ui.theme.isDarkTheme

private const val DETAIL_FOLLOW_SYSTEM = "follow_system"
private const val DETAIL_DARK_MODE = "dark_mode"
private const val DETAIL_AMOLED = "amoled"
private const val DETAIL_BLUR = "blur"
private const val DETAIL_AUTO_CONTRAST = "auto_contrast"
private const val DETAIL_SHARED = "shared"
private const val DETAIL_SYSTEM_FONT = "system_font"
private const val DETAIL_MAP_APPEARANCE = "map_appearance"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPaletteScreen() {
    var detailKey by rememberSaveable { mutableStateOf<String?>(null) }
    val contentScrollState = rememberScrollState()
    val initialFocusRequester = remember { FocusRequester() }
    RequestInitialSettingsFocus(initialFocusRequester, detailKey == null)
    var themeColorSeed by Settings.Misc.rememberThemeColorSeed()
    var forceTheme by Settings.Misc.rememberForceTheme()
    var darkModeValue by Settings.Misc.rememberIsDarkMode()
    var amoledModeValue by Settings.Misc.rememberIsAmoledMode()
    val shouldAllowBlur = remember { Build.VERSION.SDK_INT >= Build.VERSION_CODES.S }
    var allowBlur by Settings.Misc.rememberAllowBlur()
    var autoContrast by Settings.Misc.rememberAutoContrast()
    var sharedElements by Settings.Misc.rememberSharedElements()
    var useSystemFont by Settings.Misc.rememberUseSystemFont()
    var mapAppearance by Settings.Misc.rememberMapAppearance()
    var userCartoKey by Settings.Misc.rememberCartoBasemapKey()
    var cartoKeyDraft by remember { mutableStateOf("") }
    var showCartoKeyDialog by remember { mutableStateOf(false) }
    val showManualCartoKey = shouldShowManualCartoKeySetting(
        mapsEnabled = BuildConfig.MAPS_ENABLED,
        embeddedKey = BuildConfig.CARTO_BASEMAP_KEY,
    )
    val isDark = isDarkTheme()

    when (detailKey) {
        DETAIL_FOLLOW_SYSTEM -> {
            BackHandler { detailKey = null }
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.settings_follow_system_theme_title),
                isChecked = !forceTheme,
                onCheckedChange = { forceTheme = !it },
                description = stringResource(R.string.follow_system_theme_description),
            )
            return
        }
        DETAIL_DARK_MODE -> {
            BackHandler { detailKey = null }
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.settings_dark_mode_title),
                isChecked = darkModeValue,
                onCheckedChange = { darkModeValue = it },
                description = stringResource(R.string.dark_mode_description),
                preview = { checked -> DarkModePreview(checked) },
                enabled = forceTheme,
            )
            return
        }
        DETAIL_AMOLED -> {
            BackHandler { detailKey = null }
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.amoled_mode_title),
                isChecked = amoledModeValue,
                onCheckedChange = { amoledModeValue = it },
                description = stringResource(
                    if (isDark) R.string.amoled_mode_description
                    else R.string.amoled_mode_requires_dark_description
                ),
                preview = { checked -> AmoledPreview(checked) },
                enabled = isDark,
            )
            return
        }
        DETAIL_BLUR -> {
            BackHandler { detailKey = null }
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.fancy_blur),
                isChecked = allowBlur,
                onCheckedChange = { allowBlur = it },
                description = stringResource(R.string.fancy_blur_description),
                preview = { checked -> BlurPreview(checked) },
                enabled = shouldAllowBlur,
            )
            return
        }
        DETAIL_AUTO_CONTRAST -> {
            BackHandler { detailKey = null }
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.auto_contrast),
                isChecked = autoContrast,
                onCheckedChange = { autoContrast = it },
                description = stringResource(R.string.auto_contrast_description),
            )
            return
        }
        DETAIL_SHARED -> {
            BackHandler { detailKey = null }
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.shared_elements),
                isChecked = sharedElements,
                onCheckedChange = { sharedElements = it },
                description = stringResource(R.string.shared_elements_description),
            )
            return
        }
        DETAIL_SYSTEM_FONT -> {
            BackHandler { detailKey = null }
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.use_system_font_title),
                isChecked = useSystemFont,
                onCheckedChange = { useSystemFont = it },
                description = stringResource(R.string.use_system_font_description),
            )
            return
        }
        DETAIL_MAP_APPEARANCE -> {
            BackHandler { detailKey = null }
            ChooserPreferenceDetailScreen(
                title = stringResource(R.string.map_appearance_title),
                description = stringResource(R.string.map_appearance_description),
                options = listOf(
                    PreferenceOption(MapAppearance.SYSTEM, stringResource(R.string.map_appearance_system), mapAppearance == MapAppearance.SYSTEM),
                    PreferenceOption(MapAppearance.LIGHT, stringResource(R.string.map_appearance_light), mapAppearance == MapAppearance.LIGHT),
                    PreferenceOption(MapAppearance.DARK, stringResource(R.string.map_appearance_dark), mapAppearance == MapAppearance.DARK),
                ),
                onOptionSelected = { mapAppearance = it },
            )
            return
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_appearance)
                    )
                },
                navigationIcon = {
                    NavigationBackButton()
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        // Theme switches (shared between layouts)
        val followSystemPref = rememberSwitchPreference(
            forceTheme,
            title = stringResource(R.string.settings_follow_system_theme_title),
            summary = stringResource(R.string.follow_system_theme_description),
            isChecked = !forceTheme,
            onCheck = { forceTheme = !it },
            onClick = { detailKey = DETAIL_FOLLOW_SYSTEM },
            screenPosition = Position.Top
        )
        val darkModePref = rememberSwitchPreference(
            darkModeValue, forceTheme,
            title = stringResource(R.string.settings_dark_mode_title),
            summary = stringResource(R.string.dark_mode_description),
            enabled = forceTheme,
            isChecked = darkModeValue,
            onCheck = { darkModeValue = it },
            onClick = { detailKey = DETAIL_DARK_MODE },
            screenPosition = Position.Middle
        )
        val amoledModePref = rememberSwitchPreference(
            amoledModeValue,
            isDark,
            title = stringResource(R.string.amoled_mode_title),
            summary = stringResource(
                if (isDark) R.string.amoled_mode_summary
                else R.string.amoled_mode_requires_dark
            ),
            enabled = isDark,
            isChecked = amoledModeValue,
            onCheck = { amoledModeValue = it },
            onClick = { detailKey = DETAIL_AMOLED },
            screenPosition = Position.Bottom
        )

        val effectsHeaderTitle = stringResource(R.string.settings_visual_effects_header)
        val effectsHeader = remember(effectsHeaderTitle) {
            SettingsEntity.Header(title = effectsHeaderTitle)
        }
        val allowBlurPref = rememberSwitchPreference(
            allowBlur,
            shouldAllowBlur,
            title = stringResource(R.string.fancy_blur),
            summary = stringResource(
                if (shouldAllowBlur) R.string.fancy_blur_summary
                else R.string.fancy_blur_requires_android_12
            ),
            isChecked = allowBlur,
            onCheck = { allowBlur = it },
            onClick = { detailKey = DETAIL_BLUR },
            enabled = shouldAllowBlur,
            screenPosition = Position.Top
        )
        val autoContrastPref = rememberSwitchPreference(
            autoContrast,
            title = stringResource(R.string.auto_contrast),
            summary = stringResource(R.string.auto_contrast_summary),
            isChecked = autoContrast,
            onCheck = { autoContrast = it },
            onClick = { detailKey = DETAIL_AUTO_CONTRAST },
            screenPosition = Position.Middle
        )
        val sharedElementsPref = rememberSwitchPreference(
            sharedElements,
            title = stringResource(R.string.shared_elements),
            summary = stringResource(R.string.shared_elements_summary),
            isChecked = sharedElements,
            onCheck = { sharedElements = it },
            onClick = { detailKey = DETAIL_SHARED },
            screenPosition = Position.Bottom
        )

        val fontHeaderTitle = stringResource(R.string.settings_font_header)
        val fontHeader = remember(fontHeaderTitle) {
            SettingsEntity.Header(title = fontHeaderTitle)
        }
        val useSystemFontPref = rememberSwitchPreference(
            useSystemFont,
            title = stringResource(R.string.use_system_font_title),
            summary = stringResource(R.string.use_system_font_summary),
            isChecked = useSystemFont,
            onCheck = { useSystemFont = it },
            onClick = { detailKey = DETAIL_SYSTEM_FONT },
            screenPosition = Position.Alone
        )
        val mapAppearanceLabel = when (mapAppearance) {
            MapAppearance.SYSTEM -> stringResource(R.string.map_appearance_system)
            MapAppearance.LIGHT -> stringResource(R.string.map_appearance_light)
            MapAppearance.DARK -> stringResource(R.string.map_appearance_dark)
        }
        val mapAppearancePref = rememberPreference(
            mapAppearance,
            title = stringResource(R.string.map_appearance_title),
            summary = mapAppearanceLabel,
            onClick = { detailKey = DETAIL_MAP_APPEARANCE },
            screenPosition = if (showManualCartoKey) Position.Top else Position.Alone
        )
        val cartoKeyPref = rememberPreference(
            userCartoKey,
            title = stringResource(R.string.carto_basemap_key_title),
            summary = stringResource(
                if (userCartoKey.isBlank()) R.string.carto_basemap_key_not_configured
                else R.string.carto_basemap_key_configured
            ),
            onClick = {
                cartoKeyDraft = userCartoKey
                showCartoKeyDialog = true
            },
            screenPosition = Position.Bottom
        )

        val randomColorPref = rememberPreference(
            themeColorSeed,
            title = stringResource(R.string.settings_random_theme_color),
            summary = stringResource(R.string.settings_random_theme_color_summary),
            icon = Icons.Outlined.Palette,
            onClick = { themeColorSeed = nextRandomPaletteSeed(themeColorSeed) },
            screenPosition = Position.Alone,
        )

        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(contentScrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                SettingsItem(
                    item = randomColorPref,
                    modifier = Modifier.focusRequester(initialFocusRequester),
                )
                Spacer(modifier = Modifier.height(16.dp))

                SettingsItem(item = followSystemPref)
                SettingsItem(item = darkModePref)
                SettingsItem(item = amoledModePref)

                Spacer(modifier = Modifier.height(16.dp))
                SettingsItem(item = effectsHeader)
                SettingsItem(item = allowBlurPref)
                SettingsItem(item = autoContrastPref)
                SettingsItem(item = sharedElementsPref)

                Spacer(modifier = Modifier.height(16.dp))
                SettingsItem(item = fontHeader)
                SettingsItem(item = useSystemFontPref)

                if (BuildConfig.MAPS_ENABLED) {
                    Spacer(modifier = Modifier.height(16.dp))
                    SettingsItem(item = SettingsEntity.Header(title = stringResource(R.string.map_appearance_header)))
                    SettingsItem(item = mapAppearancePref)
                    if (showManualCartoKey) SettingsItem(item = cartoKeyPref)
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (showManualCartoKey && showCartoKeyDialog) {
        AlertDialog(
            onDismissRequest = {
                cartoKeyDraft = ""
                showCartoKeyDialog = false
            },
            title = { Text(stringResource(R.string.carto_basemap_key_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.carto_basemap_key_description),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedTextField(
                        value = cartoKeyDraft,
                        onValueChange = { cartoKeyDraft = it },
                        label = { Text(stringResource(R.string.carto_basemap_key_field)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        userCartoKey = cartoKeyDraft.trim()
                        cartoKeyDraft = ""
                        showCartoKeyDialog = false
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        cartoKeyDraft = ""
                        showCartoKeyDialog = false
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun DarkModePreview(isChecked: Boolean) {
    val bg by animateColorAsState(if (isChecked) Color(0xFF121212) else Color(0xFFFEFBFF), label = "bg")
    val surface by animateColorAsState(if (isChecked) Color(0xFF2B2B2B) else Color(0xFFE8DEE8), label = "sf")
    val content by animateColorAsState(if (isChecked) Color(0xFFDADADA) else Color(0xFF1C1C1C), label = "ct")
    MiniPhoneFrame(backgroundColor = bg, surfaceColor = surface, contentColor = content)
}

@Composable
private fun AmoledPreview(isChecked: Boolean) {
    val bg by animateColorAsState(if (isChecked) Color.Black else Color(0xFF121212), label = "bg")
    val surface by animateColorAsState(if (isChecked) Color(0xFF0D0D0D) else Color(0xFF2B2B2B), label = "sf")
    MiniPhoneFrame(backgroundColor = bg, surfaceColor = surface, contentColor = Color(0xFFDADADA))
}

@Composable
private fun BlurPreview(isChecked: Boolean) {
    val backgroundColor = Color(0xFF121212)
    val contentColor = Color(0xFFDADADA)
    val surfaceColor = Color(0xFF2B2B2B)
    val barAlpha by animateFloatAsState(if (isChecked) 0.55f else 1f, label = "barAlpha")
    val gridColors = listOf(
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.tertiaryContainer,
        MaterialTheme.colorScheme.secondaryContainer,
    )
    Box(
        modifier = Modifier
            .padding(24.dp)
            .size(width = 120.dp, height = 200.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
    ) {
        // Media grid content (extends full height, behind bars)
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            repeat(5) { row ->
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    repeat(3) { col ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(gridColors[(row + col) % gridColors.size])
                        )
                    }
                }
            }
        }
        // Top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(surfaceColor.copy(alpha = barAlpha))
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp)
                    .size(30.dp, 5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(contentColor.copy(alpha = 0.25f))
            )
        }
        // Bottom bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(20.dp)
                .background(surfaceColor.copy(alpha = barAlpha))
        )
    }
}

@Composable
private fun MiniPhoneFrame(
    backgroundColor: Color,
    surfaceColor: Color,
    contentColor: Color,
) {
    Box(
        modifier = Modifier
            .padding(24.dp)
            .size(width = 120.dp, height = 200.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().height(24.dp).background(surfaceColor))
            Column(Modifier.weight(1f).padding(6.dp), Arrangement.spacedBy(3.dp)) {
                Box(Modifier.size(40.dp, 5.dp).clip(RoundedCornerShape(2.dp)).background(contentColor.copy(alpha = 0.25f)))
                repeat(3) {
                    Row(Modifier.weight(1f), Arrangement.spacedBy(3.dp)) {
                        repeat(3) {
                            Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(surfaceColor))
                        }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(20.dp).background(surfaceColor))
        }
    }
}
