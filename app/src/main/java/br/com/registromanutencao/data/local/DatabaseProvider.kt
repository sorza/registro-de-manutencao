package br.com.registromanutencao.data.local

import android.content.Context
import androidx.room.Room

import br.com.registromanutencao.data.local.migration.MIGRATION_1_2
import br.com.registromanutencao.data.local.migration.MIGRATION_2_3

object DatabaseProvider {

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "registro_manutencao.db"
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3
                )
                .build()

            INSTANCE = instance

            instance
        }
    }
}