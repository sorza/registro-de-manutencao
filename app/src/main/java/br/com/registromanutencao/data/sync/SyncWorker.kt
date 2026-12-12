package br.com.registromanutencao.data.sync

import android.content.Context
import android.util.Log

import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

import br.com.registromanutencao.data.local.DatabaseProvider
import br.com.registromanutencao.data.remote.ApiClient

import kotlinx.coroutines.CancellationException

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val KEY_ONLY_PENDING_DELETIONS = "only_pending_deletions"
    }

    override suspend fun doWork(): Result {

        return try {

            Log.d(
                "SYNC_WORKER",
                "Iniciando sincronização em segundo plano."
            )

            val database =
                DatabaseProvider.getDatabase(applicationContext)

            val syncManager = SyncManager(
                equipamentoDao = database.equipamentoDao(),
                manutencaoDao = database.manutencaoDao(),
                api = ApiClient.api
            )

            val precisaTentarNovamente =
                if (inputData.getBoolean(
                        KEY_ONLY_PENDING_DELETIONS,
                        false
                    )
                ) {
                    val resultado = syncManager.sincronizarExclusoesPendentes()
                    Log.d(
                        "SYNC_WORKER",
                        "Exclusões sincronizadas: ${resultado.sincronizados}. " +
                                "Exclusões pendentes: ${resultado.pendentes}."
                    )
                    resultado.falhaTemporaria
                } else {
                    val resultado = syncManager.sincronizarTudo()
                    Log.d(
                        "SYNC_WORKER",
                        "Sincronizados: ${resultado.totalSincronizados}. " +
                                "Pendentes: ${resultado.totalPendentes}."
                    )
                    resultado.precisaTentarNovamente
                }

            if (precisaTentarNovamente) {

                Log.w(
                    "SYNC_WORKER",
                    "Falha temporária. Nova tentativa será agendada."
                )

                Result.retry()

            } else {

                Log.d(
                    "SYNC_WORKER",
                    "Execução finalizada."
                )

                Result.success()
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            Log.e(
                "SYNC_WORKER",
                "Erro inesperado durante a sincronização.",
                e
            )

            Result.retry()
        }

    }
}