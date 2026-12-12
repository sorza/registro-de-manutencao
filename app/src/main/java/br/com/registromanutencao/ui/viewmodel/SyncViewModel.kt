package br.com.registromanutencao.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope

import br.com.registromanutencao.data.local.DatabaseProvider
import br.com.registromanutencao.data.remote.ApiClient
import br.com.registromanutencao.data.sync.SyncManager

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SyncViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        DatabaseProvider.getDatabase(application)

    private val syncManager = SyncManager(
        equipamentoDao = database.equipamentoDao(),
        manutencaoDao = database.manutencaoDao(),
        api = ApiClient.api
    )

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando = _sincronizando.asStateFlow()

    private val _mensagem = MutableStateFlow(
        "Sincronização ainda não executada."
    )

    val mensagem = _mensagem.asStateFlow()

    fun sincronizarAgora() {

        if (_sincronizando.value) return

        _sincronizando.value = true

        viewModelScope.launch {

            try {

                _mensagem.value =
                    "Sincronizando equipamentos e manutenções..."

                val resultado =
                    syncManager.sincronizarTudo()

                _mensagem.value = buildString {

                    appendLine(
                        if (resultado.totalPendentes == 0)
                            "Todos os registros estão sincronizados."
                        else
                            "Sincronização parcial ou indisponível."
                    )

                    appendLine(
                        "Equipamentos enviados: " +
                                resultado.equipamentos.sincronizados
                    )

                    appendLine(
                        "Manutenções enviadas: " +
                                resultado.manutencoes.sincronizados
                    )

                    appendLine(
                        "Total sincronizado: " +
                                resultado.totalSincronizados
                    )

                    append(
                        "Registros pendentes: " +
                                resultado.totalPendentes
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _mensagem.value =
                    "Não foi possível concluir a sincronização. " +
                            "Os dados locais foram preservados."

                android.util.Log.e(
                    "SYNC",
                    "Erro durante a sincronização",
                    e
                )

            } finally {

                _sincronizando.value = false
            }
        }
    }
}