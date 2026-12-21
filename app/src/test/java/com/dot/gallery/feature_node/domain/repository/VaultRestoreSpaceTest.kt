package com.dot.gallery.feature_node.domain.repository

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VaultRestoreSpaceTest {
    @Test fun keepsHeadroomEvenAtBoundary() {
        val reserve = 64L * 1024 * 1024
        assertTrue(canRestoreVaultItem(reserve + 100, 100))
        assertFalse(canRestoreVaultItem(reserve + 99, 100))
        assertFalse(canRestoreVaultItem(0, 1))
        assertFalse(canRestoreVaultItem(Long.MAX_VALUE, Long.MAX_VALUE))
        assertFalse(canRestoreVaultItem(Long.MAX_VALUE, 0))
    }
}
