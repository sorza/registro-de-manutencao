package br.com.registromanutencao.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS manutencoes (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                equipamentoId INTEGER NOT NULL,
                defeito TEXT NOT NULL,
                prioridade TEXT NOT NULL,
                status TEXT NOT NULL,
                fotoUri TEXT,
                criadoEm INTEGER NOT NULL,
                atualizadoEm INTEGER NOT NULL,

                FOREIGN KEY(equipamentoId)
                REFERENCES equipamentos(id)
                ON UPDATE NO ACTION
                ON DELETE RESTRICT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
            index_manutencoes_equipamentoId
            ON manutencoes(equipamentoId)
            """.trimIndent()
        )
    }
}