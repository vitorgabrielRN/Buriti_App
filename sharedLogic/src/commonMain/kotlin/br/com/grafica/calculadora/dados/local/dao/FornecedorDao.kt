package br.com.grafica.calculadora.dados.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.com.grafica.calculadora.dados.local.entidade.FornecedorEntidade
import br.com.grafica.calculadora.dados.local.entidade.OfertaFornecedorEntidade
import kotlinx.coroutines.flow.Flow

@Dao
interface FornecedorDao {
    @Query("SELECT * FROM fornecedores WHERE deletado = 0 ORDER BY id ASC")
    fun observarTodos(): Flow<List<FornecedorEntidade>>

    @Query("SELECT COUNT(*) FROM fornecedores WHERE deletado = 0")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(fornecedor: FornecedorEntidade): Long

    @Update
    suspend fun atualizar(fornecedor: FornecedorEntidade)

    @Delete
    suspend fun excluir(fornecedor: FornecedorEntidade)

    @Query("SELECT * FROM fornecedores WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Long): FornecedorEntidade?

    @Query("SELECT * FROM fornecedores WHERE uuid = :uuid LIMIT 1")
    suspend fun buscarPorUuid(uuid: String): FornecedorEntidade?

    @Query("SELECT * FROM fornecedores WHERE pendente_sync = 1")
    suspend fun listarPendentesSync(): List<FornecedorEntidade>

    @Query("UPDATE fornecedores SET pendente_sync = 0 WHERE id = :id AND atualizado_em = :atualizadoEmEsperado")
    suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long)

    @Query("UPDATE fornecedores SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE id = :id")
    suspend fun marcarDeletado(id: Long, atualizadoEm: Long)
}

@Dao
interface OfertaFornecedorDao {
    @Query("SELECT * FROM ofertas_fornecedor WHERE deletado = 0 ORDER BY produto_id ASC, fornecedor_id ASC")
    fun observarTodas(): Flow<List<OfertaFornecedorEntidade>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(oferta: OfertaFornecedorEntidade): Long

    @Update
    suspend fun atualizar(oferta: OfertaFornecedorEntidade)

    @Delete
    suspend fun excluir(oferta: OfertaFornecedorEntidade)

    @Query("SELECT * FROM ofertas_fornecedor WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Long): OfertaFornecedorEntidade?

    @Query("SELECT * FROM ofertas_fornecedor WHERE uuid = :uuid LIMIT 1")
    suspend fun buscarPorUuid(uuid: String): OfertaFornecedorEntidade?

    @Query("SELECT * FROM ofertas_fornecedor WHERE pendente_sync = 1")
    suspend fun listarPendentesSync(): List<OfertaFornecedorEntidade>

    @Query("UPDATE ofertas_fornecedor SET pendente_sync = 0 WHERE id = :id AND atualizado_em = :atualizadoEmEsperado")
    suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long)

    @Query("UPDATE ofertas_fornecedor SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE id = :id")
    suspend fun marcarDeletado(id: Long, atualizadoEm: Long)

    @Query("SELECT * FROM ofertas_fornecedor WHERE produto_id = :produtoId AND deletado = 0")
    suspend fun listarPorProdutoId(produtoId: Long): List<OfertaFornecedorEntidade>

    @Query("SELECT * FROM ofertas_fornecedor WHERE fornecedor_id = :fornecedorId AND deletado = 0")
    suspend fun listarPorFornecedorId(fornecedorId: Long): List<OfertaFornecedorEntidade>

    @Query("UPDATE ofertas_fornecedor SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE produto_id = :produtoId AND deletado = 0")
    suspend fun marcarDeletadasPorProdutoId(produtoId: Long, atualizadoEm: Long)

    @Query("UPDATE ofertas_fornecedor SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE fornecedor_id = :fornecedorId AND deletado = 0")
    suspend fun marcarDeletadasPorFornecedorId(fornecedorId: Long, atualizadoEm: Long)
}
