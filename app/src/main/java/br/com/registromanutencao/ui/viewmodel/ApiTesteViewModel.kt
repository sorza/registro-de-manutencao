package br.com.registromanutencao.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.registromanutencao.data.remote.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class ApiTesteViewModel : ViewModel() {

    private val _mensagem = MutableStateFlow(
        "Conexão ainda não testada."
    )

    val mensagem = _mensagem.asStateFlow()

    private val _testando = MutableStateFlow(false)

    val testando = _testando.asStateFlow()

    fun testarConexao() {

        if (_testando.value) return

        viewModelScope.launch {

            _testando.value = true
            _mensagem.value = "Conectando à API..."

            try {

                val resposta =
                    ApiClient.api.listarEquipamentos()

                if (resposta.isSuccessful) {

                    val equipamentos =
                        resposta.body().orEmpty()

                    _mensagem.value =
                        "API disponível! " +
                                "${equipamentos.size} equipamento(s) encontrado(s)."

                } else {

                    _mensagem.value =
                        "Erro HTTP: ${resposta.code()}"
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: IOException) {

                android.util.Log.e(
                    "API_TESTE",
                    "Falha na comunicação com a API",
                    e
                )

                _mensagem.value =
                    "Falha: ${e.javaClass.simpleName}: ${e.message}"
            } catch (e: Exception) {

                _mensagem.value =
                    "Erro ao consultar a API: " +
                            (e.message ?: "Resposta inválida.")

            } finally {

                _testando.value = false
            }
        }
    }
}