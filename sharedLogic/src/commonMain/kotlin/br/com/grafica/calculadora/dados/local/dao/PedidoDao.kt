package br.com.grafica.calculadora.dados.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.com.grafica.calculadora.dados.local.entidade.PedidoEntidade
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {
    @Query("SELECT * FROM pedidos WHERE deletado = 0 ORDER BY id DESC")
    fun observarTodos(): Flow<List<PedidoEntidade>>

    @Query("SELECT COUNT(*) FROM pedidos WHERE deletado = 0")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(pedido: PedidoEntidade): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirVarios(pedidos: List<PedidoEntidade>)

    @Update
    suspend fun atualizar(pedido: PedidoEntidade)

    @Query("UPDATE pedidos SET etapa_pipeline = :etapa, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE id = :pedidoId")
    suspend fun atualizarEtapa(pedidoId: Long, etapa: EtapaPipeline, atualizadoEm: Long)

    @Query("UPDATE pedidos SET status_pagamento = :statusPagamento, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE id = :pedidoId")
    suspend fun atualizarStatusPagamento(pedidoId: Long, statusPagamento: StatusPagamento, atualizadoEm: Long)

    @Delete
    suspend fun excluir(pedido: PedidoEntidade)

    @Query("SELECT * FROM pedidos WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Long): PedidoEntidade?

    @Query("SELECT * FROM pedidos WHERE uuid = :uuid LIMIT 1")
    suspend fun buscarPorUuid(uuid: String): PedidoEntidade?

    @Query("SELECT * FROM pedidos WHERE pendente_sync = 1")
    suspend fun listarPendentesSync(): List<PedidoEntidade>

    @Query("UPDATE pedidos SET pendente_sync = 0 WHERE id = :id AND atualizado_em = :atualizadoEmEsperado")
    suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long)

    @Query("UPDATE pedidos SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE id = :id")
    suspend fun marcarDeletado(id: Long, atualizadoEm: Long)
}
