package br.com.registromanutencao.data.sync

import android.content.Context

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

import java.util.concurrent.TimeUnit

object SyncScheduler {

    private const val NOME_TRABALHO =
        "sincronizacao_automatica"

    fun agendar(context: Context) {

        val restricoes = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val requisicao =
            OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(restricoes)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .addTag("SYNC")
                .build()

        WorkManager.getInstance(
            context.applicationContext
        ).enqueueUniqueWork(
            NOME_TRABALHO,
            ExistingWorkPolicy.KEEP,
            requisicao
        )
    }
}