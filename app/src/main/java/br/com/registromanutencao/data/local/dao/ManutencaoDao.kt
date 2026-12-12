package br.com.registromanutencao.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

import br.com.registromanutencao.data.local.entity.ManutencaoEntity

import kotlinx.coroutines.flow.Flow

@Dao
interface ManutencaoDao {

    @Insert
    suspend fun inserir(
        manutencao: ManutencaoEntity
    ): Long

    @Query(
        """
        SELECT * FROM manutencoes
        ORDER BY criadoEm DESC
        """
    )
    fun listarTodas(): Flow<List<ManutencaoEntity>>

    @Query(
        """
        SELECT * FROM manutencoes
        WHERE equipamentoId = :equipamentoId
        ORDER BY criadoEm DESC
        """
    )
    fun listarPorEquipamento(
        equipamentoId: Long
    ): Flow<List<ManutencaoEntity>>

    @Query(
        """
        SELECT * FROM manutencoes
        WHERE id = :id
        LIMIT 1
        """
    )
    suspend fun buscarPorId(
        id: Long
    ): ManutencaoEntity?

    @Update
    suspend fun atualizar(
        manutencao: ManutencaoEntity
    ): Int

    @Query(
        """
    SELECT * FROM manutencoes
    WHERE syncStatus = 'PENDENTE'
    ORDER BY criadoEm ASC, id ASC
    """
    )
    suspend fun listarPendentes(): List<ManutencaoEntity>

    @Query(
        """
    UPDATE manutencoes
    SET syncStatus = 'SINCRONIZADO',
        ultimaSincronizacao = :dataSincronizacao
    WHERE id = :id
      AND syncId = :syncId
      AND syncStatus = 'PENDENTE'
      AND equipamentoId = :equipamentoId
      AND defeito = :defeito
      AND prioridade = :prioridade
      AND status = :status
      AND fotoUri IS :fotoUri
      AND atualizadoEm = :atualizadoEm
    """
    )
    suspend fun marcarSincronizado(
        id: Long,
        syncId: String,
        equipamentoId: Long,
        defeito: String,
        prioridade: String,
        status: String,
        fotoUri: String?,
        atualizadoEm: Long,
        dataSincronizacao: Long
    ): Int
}