package br.com.registromanutencao.domain

data class Manutencao(
    val id: Long,
    val equipamento: String,
    val defeito: String,
    val prioridade: Prioridade,
    val status: StatusManutencao,
    val fotoUri: String? = null
)
