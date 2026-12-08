package com.dot.gallery.settings

import com.dot.gallery.feature_node.presentation.settings.SettingsSearchResult
import com.dot.gallery.feature_node.presentation.settings.findSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchMatcherTest {
    private val oled = SettingsSearchResult("纯黑模式", "外观", "appearance", "AMOLED OLED")
    private val backup = SettingsSearchResult("使用密码加密备份", "备份与恢复", "backup", "备份密码")
    private val webdav = SettingsSearchResult("云服务账号", "云服务账号", "cloud", "WebDAV NAS")
    private val hidden = SettingsSearchResult("隐藏的相册", "时间线与相册", "hidden", "隐藏相册")
    private val security = SettingsSearchResult("保险库", "安全", "vault", "加密相册")
    private val index = listOf(oled, backup, webdav, hidden, security)

    @Test
    fun aliasesFindChineseAndFullWidthEnglishTerms() {
        assertEquals(listOf(oled), findSettings(index, " ＯＬＥＤ "))
        assertEquals(listOf(webdav), findSettings(index, "webdav"))
        assertEquals(listOf(hidden), findSettings(index, "隐藏相册"))
        assertEquals(listOf(backup), findSettings(index, "备份 加密"))
    }

    @Test
    fun exactTitleLeadsAliasesAndDuplicateRowsCollapse() {
        val alias = SettingsSearchResult("应用锁", "安全", "lock", "保险库")
        val duplicate = security.copy(aliases = "")
        assertEquals(listOf(security, alias), findSettings(listOf(alias, security, duplicate), "保险库"))
    }

    @Test
    fun emptyPunctuationAndUnrelatedQueriesDoNotRankAnything() {
        listOf("", "   ", "，？", "不存在的功能").forEach {
            assertTrue(findSettings(index, it).isEmpty())
        }
    }
}
