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
        videoCount: Int,
        hasBackup: Boolean
    ): RestoreAvailability = when {
        !hasBackup -> RestoreAvailability.Unavailable.NoBackup
        databaseHealthy == false -> RestoreAvailability.Available.DatabaseCorrupt
        databaseHealthy == null -> RestoreAvailability.Unavailable.Checking
        videoCount == 0 -> RestoreAvailability.Available.DatabaseEmpty
        else -> RestoreAvailability.Unavailable.NormalState
    }
}
