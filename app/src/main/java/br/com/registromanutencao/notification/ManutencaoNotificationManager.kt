package br.com.registromanutencao.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

import br.com.registromanutencao.MainActivity
import br.com.registromanutencao.R

object ManutencaoNotificationManager {

    private const val CHANNEL_ID = "manutencoes_criticas"

    fun criarCanal(context: Context) {

        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        val canal = NotificationChannel(
            CHANNEL_ID,
            "Manutenções críticas",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description =
                "Alertas sobre manutenções de prioridade crítica."
        }

        manager.createNotificationChannel(canal)
    }

    fun notificarManutencaoCritica(
        context: Context,
        manutencaoId: Long,
        equipamento: String,
        defeito: String
    ) {

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        criarCanal(context)

        val intent = Intent(
            context,
            MainActivity::class.java
        )

        val pendingIntent = PendingIntent.getActivity(
            context,
            manutencaoId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val notificacao = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Manutenção crítica registrada")
            .setContentText("$equipamento: $defeito")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$equipamento: $defeito")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(
            manutencaoId.hashCode(),
            notificacao
        )
    }
}