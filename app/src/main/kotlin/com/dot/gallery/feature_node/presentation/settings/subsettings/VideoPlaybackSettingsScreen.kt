/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.settings.subsettings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.dot.gallery.R
import com.dot.gallery.core.Position
import com.dot.gallery.core.Settings.Misc.rememberAutoHideOnVideoPlay
import com.dot.gallery.core.Settings.Misc.rememberVideoAutoplay
import com.dot.gallery.core.Settings.Misc.rememberVideoHdrPlayback
import com.dot.gallery.core.Settings.Misc.rememberVideoSurfaceRebind
import com.dot.gallery.core.SettingsEntity
import com.dot.gallery.core.util.HdrCapabilities
import com.dot.gallery.feature_node.presentation.settings.components.BaseSettingsScreen
import com.dot.gallery.feature_node.presentation.settings.components.SwitchPreferenceDetailScreen
import com.dot.gallery.feature_node.presentation.settings.components.rememberSwitchPreference
import com.dot.gallery.feature_node.presentation.util.Screen

private const val DETAIL_AUTO_HIDE_VIDEO = "auto_hide_video"
private const val DETAIL_AUTO_PLAY = "auto_play"
private const val DETAIL_SURFACE_REBIND = "surface_rebind"
private const val DETAIL_HDR_VIDEO = "hdr_video"

@Composable
fun VideoPlaybackSettingsScreen() {
    var detailKey by rememberSaveable { mutableStateOf<String?>(null) }
    val playbackListState = rememberLazyListState()
    val context = LocalContext.current
    var autoHideOnVideoPlay by rememberAutoHideOnVideoPlay()
    var autoPlayVideo by rememberVideoAutoplay()
    var videoSurfaceRebind by rememberVideoSurfaceRebind()
    var hdrVideoPlayback by rememberVideoHdrPlayback()
    // HDR output needs an HDR display; on SDR-only hardware the toggle is shown
    // disabled so the setting stays discoverable without pretending to work.
    val hdrDisplayCapable = remember { HdrCapabilities.isHdrDisplay(context) }

    BackHandler(enabled = detailKey != null) { detailKey = null }
    when (detailKey) {
        DETAIL_AUTO_HIDE_VIDEO -> {
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.auto_hide_on_video_play),
                isChecked = autoHideOnVideoPlay,
                onCheckedChange = { autoHideOnVideoPlay = it },
                description = stringResource(R.string.auto_hide_on_video_play_description),
            )
        }
        DETAIL_AUTO_PLAY -> {
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.auto_play_video),
                isChecked = autoPlayVideo,
                onCheckedChange = { autoPlayVideo = it },
                description = stringResource(R.string.auto_play_video_description),
            )
        }
        DETAIL_SURFACE_REBIND -> {
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.video_surface_rebind),
                isChecked = videoSurfaceRebind,
                onCheckedChange = { videoSurfaceRebind = it },
                description = stringResource(R.string.video_surface_rebind_description),
            )
        }
        DETAIL_HDR_VIDEO -> {
            SwitchPreferenceDetailScreen(
                title = stringResource(R.string.hdr_video_playback),
                isChecked = hdrVideoPlayback,
                onCheckedChange = { hdrVideoPlayback = it },
                description = stringResource(R.string.hdr_video_playback_description),
                enabled = hdrDisplayCapable,
            )
        }
        else -> {
            val autoHideOnVideoPlayPref = rememberSwitchPreference(
                autoHideOnVideoPlay,
                title = stringResource(R.string.auto_hide_on_video_play),
                summary = stringResource(R.string.auto_hide_on_video_play_summary),
                isChecked = autoHideOnVideoPlay,
                onCheck = { autoHideOnVideoPlay = it },
                onClick = { detailKey = DETAIL_AUTO_HIDE_VIDEO },
                screenPosition = Position.Top
            )

            val autoPlayVideoPref = rememberSwitchPreference(
                autoPlayVideo,
                title = stringResource(R.string.auto_play_video),
                summary = stringResource(R.string.auto_play_video_summary),
                isChecked = autoPlayVideo,
                onCheck = { autoPlayVideo = it },
                onClick = { detailKey = DETAIL_AUTO_PLAY },
                screenPosition = Position.Middle
            )

            val videoSurfaceRebindPref = rememberSwitchPreference(
                videoSurfaceRebind,
                title = stringResource(R.string.video_surface_rebind),
                summary = stringResource(R.string.video_surface_rebind_summary),
                isChecked = videoSurfaceRebind,
                onCheck = { videoSurfaceRebind = it },
                onClick = { detailKey = DETAIL_SURFACE_REBIND },
                screenPosition = Position.Bottom
            )

            val hdrVideoPlaybackPref = rememberSwitchPreference(
                hdrVideoPlayback, hdrDisplayCapable,
                title = stringResource(R.string.hdr_video_playback),
                summary = stringResource(R.string.hdr_video_playback_summary),
                isChecked = hdrVideoPlayback,
                onCheck = { hdrVideoPlayback = it },
                onClick = { detailKey = DETAIL_HDR_VIDEO },
                enabled = hdrDisplayCapable,
                screenPosition = Position.Middle
            )
            val settings = remember(
                autoHideOnVideoPlayPref, autoPlayVideoPref, hdrVideoPlaybackPref, videoSurfaceRebindPref,
            ) {
                mutableStateListOf<SettingsEntity>(
                    autoHideOnVideoPlayPref, autoPlayVideoPref, hdrVideoPlaybackPref, videoSurfaceRebindPref,
                )
            }
            BaseSettingsScreen(
                title = stringResource(R.string.video_playback_options_title),
                settingsList = settings,
                listState = playbackListState,
                searchRoute = Screen.VideoPlaybackSettingsScreen(),
            )
        }
    }
}
