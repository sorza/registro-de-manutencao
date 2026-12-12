package br.com.registromanutencao.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE equipamentos ADD COLUMN remoteId INTEGER")
        db.execSQL("ALTER TABLE manutencoes ADD COLUMN remoteId INTEGER")
        db.execSQL(
            "UPDATE equipamentos SET syncStatus = 'PENDENTE', ultimaSincronizacao = NULL " +
                "WHERE syncStatus = 'SINCRONIZADO'"
        )
        db.execSQL(
            "UPDATE manutencoes SET syncStatus = 'PENDENTE', ultimaSincronizacao = NULL " +
                "WHERE syncStatus = 'SINCRONIZADO'"
        )
    }
}
