package br.com.registromanutencao.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "UPDATE equipamentos SET syncStatus = 'PENDENTE', ultimaSincronizacao = NULL " +
                "WHERE syncStatus = 'SINCRONIZADO'"
        )
    }
}
