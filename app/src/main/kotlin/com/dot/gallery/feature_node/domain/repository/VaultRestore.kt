package com.dot.gallery.feature_node.domain.repository

enum class VaultRestoreResult { RESTORED, FAILED, OUT_OF_STORAGE }

// Leave room for MediaStore and the app database to commit changes.
internal fun canRestoreVaultItem(available: Long, required: Long): Boolean =
    available >= 0 && required > 0 && available - 64L * 1024 * 1024 >= required
