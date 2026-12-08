package com.dot.gallery

import androidx.core.content.FileProvider
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppIdentityTest {
    @Test
    fun installIdentityMatchesLauncherAndFileProvider() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertTrue(
            context.packageName == "com.c2cwl.cmygallery" ||
                context.packageName.startsWith("com.c2cwl.cmygallery.")
        )
        assertEquals(context.packageName, BuildConfig.APPLICATION_ID)
        assertNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName))

        val file = File.createTempFile("identity-", ".txt", context.cacheDir)
        try {
            val uri = FileProvider.getUriForFile(context, BuildConfig.CONTENT_AUTHORITY, file)
            assertEquals("${context.packageName}.media_provider", uri.authority)
        } finally {
            file.delete()
        }
    }
}
