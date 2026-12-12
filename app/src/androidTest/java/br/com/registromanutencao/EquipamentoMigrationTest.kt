package br.com.registromanutencao

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.registromanutencao.data.local.AppDatabase
import br.com.registromanutencao.data.local.migration.MIGRATION_4_5
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EquipamentoMigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val nomeBanco = "migracao-equipamentos-${UUID.randomUUID()}.db"

    @After
    fun limparBanco() {
        context.deleteDatabase(nomeBanco)
    }

    @Test
    fun migracaoReenviaSincronizadosEPreservaExclusoesPendentes() = runBlocking {
        SQLiteDatabase.openOrCreateDatabase(
            context.getDatabasePath(nomeBanco).path, null
        ).use { db ->
            db.execSQL(
                """
                CREATE TABLE equipamentos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    nome TEXT NOT NULL, patrimonio TEXT NOT NULL,
                    localizacao TEXT NOT NULL, observacoes TEXT NOT NULL,
                    syncId TEXT NOT NULL DEFAULT '',
                    syncStatus TEXT NOT NULL DEFAULT 'PENDENTE',
                    ultimaSincronizacao INTEGER
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE manutencoes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    equipamentoId INTEGER NOT NULL,
                    defeito TEXT NOT NULL, prioridade TEXT NOT NULL,
                    status TEXT NOT NULL, fotoUri TEXT,
                    criadoEm INTEGER NOT NULL, atualizadoEm INTEGER NOT NULL,
                    syncId TEXT NOT NULL DEFAULT '',
                    syncStatus TEXT NOT NULL DEFAULT 'PENDENTE',
                    ultimaSincronizacao INTEGER,
                    FOREIGN KEY(equipamentoId) REFERENCES equipamentos(id)
                        ON UPDATE NO ACTION ON DELETE RESTRICT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX index_equipamentos_syncId ON equipamentos(syncId)"
            )
            db.execSQL("CREATE INDEX index_manutencoes_equipamentoId ON manutencoes(equipamentoId)")
            db.execSQL("CREATE UNIQUE INDEX index_manutencoes_syncId ON manutencoes(syncId)")
            db.execSQL(
                "INSERT INTO equipamentos (id, nome, patrimonio, localizacao, observacoes, syncId, syncStatus, ultimaSincronizacao) " +
                    "VALUES (1, 'Enviado', '', '', '', 'equipamento-1', 'SINCRONIZADO', 123)"
            )
            db.execSQL(
                "INSERT INTO equipamentos (id, nome, patrimonio, localizacao, observacoes, syncId, syncStatus) " +
                    "VALUES (2, 'Excluir', '', '', '', 'equipamento-2', 'EXCLUSAO_PENDENTE')"
            )
            db.execSQL(
                "INSERT INTO manutencoes (id, equipamentoId, defeito, prioridade, status, criadoEm, atualizadoEm, syncId, syncStatus, ultimaSincronizacao) " +
                    "VALUES (1, 1, 'Defeito', 'ALTA', 'ABERTA', 1, 1, 'manutencao-1', 'SINCRONIZADO', 123)"
            )
            db.execSQL(
                "INSERT INTO manutencoes (id, equipamentoId, defeito, prioridade, status, criadoEm, atualizadoEm, syncId, syncStatus) " +
                    "VALUES (2, 1, 'Excluir', 'ALTA', 'ABERTA', 1, 1, 'manutencao-2', 'EXCLUSAO_PENDENTE')"
            )
            db.version = 4
        }

        val migrado = Room.databaseBuilder(context, AppDatabase::class.java, nomeBanco)
            .addMigrations(MIGRATION_4_5)
            .build()
        try {
            val equipamentos = migrado.equipamentoDao().listarPendentes()
            val enviado = equipamentos.single { it.nome == "Enviado" }
            assertEquals("PENDENTE", enviado.syncStatus)
            assertNull(enviado.ultimaSincronizacao)
            assertNull(enviado.remoteId)
            assertEquals("EXCLUSAO_PENDENTE", equipamentos.single { it.nome == "Excluir" }.syncStatus)

            val manutencoes = migrado.manutencaoDao().listarPendentes()
            val enviada = manutencoes.single { it.defeito == "Defeito" }
            assertEquals("PENDENTE", enviada.syncStatus)
            assertNull(enviada.ultimaSincronizacao)
            assertNull(enviada.remoteId)
            assertEquals(
                "EXCLUSAO_PENDENTE",
                manutencoes.single { it.defeito == "Excluir" }.syncStatus
            )
        } finally {
            migrado.close()
        }
    }
}
