package br.com.grafica.calculadora.dados.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.com.grafica.calculadora.dados.local.entidade.FaixaPrecoEntidade
import br.com.grafica.calculadora.dados.local.entidade.ProdutoEntidade
import kotlinx.coroutines.flow.Flow

@Dao
interface ProdutoDao {
    @Query("SELECT * FROM produtos WHERE deletado = 0 ORDER BY nome ASC")
    fun observarTodos(): Flow<List<ProdutoEntidade>>

    @Query("SELECT COUNT(*) FROM produtos WHERE deletado = 0")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(produto: ProdutoEntidade): Long

    @Update
    suspend fun atualizar(produto: ProdutoEntidade)

    @Delete
    suspend fun excluir(produto: ProdutoEntidade)

    @Query("SELECT * FROM produtos WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Long): ProdutoEntidade?

    @Query("SELECT * FROM produtos WHERE uuid = :uuid LIMIT 1")
    suspend fun buscarPorUuid(uuid: String): ProdutoEntidade?

    @Query("SELECT * FROM produtos WHERE pendente_sync = 1")
    suspend fun listarPendentesSync(): List<ProdutoEntidade>

    @Query("UPDATE produtos SET pendente_sync = 0 WHERE id = :id AND atualizado_em = :atualizadoEmEsperado")
    suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long)

    @Query("UPDATE produtos SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE id = :id")
    suspend fun marcarDeletado(id: Long, atualizadoEm: Long)
}

@Dao
interface FaixaPrecoDao {
    @Query("SELECT * FROM faixas_preco WHERE deletado = 0 ORDER BY produto_id ASC, quantidade_minima ASC")
    fun observarTodas(): Flow<List<FaixaPrecoEntidade>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(faixa: FaixaPrecoEntidade): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirVarias(faixas: List<FaixaPrecoEntidade>)

    @Update
    suspend fun atualizar(faixa: FaixaPrecoEntidade)

    @Delete
    suspend fun excluir(faixa: FaixaPrecoEntidade)

    @Query("SELECT * FROM faixas_preco WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Long): FaixaPrecoEntidade?

    @Query("SELECT * FROM faixas_preco WHERE uuid = :uuid LIMIT 1")
    suspend fun buscarPorUuid(uuid: String): FaixaPrecoEntidade?

    @Query("SELECT * FROM faixas_preco WHERE pendente_sync = 1")
    suspend fun listarPendentesSync(): List<FaixaPrecoEntidade>

    @Query("UPDATE faixas_preco SET pendente_sync = 0 WHERE id = :id AND atualizado_em = :atualizadoEmEsperado")
    suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long)

    @Query("UPDATE faixas_preco SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE id = :id")
    suspend fun marcarDeletado(id: Long, atualizadoEm: Long)

    @Query("UPDATE faixas_preco SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE produto_id = :produtoId AND deletado = 0")
    suspend fun marcarDeletadasPorProdutoId(produtoId: Long, atualizadoEm: Long)

    @Query("UPDATE faixas_preco SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE oferta_fornecedor_id = :ofertaId AND deletado = 0")
    suspend fun marcarDeletadasPorOfertaId(ofertaId: Long, atualizadoEm: Long)
}
