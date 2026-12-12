package br.com.registromanutencao.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

import br.com.registromanutencao.data.local.dao.EquipamentoDao
import br.com.registromanutencao.data.local.dao.ManutencaoDao

import br.com.registromanutencao.data.local.entity.EquipamentoEntity
import br.com.registromanutencao.data.local.entity.ManutencaoEntity

@Database(
    entities = [
        EquipamentoEntity::class,
        ManutencaoEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun equipamentoDao(): EquipamentoDao

    abstract fun manutencaoDao(): ManutencaoDao
}