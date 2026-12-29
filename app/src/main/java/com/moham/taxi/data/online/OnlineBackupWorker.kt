package com.moham.taxi.data.online

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.api.client.googleapis.extensions.android.gms.auth.UserRecoverableAuthIOException
import com.moham.taxi.GestionTaxiApplication
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

class OnlineBackupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val MAX_RETRY_ATTEMPTS = 3
    }

    override suspend fun doWork(): Result {
        val app = applicationContext as GestionTaxiApplication
        val repository = app.onlineBackupRepository

        // Si el backup online está desactivado o no hay sesión iniciada en Google Drive, terminar limpiamente
        if (!app.isOnlineBackupEnabled().first() || !repository.isSignedIn()) {
            return Result.success()
        }

        return try {
            val ok = repository.createRestorePoint()
            if (ok) {
                app.saveLastOnlineBackupSync(System.currentTimeMillis())
                app.savePendingBackup(false)
                Result.success()
            } else if (runAttemptCount < MAX_RETRY_ATTEMPTS) {
                Result.retry()
            } else {
                Result.failure()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: UserRecoverableAuthIOException) {
            // Requiere acción explícita del usuario para re-autorizar Google Drive
            Result.failure()
        } catch (e: SecurityException) {
            Result.failure()
        } catch (e: Exception) {
            e.printStackTrace()
            if (runAttemptCount < MAX_RETRY_ATTEMPTS) Result.retry() else Result.failure()
        }
    }
}
