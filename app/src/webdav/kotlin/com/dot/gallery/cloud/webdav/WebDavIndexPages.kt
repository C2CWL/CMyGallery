/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.cloud.webdav

import com.dot.gallery.cloud.webdav.data.api.WebDavResource
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal data class WebDavMediaScan(
    val files: List<WebDavResource>,
    val complete: Boolean,
)

/** Reuse the PROPFIND walk for later pages, only within one connection session. */
internal class WebDavIndexPages<T : Any> {
    private val guard = Mutex()
    private var snapshot: T? = null

    suspend fun scanForPage(page: Int, scan: () -> T): T = guard.withLock {
        if (page > 0) snapshot?.let { return@withLock it }
        // A failed refresh must not let later pages inherit the previous scan.
        snapshot = null
        scan().also { snapshot = it }
    }
}
