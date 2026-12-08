package com.dot.gallery.core.backup

/** Distinguish an explicit plaintext request from losing a password or picker state. */
internal sealed interface BackupExportProtection {
    val extension: String

    class Encrypted(val password: String) : BackupExportProtection {
        init {
            require(password.isNotBlank())
        }

        override val extension: String = "rfbk"
    }

    data object ExplicitPlaintext : BackupExportProtection {
        override val extension: String = "zip"
    }

    companion object {
        fun prepare(
            encrypt: Boolean = true,
            includesVaults: Boolean,
            password: String,
            confirmation: String
        ): BackupExportProtection? = when {
            encrypt || includesVaults ->
                if (password.isNotBlank() && password == confirmation) Encrypted(password) else null
            else -> ExplicitPlaintext
        }
    }
}
