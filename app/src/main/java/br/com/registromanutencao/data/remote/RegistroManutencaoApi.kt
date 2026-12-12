package br.com.registromanutencao.data.remote

import br.com.registromanutencao.data.remote.dto.EquipamentoSyncDto
import br.com.registromanutencao.data.remote.dto.ManutencaoEdicaoDto
import br.com.registromanutencao.data.remote.dto.ManutencaoSyncDto
import br.com.registromanutencao.data.remote.dto.PrioridadeDto
import br.com.registromanutencao.data.remote.dto.EquipamentoCriacaoSyncDto
import br.com.registromanutencao.data.remote.dto.ManutencaoCriacaoSyncDto

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Path

interface RegistroManutencaoApi {

    @GET("equipamentos")
    suspend fun listarEquipamentos(): Response<List<EquipamentoRespostaDto>>

    @POST("equipamentos")
    suspend fun criarEquipamento(
        @Body equipamento: EquipamentoSyncDto
    ): Response<EquipamentoRespostaDto>

    @PUT("equipamentos/{id}")
    suspend fun atualizarEquipamento(
        @Path("id") id: Long,
        @Body equipamento: EquipamentoSyncDto
    ): Response<EquipamentoRespostaDto>

    @DELETE("equipamentos/{id}")
    suspend fun excluirEquipamento(
        @Path("id") id: Long
    ): Response<Unit>

    @POST("manutencoes")
    suspend fun criarManutencao(
        @Body manutencao: ManutencaoSyncDto
    ): Response<ManutencaoRespostaDto>

    @PUT("manutencoes/{id}")
    suspend fun atualizarManutencao(
        @Path("id") id: Long,
        @Body manutencao: ManutencaoEdicaoDto
    ): Response<ManutencaoRespostaDto>

    @PATCH("manutencoes/{id}/prioridade")
    suspend fun atualizarPrioridadeManutencao(
        @Path("id") id: Long,
        @Body prioridade: PrioridadeDto
    ): Response<ManutencaoRespostaDto>

    @DELETE("manutencoes/{id}")
    suspend fun excluirManutencao(
        @Path("id") id: Long
    ): Response<Unit>

    @POST("sync/equipamentos")
    suspend fun criarEquipamentoSincronizado(
        @Body equipamento: EquipamentoCriacaoSyncDto
    ): Response<EquipamentoRespostaDto>

    @POST("sync/manutencoes")
    suspend fun criarManutencaoSincronizada(
        @Body manutencao: ManutencaoCriacaoSyncDto
    ): Response<ManutencaoRespostaDto>
}