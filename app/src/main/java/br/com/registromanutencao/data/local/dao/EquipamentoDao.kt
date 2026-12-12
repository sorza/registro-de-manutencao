package br.com.registromanutencao.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.OnConflictStrategy
import androidx.room.Transaction
import androidx.room.Update
import br.com.registromanutencao.data.local.entity.EquipamentoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipamentoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(
        equipamento: EquipamentoEntity
    )

    @Update
    suspend fun atualizar(
        equipamento: EquipamentoEntity
    ): Int

    @Query("DELETE FROM equipamentos WHERE id = :id")
    suspend fun excluirPorId(id: Long): Int

    @Query("SELECT COUNT(*) FROM manutencoes WHERE equipamentoId = :equipamentoId")
    fun observarQuantidadeManutencoes(equipamentoId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM manutencoes WHERE equipamentoId = :equipamentoId")
    suspend fun contarManutencoes(equipamentoId: Long): Int

    @Transaction
    suspend fun excluirSeNaoVinculado(equipamentoId: Long): Boolean {
        if (contarManutencoes(equipamentoId) > 0) return false
        return excluirPorId(equipamentoId) > 0
    }

    @Query("SELECT * FROM equipamentos ORDER BY nome")
    fun listarTodos(): Flow<List<EquipamentoEntity>>

    @Query(
        """
    SELECT * FROM equipamentos
    WHERE syncStatus = 'PENDENTE'
    ORDER BY id ASC
    """
    )
    suspend fun listarPendentes(): List<EquipamentoEntity>

    @Query(
        """
    UPDATE equipamentos
    SET syncStatus = 'SINCRONIZADO',
        ultimaSincronizacao = :dataSincronizacao
    WHERE id = :id
      AND syncId = :syncId
      AND syncStatus = 'PENDENTE'
      AND nome = :nome
      AND patrimonio = :patrimonio
      AND localizacao = :localizacao
      AND observacoes = :observacoes
    """
    )
    suspend fun marcarSincronizado(
        id: Long,
        syncId: String,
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