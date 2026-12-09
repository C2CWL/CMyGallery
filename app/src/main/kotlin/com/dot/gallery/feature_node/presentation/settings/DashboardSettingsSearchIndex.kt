package com.dot.gallery.feature_node.presentation.settings

import android.content.Context
import androidx.annotation.StringRes
import com.dot.gallery.R
import com.dot.gallery.feature_node.presentation.help.data.HelpSearchIndex
import com.dot.gallery.feature_node.presentation.util.Screen

/**
 * Only routes that can be opened from Settings without required arguments.
 * Provider-specific controls point to accounts rather than guessing a server ID.
 */
internal fun buildDashboardSettingsSearchIndex(
    context: Context,
    hasCloudProviders: Boolean,
    developerMode: Boolean,
): List<SettingsSearchResult> {
    val appearance = Screen.ColorPaletteScreen()
    val general = Screen.SettingsGeneralScreen()
    val timeline = Screen.SettingsTimelineAlbumsScreen()
    val viewer = Screen.SettingsMediaViewerScreen()
    val playback = Screen.VideoPlaybackSettingsScreen()
    val navigation = Screen.SettingsNavigationScreen()
    val security = Screen.SettingsSecurityScreen()
    val backup = Screen.SettingsBackupScreen()
    val smart = Screen.SettingsSmartFeaturesScreen()
    val cloud = Screen.CloudAccountsScreen()
    val developer = Screen.DeveloperScreen()

    val sections = buildMap {
        put(appearance, R.string.settings_appearance)
        put(general, R.string.settings_general)
        put(timeline, R.string.settings_timeline_albums)
        put(viewer, R.string.settings_media_viewer)
        put(playback, R.string.settings_media_viewer)
        put(navigation, R.string.settings_navigation)
        put(security, R.string.settings_security)
        put(backup, R.string.settings_backup)
        put(smart, R.string.ai_category)
        put(Screen.HelpScreen(), R.string.help_title)

        put(Screen.IgnoredScreen(), R.string.settings_timeline_albums)
        put(Screen.StoryCardsSettingsScreen(), R.string.settings_timeline_albums)
        put(Screen.DateFormatScreen(), R.string.settings_timeline_albums)
        put(Screen.SlideshowSettingsScreen(), R.string.settings_media_viewer)
        put(Screen.SettingsSelectionActionsScreen(), R.string.settings_navigation)
        put(Screen.VaultScreen(), R.string.settings_security)
        put(Screen.SettingsBackupExportScreen(), R.string.settings_backup)
        put(Screen.SettingsBackupImportScreen(), R.string.settings_backup)
        put(Screen.AIModelsManagerScreen(), R.string.ai_category)
        put(Screen.CategoriesSettingsScreen(), R.string.ai_category)
        put(Screen.SmartScanPreferenceDetailScreen(), R.string.ai_category)
        put(Screen.EditBackupsViewerScreen(), R.string.ai_category)

        if (hasCloudProviders) {
            put(cloud, R.string.settings_cloud_accounts)
            put(Screen.CloudBackupDashboardScreen(), R.string.settings_cloud_accounts)
            put(Screen.CloudOfflineModeScreen(), R.string.settings_cloud_accounts)
            put(Screen.FreeUpSpaceScreen(), R.string.settings_cloud_accounts)
            put(Screen.SettingsCloudIndexingScreen(), R.string.ai_category)
        }
        if (developerMode) {
            put(developer, R.string.dev_menu_title)
            put(Screen.SessionLogsScreen(), R.string.dev_menu_title)
        }
    }

    val explicit = ArrayList<SettingsSearchResult>()
    fun add(route: String, @StringRes title: Int, aliases: String = "") {
        val section = sections[route] ?: return
        explicit += SettingsSearchResult(context.getString(title), context.getString(section), route, aliases)
    }

    // Use actual visible labels; put the synonym on the individual control rather than every item
    // on a page. This keeps searches such as "OLED" or "WebDAV" selective.
    add(appearance, R.string.settings_appearance, "主题 配色 调色板 浅色 theme appearance color palette")
    add(appearance, R.string.settings_dark_mode_title, "暗色 夜间 夜间模式 黑暗 dark mode")
    add(appearance, R.string.amoled_mode_title, "OLED AMOLED 纯黑 黑色背景")
    add(appearance, R.string.fancy_blur, "磨砂 模糊 玻璃 毛玻璃 blur")
    add(appearance, R.string.use_system_font_title, "字体 字形 font")
    add(general, R.string.settings_general, "通用 general")
    add(general, R.string.settings_trash_title, "垃圾箱 最近删除 回收 bin trash recycle")
    add(general, R.string.settings_open_trash, "垃圾桶 找回照片 恢复照片")
    add(general, R.string.secure_mode_title, "截屏 截图 录屏 screenshot")
    add(general, R.string.change_app_logo, "桌面图标 更换图标 启动器 launcher icon")
    add(general, R.string.allow_vibrations, "触感 震动 触觉反馈 haptic")
    add(general, R.string.settings_delete_scope_title, "删除范围 云端删除")
    add(timeline, R.string.settings_timeline_albums, "时间轴 图库 相簿 timeline album")
    add(timeline, R.string.timeline_layout_type, "网格 瀑布流 缩略图 布局 grid layout")
    add(timeline, R.string.timeline_order, "排序 顺序 时间")
    add(timeline, R.string.show_filter_button, "筛选 过滤")
    add(timeline, R.string.favorite_icon_on_thumbnails, "收藏标记 爱心标志")
    add(timeline, R.string.update_modified_date_title, "修改日期 时间戳")
    add(timeline, R.string.recheck_capture_dates, "修复拍摄日期 EXIF")
    add(timeline, R.string.library_people_section_title, "人物 人脸")
    add(timeline, R.string.library_categories_section_title, "智能类别")
    add(Screen.IgnoredScreen(), R.string.ignored_albums, "隐藏相册 屏蔽 忽略相册 排除相册 不显示 hide album")
    add(Screen.StoryCardsSettingsScreen(), R.string.story_cards_settings_title, "故事 回忆 story")
    add(Screen.DateFormatScreen(), R.string.date_format_settings, "日期样式 时间格式 年月日 date format")
    add(viewer, R.string.settings_media_viewer, "看图 大图 播放器 查看器 viewer media")
    add(viewer, R.string.default_image_editor, "默认编辑器 修图 改图 裁剪 编辑照片 editor")
    add(viewer, R.string.visual_search_title, "识图 以图搜图 反向搜图 网图搜索")
    add(viewer, R.string.reencode_quality_mode_manual, "导出 质量 图片画质 压缩")
    add(viewer, R.string.reencode_quality_lossy, "有损 图像压缩")
    add(viewer, R.string.reencode_quality_jxl_effort, "JPEG XL JXL 图像压缩")
    add(viewer, R.string.tap_sides_to_navigate_title, "翻页 换图 左右切换")
    add(playback, R.string.auto_play_video, "视频自动播放 自动播片 autoplay")
    add(Screen.SlideshowSettingsScreen(), R.string.slideshow, "轮播 投影片 slideshow")
    add(navigation, R.string.settings_navigation, "界面 导航栏 底栏 navigation")
    add(navigation, R.string.set_default_screen, "首屏 启动页面 起始页 首页 home")
    add(Screen.SettingsSelectionActionsScreen(), R.string.selection_actions, "批量选择 操作栏 自定义按钮")
    add(security, R.string.settings_security, "隐私 防护 security privacy")
    add(security, R.string.security_encryption_status, "本地加密 数据库 SQLCipher 加密状态 encryption")
    add(security, R.string.security_private_folder, "私人文件夹 隐私目录 私密相册")
    add(security, R.string.security_sandboxed_decode, "隔离 沙盒 sandbox")
    add(Screen.VaultScreen(), R.string.vault, "加密相册 保险箱 私密空间 vault")
    add(backup, R.string.settings_backup, "本地备份 还原 迁移 backup restore")
    add(Screen.SettingsBackupExportScreen(), R.string.backup_export, "备份设置 导出配置 打包")
    add(Screen.SettingsBackupExportScreen(), R.string.backup_protect_with_password, "加密备份 备份密码 保护密码 encrypted backup")
    add(Screen.SettingsBackupImportScreen(), R.string.backup_import, "恢复备份 还原数据 导入配置 restore")
    add(smart, R.string.ai_category, "智能功能 相册 AI 智能搜索 AI")
    add(Screen.AIModelsManagerScreen(), R.string.ai_models_manager, "下载模型 AI模型 模型大小 onnx")
    add(Screen.CategoriesSettingsScreen(), R.string.categories_settings, "分类标签 扫描类别")
    add(Screen.SmartScanPreferenceDetailScreen(), R.string.smart_scan_manager_title, "重新扫描 刷新索引 重建索引")
    add(Screen.EditBackupsViewerScreen(), R.string.edit_backups, "原图备份 编辑历史")
    add(Screen.HelpScreen(), R.string.help_title, "教程 指南 帮助 help")
    add(cloud, R.string.settings_cloud_accounts, "云账号 云端账户 网络相册 NAS WebDAV Immich Nextcloud ownCloud SMB NFS")
    add(cloud, R.string.cloud_add_server, "连接服务器 新增帐号 添加账号")
    add(Screen.CloudBackupDashboardScreen(), R.string.cloud_backup_dashboard_title, "云备份 云同步 同步状态")
    add(Screen.CloudOfflineModeScreen(), R.string.cloud_offline_mode_header, "离线缓存 离线下载")
    add(Screen.FreeUpSpaceScreen(), R.string.cloud_free_space, "删除本地副本 释放空间")
    add(Screen.SettingsCloudIndexingScreen(), R.string.smart_features_cloud_indexing_summary, "云端索引 服务器搜索")
    add(developer, R.string.dev_menu_title, "调试 诊断 developer debug")
    add(Screen.SessionLogsScreen(), R.string.dev_session_logs, "诊断日志 log")

    val backupRoutes = mapOf(
        context.getString(R.string.backup_export) to Screen.SettingsBackupExportScreen(),
        context.getString(R.string.backup_import) to Screen.SettingsBackupImportScreen(),
    )
    val discovered = HelpSearchIndex.buildSettings(context).mapNotNull { entry ->
        val route = when (entry.route) {
            Screen.SettingsAppearanceScreen() -> appearance
            backup -> backupRoutes[entry.title] ?: backup
            else -> entry.route
        } ?: return@mapNotNull null
        val section = sections[route] ?: return@mapNotNull null
        SettingsSearchResult(entry.title, context.getString(section), route)
    }
    return (explicit + discovered).distinctBy { it.route to it.title }
}
