package br.com.registromanutencao.domain

enum class StatusManutencao (val descricao: String) {
    ABERTA("Aberta"),
    EM_ANDAMENTO("Em andamento"),
    AGUARDANDO_PECA("Aguardando peça"),
    CONCLUIDA("Concluída")
}