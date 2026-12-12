package br.com.registromanutencao.data.remote.dto

data class EquipamentoCriacaoSyncDto(
    val syncId: String,
    val nome: String,
    val patrimonio: String,
    val localizacao: String,
    val observacoes: String
)