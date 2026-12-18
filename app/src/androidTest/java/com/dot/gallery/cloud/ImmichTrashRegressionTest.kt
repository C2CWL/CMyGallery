/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.cloud

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dot.gallery.cloud.core.CloudServerConfig
import com.dot.gallery.cloud.core.ProviderType
import com.dot.gallery.cloud.data.dao.CloudMediaDao
import com.dot.gallery.cloud.immich.ImmichProvider
import com.dot.gallery.cloud.immich.data.api.ImmichAuthInterceptor
import com.dot.gallery.cloud.immich.data.dto.ImmichAssetDto
import com.dot.gallery.core.Resource
import com.dot.gallery.feature_node.data.data_source.InternalDatabase
import com.google.gson.JsonParser
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class ImmichTrashRegressionTest {
    private lateinit var server: MockWebServer
    private lateinit var db: InternalDatabase
    private lateinit var dao: CloudMediaDao
    private lateinit var provider: ImmichProvider

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, InternalDatabase::class.java).build()
        dao = db.getCloudMediaDao()
        provider = ImmichProvider(context, ImmichAuthInterceptor(), dao)
    }

    @After
    fun tearDown() {
        db.close()
        server.shutdown()
    }

    private fun configure(readOnly: Boolean = false) = provider.configure(
        CloudServerConfig(
            id = 1,
            providerType = ProviderType.IMMICH,
            serverUrl = server.url("/").toString(),
            apiKey = "TEST",
            readOnlyMode = readOnly
        )
    )

    private fun json(body: String) = MockResponse().setResponseCode(200)
        .setHeader("Content-Type", "application/json").setBody(body)

    private fun request(): RecordedRequest =
        checkNotNull(server.takeRequest(3, TimeUnit.SECONDS)) { "Expected a request" }

    @Test
    fun trashRequiresActualServerMarkerAndEvictsHiddenCacheRows() = runBlocking {
        configure()
        val hidden = ImmichAssetDto(id = "companion", isTrashed = true)
            .toCloudMediaEntity(1L, server.url("/").toString())
        dao.insertAll(listOf(hidden))
        server.enqueue(json("""
            {"assets":{"items":[
                {"id":"actual","visibility":"timeline","isTrashed":true},
                {"id":"active","visibility":"timeline","isTrashed":false},
                {"id":"companion","visibility":"hidden","isTrashed":false},
                {"id":"locked","visibility":"locked","isTrashed":true}
            ]}}
        """.trimIndent()))
        val result = provider.getRemoteTrashed().first()
        assertTrue(result is Resource.Success)
        assertEquals(listOf("actual"), (result as Resource.Success).data.orEmpty().map { it.remoteId })
        assertEquals(listOf("actual"), dao.getRemoteIds(ProviderType.IMMICH, 1L))
        val req = request()
        assertEquals("/api/search/metadata", req.path)
        val body = JsonParser.parseString(req.body.readUtf8()).asJsonObject
        assertTrue(body.get("withDeleted").asBoolean)
        assertTrue(body.has("trashedAfter"))
        assertFalse(body.has("isTrashed"))
    }

    @Test
    fun readOnlyAccountNeverSendsTrashMutations() = runBlocking {
        configure(readOnly = true)
        assertTrue(provider.trashAsset("asset").isFailure)
        assertTrue(provider.restoreAsset("asset").isFailure)
        assertTrue(provider.deleteAsset("asset").isFailure)
        assertTrue(provider.emptyTrash().isFailure)
        assertTrue(provider.restoreAllTrash().isFailure)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun cachedHiddenAssetCannotBePermanentlyDeleted() = runBlocking {
        configure()
        server.enqueue(json("""{"id":"companion","visibility":"hidden","isTrashed":false}"""))
        server.enqueue(MockResponse().setResponseCode(204))
        assertTrue(provider.deleteAsset("companion").isFailure)
        assertEquals("GET", request().method)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun writableAccountCanPermanentlyDeleteVerifiedTrashedAsset() = runBlocking {
        configure()
        server.enqueue(json("""{"id":"actual","visibility":"timeline","isTrashed":true}"""))
        server.enqueue(MockResponse().setResponseCode(204))
        assertTrue(provider.deleteAsset("actual").isSuccess)
        assertEquals("/api/assets/actual", request().path)
        val deletion = request()
        assertEquals("DELETE", deletion.method)
        assertEquals("/api/assets", deletion.path)
        val body = JsonParser.parseString(deletion.body.readUtf8()).asJsonObject
        assertTrue(body.get("force").asBoolean)
        assertEquals("actual", body.getAsJsonArray("ids")[0].asString)
    }
}
