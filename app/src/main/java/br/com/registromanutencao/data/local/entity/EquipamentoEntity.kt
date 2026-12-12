package br.com.registromanutencao.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

import java.util.UUID

@Entity(
    tableName = "equipamentos",
    indices = [
        Index(value = ["syncId"], unique = true)
    ]
)
data class EquipamentoEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val nome: String,

    val patrimonio: String,

    val localizacao: String,

    val observacoes: String = "",

    @ColumnInfo(defaultValue = "''")
    val syncId: String = UUID.randomUUID().toString(),

    @ColumnInfo(defaultValue = "'PENDENTE'")
    val syncStatus: String = "PENDENTE",

    val ultimaSincronizacao: Long? = null,

    val remoteId: Long? = null
)