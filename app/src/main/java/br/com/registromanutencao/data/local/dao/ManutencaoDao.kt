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
}