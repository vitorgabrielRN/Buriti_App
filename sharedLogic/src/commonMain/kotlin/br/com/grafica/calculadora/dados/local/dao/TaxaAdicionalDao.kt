package br.com.grafica.calculadora.dados.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.com.grafica.calculadora.dados.local.entidade.TaxaAdicionalEntidade
import kotlinx.coroutines.flow.Flow

@Dao
interface TaxaAdicionalDao {
    @Query("SELECT * FROM taxas_adicionais WHERE deletado = 0 ORDER BY id ASC")
    fun observarTodas(): Flow<List<TaxaAdicionalEntidade>>

    @Query("SELECT COUNT(*) FROM taxas_adicionais WHERE deletado = 0")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(taxa: TaxaAdicionalEntidade): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirVarias(taxas: List<TaxaAdicionalEntidade>)

    @Update
    suspend fun atualizar(taxa: TaxaAdicionalEntidade)

    @Delete
    suspend fun excluir(taxa: TaxaAdicionalEntidade)

    @Query("SELECT * FROM taxas_adicionais WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Long): TaxaAdicionalEntidade?

    @Query("SELECT * FROM taxas_adicionais WHERE uuid = :uuid LIMIT 1")
    suspend fun buscarPorUuid(uuid: String): TaxaAdicionalEntidade?

    @Query("SELECT * FROM taxas_adicionais WHERE pendente_sync = 1")
    suspend fun listarPendentesSync(): List<TaxaAdicionalEntidade>

    @Query("UPDATE taxas_adicionais SET pendente_sync = 0 WHERE id = :id AND atualizado_em = :atualizadoEmEsperado")
    suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long)

    @Query("UPDATE taxas_adicionais SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE id = :id")
    suspend fun marcarDeletado(id: Long, atualizadoEm: Long)
}
