package br.com.registromanutencao.data.remote

import br.com.registromanutencao.data.remote.dto.EquipamentoSyncDto
import br.com.registromanutencao.data.remote.dto.ManutencaoSyncDto

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface RegistroManutencaoApi {

    @GET("equipamentos")
    suspend fun listarEquipamentos(): Response<List<EquipamentoRespostaDto>>

    @POST("sync/equipamentos")
    suspend fun sincronizarEquipamento(
        @Body equipamento: EquipamentoSyncDto
    ): Response<EquipamentoRespostaDto>

    @POST("sync/manutencoes")
    suspend fun sincronizarManutencao(
        @Body manutencao: ManutencaoSyncDto
    ): Response<ManutencaoRespostaDto>
}