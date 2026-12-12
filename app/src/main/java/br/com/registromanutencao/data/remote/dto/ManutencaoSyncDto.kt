package br.com.registromanutencao.data.remote.dto

data class ManutencaoSyncDto(
    val equipamentoId: Long,
    val defeito: String,
    val prioridade: String,
    val status: String,
    val fotoUri: String? = null
)

data class ManutencaoEdicaoDto(
    val status: String,
    val fotoUri: String?
)

data class PrioridadeDto(
    val prioridade: String
)
