package dev.sebesta.dastlauncher.core.backup

data class BackupRefused(val reason: ReadRefusal) : BackupRead
