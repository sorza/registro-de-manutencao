package br.com.registromanutencao.domain

data class Equipamento(
    val id: Long,
    val nome: String,
    val patrimonio: String,
    val localizacao: String,
    val observacoes: String = ""
)