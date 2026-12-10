package br.com.registromanutencao.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipamentos")
data class EquipamentoEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val nome: String,

    val patrimonio: String,

    val localizacao: String,

    val observacoes: String = ""
)