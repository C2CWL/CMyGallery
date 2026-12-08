package com.dot.gallery.feature_node.presentation.settings

import java.text.Normalizer
import java.util.Locale

internal data class SettingsSearchResult(
    val title: String,
    val section: String,
    val route: String,
    val aliases: String = "",
)

private val nonSearchCharacters = Regex("[^\\p{L}\\p{N}]+")
private fun String.searchWords(): String =
    nonSearchCharacters.replace(Normalizer.normalize(this, Normalizer.Form.NFKC).lowercase(Locale.ROOT), " ").trim()

/** Rank actual setting names before aliases and section labels; never navigate from an empty query. */
internal fun findSettings(entries: List<SettingsSearchResult>, query: String): List<SettingsSearchResult> {
    val words = query.searchWords()
    if (words.isEmpty()) return emptyList()
    val queryText = words.replace(" ", "")
    val tokens = words.split(' ')
    return entries.asSequence()
        .mapNotNull { entry ->
            val title = entry.title.searchWords().replace(" ", "")
            val section = entry.section.searchWords().replace(" ", "")
            val aliases = entry.aliases.searchWords().replace(" ", "")
            val grade = when {
                title == queryText -> 0
                title.startsWith(queryText) -> 1
                title.contains(queryText) -> 2
                aliases.contains(queryText) -> 3
                tokens.all { it in title || it in aliases } -> 4
                tokens.all { it in title || it in aliases || it in section } -> 5
                else -> return@mapNotNull null
            }
            grade to entry
        }
        .sortedWith(compareBy({ it.first }, { it.second.title.length }))
        .map { it.second }
        .distinctBy { it.route to it.title }
        .take(40)
        .toList()
}
