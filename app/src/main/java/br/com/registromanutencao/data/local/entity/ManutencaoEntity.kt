package br.com.registromanutencao.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "manutencoes",

    foreignKeys = [
        ForeignKey(
            entity = EquipamentoEntity::class,
            parentColumns = ["id"],
            childColumns = ["equipamentoId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],

    indices = [
        Index(value = ["equipamentoId"])
    ]
)
data class ManutencaoEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val equipamentoId: Long,

    val defeito: String,

    val prioridade: String,

    val status: String,

    val fotoUri: String? = null,

    val criadoEm: Long = System.currentTimeMillis(),

    val atualizadoEm: Long = System.currentTimeMillis()
)