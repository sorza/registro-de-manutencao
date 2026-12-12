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
        WHERE syncStatus != 'EXCLUSAO_PENDENTE'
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
       OR syncStatus = 'EXCLUSAO_PENDENTE'
    ORDER BY criadoEm ASC, id ASC
    """
    )
    suspend fun listarPendentes(): List<ManutencaoEntity>

    @Query(
        """
        UPDATE manutencoes
        SET syncStatus = 'EXCLUSAO_PENDENTE',
            atualizadoEm = :atualizadoEm,
            ultimaSincronizacao = NULL
        WHERE id = :id
        """
    )
    suspend fun marcarExclusaoPendente(
        id: Long,
        atualizadoEm: Long
    ): Int

    @Query(
        """
        DELETE FROM manutencoes
        WHERE id = :id
          AND syncId = :syncId
          AND syncStatus = 'EXCLUSAO_PENDENTE'
        """
    )
    suspend fun confirmarExclusao(
        id: Long,
        syncId: String
    ): Int

    @Query(
        """
    UPDATE manutencoes
    SET remoteId = :remoteId,
        syncStatus = CASE
            WHEN syncStatus = 'EXCLUSAO_PENDENTE' THEN 'EXCLUSAO_PENDENTE'
            WHEN equipamentoId = :equipamentoId
             AND defeito = :defeito
             AND prioridade = :prioridade
             AND status = :status
             AND fotoUri IS :fotoUri
             AND atualizadoEm = :atualizadoEm THEN 'SINCRONIZADO'
            ELSE 'PENDENTE'
        END,
        ultimaSincronizacao = CASE
            WHEN syncStatus = 'PENDENTE'
             AND equipamentoId = :equipamentoId
             AND defeito = :defeito
             AND prioridade = :prioridade
             AND status = :status
             AND fotoUri IS :fotoUri
             AND atualizadoEm = :atualizadoEm THEN :dataSincronizacao
            ELSE NULL
        END
    WHERE id = :id
      AND syncId = :syncId
      AND syncStatus IN ('PENDENTE', 'EXCLUSAO_PENDENTE')
    """
    )
    suspend fun marcarSincronizado(
        id: Long,
        syncId: String,
        remoteId: Long,
        equipamentoId: Long,
        defeito: String,
        prioridade: String,
        status: String,
        fotoUri: String?,
        atualizadoEm: Long,
        dataSincronizacao: Long
    ): Int

    @Query(
        """
    SELECT COUNT(*)
    FROM manutencoes
    WHERE equipamentoId = :equipamentoId
      AND syncStatus != 'EXCLUSAO_PENDENTE'
    """
    )
    suspend fun contarManutencoesAtivas(
        equipamentoId: Long
    ): Int
}