package br.com.registromanutencao.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

import java.util.UUID

val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {

        // Equipamentos
        db.execSQL(
            "ALTER TABLE equipamentos ADD COLUMN syncId TEXT NOT NULL DEFAULT ''"
        )

        db.execSQL(
            "ALTER TABLE equipamentos ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'PENDENTE'"
        )

        db.execSQL(
            "ALTER TABLE equipamentos ADD COLUMN ultimaSincronizacao INTEGER"
        )

        // Manutenções
        db.execSQL(
            "ALTER TABLE manutencoes ADD COLUMN syncId TEXT NOT NULL DEFAULT ''"
        )

        db.execSQL(
            "ALTER TABLE manutencoes ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'PENDENTE'"
        )

        db.execSQL(
            "ALTER TABLE manutencoes ADD COLUMN ultimaSincronizacao INTEGER"
        )

        // Atribui UUID aos equipamentos existentes.
        db.query("SELECT id FROM equipamentos").use { cursor ->

            while (cursor.moveToNext()) {

                val id = cursor.getLong(0)

                db.execSQL(
                    "UPDATE equipamentos SET syncId = ? WHERE id = ?",
                    arrayOf(UUID.randomUUID().toString(), id)
                )
            }
        }

        // Atribui UUID às manutenções existentes.
        db.query("SELECT id FROM manutencoes").use { cursor ->

            while (cursor.moveToNext()) {

                val id = cursor.getLong(0)

                db.execSQL(
                    "UPDATE manutencoes SET syncId = ? WHERE id = ?",
                    arrayOf(UUID.randomUUID().toString(), id)
                )
            }
        }

        // Cria índices únicos.
        db.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS
            index_equipamentos_syncId
            ON equipamentos(syncId)
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS
            index_manutencoes_syncId
            ON manutencoes(syncId)
            """.trimIndent()
        )
    }
}