package br.com.registromanutencao.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.OnConflictStrategy
import androidx.room.Transaction
import br.com.registromanutencao.data.local.entity.EquipamentoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipamentoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(
        equipamento: EquipamentoEntity
    )

    @Query("""
        UPDATE equipamentos
        SET nome = :nome, patrimonio = :patrimonio,
            localizacao = :localizacao, observacoes = :observacoes,
            syncStatus = 'PENDENTE', ultimaSincronizacao = NULL
        WHERE id = :id AND syncStatus != 'EXCLUSAO_PENDENTE'
    """)
    suspend fun atualizar(
        id: Long,
        nome: String,
        patrimonio: String,
        localizacao: String,
        observacoes: String
    ): Int

    @Query("""
        UPDATE equipamentos SET syncStatus = 'EXCLUSAO_PENDENTE'
        WHERE id = :id AND syncStatus != 'EXCLUSAO_PENDENTE'
    """)
    suspend fun marcarExclusaoPendente(id: Long): Int

    @Query("""
        DELETE FROM equipamentos
        WHERE id = :id AND syncId = :syncId
          AND syncStatus = 'EXCLUSAO_PENDENTE'
    """)
    suspend fun confirmarExclusao(id: Long, syncId: String): Int

    @Query(
        """
    SELECT COUNT(*)
    FROM manutencoes
    WHERE equipamentoId = :equipamentoId
      AND syncStatus != 'EXCLUSAO_PENDENTE'
    """
    )
    fun observarQuantidadeManutencoes(
        equipamentoId: Long
    ): Flow<Int>

    @Query(
        """
    SELECT COUNT(*)
    FROM manutencoes
    WHERE equipamentoId = :equipamentoId
      AND syncStatus != 'EXCLUSAO_PENDENTE'
    """
    )
    suspend fun contarManutencoes(
        equipamentoId: Long
    ): Int

    @Transaction
    suspend fun excluirSeNaoVinculado(equipamentoId: Long): Boolean {
        if (contarManutencoes(equipamentoId) > 0) return false
        return marcarExclusaoPendente(equipamentoId) > 0
    }

    @Query("SELECT * FROM equipamentos WHERE syncStatus != 'EXCLUSAO_PENDENTE' ORDER BY nome")
    fun listarTodos(): Flow<List<EquipamentoEntity>>

    @Query(
        """
    SELECT * FROM equipamentos
    WHERE syncStatus IN ('PENDENTE', 'EXCLUSAO_PENDENTE')
    ORDER BY id ASC
    """
    )
    suspend fun listarPendentes(): List<EquipamentoEntity>

    @Query(
        """
    UPDATE equipamentos
    SET remoteId = :remoteId,
        syncStatus = CASE
            WHEN syncStatus = 'EXCLUSAO_PENDENTE' THEN 'EXCLUSAO_PENDENTE'
            WHEN nome = :nome
             AND patrimonio = :patrimonio
             AND localizacao = :localizacao
             AND observacoes = :observacoes THEN 'SINCRONIZADO'
            ELSE 'PENDENTE'
        END,
        ultimaSincronizacao = CASE
            WHEN syncStatus = 'PENDENTE'
             AND nome = :nome
             AND patrimonio = :patrimonio
             AND localizacao = :localizacao
             AND observacoes = :observacoes THEN :dataSincronizacao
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
        nome: String,
        patrimonio: String,
        localizacao: String,
        observacoes: String,
        dataSincronizacao: Long
    ): Int

    @Query(
        """
    SELECT * FROM equipamentos
    WHERE id = :id
    LIMIT 1
    """
    )
    suspend fun buscarPorId(
        id: Long
    ): EquipamentoEntity?

}