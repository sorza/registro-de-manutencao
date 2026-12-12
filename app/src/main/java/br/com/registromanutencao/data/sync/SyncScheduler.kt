package br.com.registromanutencao.data.sync

import android.content.Context

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf

import java.util.concurrent.TimeUnit

object SyncScheduler {

    private const val NOME_TRABALHO =
        "sincronizacao_automatica"
    private const val NOME_TRABALHO_EXCLUSOES =
        "sincronizacao_imediata_exclusoes"

    fun agendar(context: Context) {
        WorkManager.getInstance(
            context.applicationContext
        ).enqueueUniqueWork(
            NOME_TRABALHO,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            criarRequisicao()
        )
    }

    fun agendarExclusoesPendentesAoAbrir(context: Context) {
        WorkManager.getInstance(
            context.applicationContext
        ).enqueueUniqueWork(
            NOME_TRABALHO_EXCLUSOES,
            ExistingWorkPolicy.REPLACE,
            criarRequisicao(apenasExclusoesPendentes = true)
        )
    }

    private fun criarRequisicao(
        apenasExclusoesPendentes: Boolean = false
    ): androidx.work.OneTimeWorkRequest {
        val restricoes = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        return OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(restricoes)
            .setBackoffCriteria(
                BackoffPolicy.LINEAR,
                30,
                TimeUnit.SECONDS
            )
            .setInputData(
                workDataOf(
                    SyncWorker.KEY_ONLY_PENDING_DELETIONS to
                            apenasExclusoesPendentes
                )
            )
            .addTag("SYNC")
            .build()
    }
}