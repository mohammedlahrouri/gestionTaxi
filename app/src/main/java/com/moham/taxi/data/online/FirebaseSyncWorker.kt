package com.moham.taxi.data.online

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.moham.taxi.GestionTaxiApplication

/**
 * Worker encargado de realizar la sincronización de carreras y gastos locales
 * hacia Firebase Firestore en segundo plano, reintentando si no hay conectividad.
 */
class FirebaseSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val KEY_IS_PERIODIC = "is_periodic"
        const val MAX_RETRY_ATTEMPTS = 3
    }

    override suspend fun doWork(): Result {
        val app = applicationContext as GestionTaxiApplication
        val repository = app.firebaseSyncRepository

        if (!repository.isFleetConnected()) {
            // Si no está conectado a una flota, cancelar workers pendientes y terminar
            app.cancelFirebaseSyncWork()
            return Result.success()
        }

        // En el worker periódico, evitar despertar la red si no hay cambios locales pendientes
        val isPeriodic = inputData.getBoolean(KEY_IS_PERIODIC, false)
        if (isPeriodic && !repository.hasPendingLocalChanges()) {
            return Result.success()
        }

        // Si el conductor fue expulsado o desvinculado por el gestor, se limpia la vinculación y no se reintenta
        val unlinked = repository.checkDriverExpulsionOrUnlink()
        if (unlinked || !repository.isFleetConnected()) {
            return Result.success()
        }

        return when (repository.syncRidesAndExpensesDetailed()) {
            SyncOutcome.SUCCESS -> Result.success()
            SyncOutcome.PERMANENT_ERROR -> Result.failure()
            SyncOutcome.TRANSIENT_ERROR -> {
                if (runAttemptCount < MAX_RETRY_ATTEMPTS) Result.retry() else Result.failure()
            }
        }
    }
}
