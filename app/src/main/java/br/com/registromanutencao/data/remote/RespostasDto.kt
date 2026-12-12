package br.com.registromanutencao.data.remote

data class EquipamentoRespostaDto(
    val id: Long,
    val nome: String,
    val patrimonio: String,
    val localizacao: String,
    val observacoes: String
)

data class ManutencaoRespostaDto(
    val id: Long,
    val equipamentoId: Long,
    val equipamento: String,
    val defeito: String,
    val prioridade: String,
    val status: String,
    val fotoUri: String?,
    val criadoEm: Long,
    val atualizadoEm: Long
)