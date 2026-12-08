/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dot.gallery.feature_node.presentation.util

import java.util.Locale

/** The narrowest valid MIME type that represents the entire Android share selection. */
internal fun shareMimeType(mimeTypes: Collection<String>): String {
    val distinct = mimeTypes.map { it.trim().lowercase(Locale.ROOT) }.distinct()
    if (distinct.isEmpty() || distinct.any {
            '/' !in it || it.substringBefore('/').isBlank() || it.substringAfter('/').isBlank()
        }
    ) return "*/*"
    distinct.singleOrNull()?.let { return it }
    val topLevel = distinct.map { it.substringBefore('/') }.distinct().singleOrNull()
    return if (topLevel != null) "$topLevel/*" else "*/*"
}
