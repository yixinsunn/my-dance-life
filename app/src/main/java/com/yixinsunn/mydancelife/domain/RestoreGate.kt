package com.yixinsunn.mydancelife.domain

sealed class RestoreAvailability {
    sealed class Available : RestoreAvailability() {
        data object DatabaseCorrupt : Available()
        data object DatabaseEmpty : Available()
    }

    sealed class Unavailable : RestoreAvailability() {
        data object Checking : Unavailable()
        data object NormalState : Unavailable()
        data object NoBackup : Unavailable()
    }
}

object RestoreGate {

    fun evaluate(
        databaseHealthy: Boolean?,
        hasAnyContent: Boolean,
        hasBackup: Boolean,
        contentLoaded: Boolean = true
    ): RestoreAvailability = when {
        !hasBackup -> RestoreAvailability.Unavailable.NoBackup
        databaseHealthy == false -> RestoreAvailability.Available.DatabaseCorrupt
        databaseHealthy == null || !contentLoaded -> RestoreAvailability.Unavailable.Checking
        !hasAnyContent -> RestoreAvailability.Available.DatabaseEmpty
        else -> RestoreAvailability.Unavailable.NormalState
    }
}
