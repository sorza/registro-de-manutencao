package br.com.registromanutencao.data.remote.dto

data class ManutencaoSyncDto(
    val syncId: String,
    val equipamentoSyncId: String,
    val defeito: String,
    val prioridade: String,
    val status: String,
    val fotoUri: String? = null
)
