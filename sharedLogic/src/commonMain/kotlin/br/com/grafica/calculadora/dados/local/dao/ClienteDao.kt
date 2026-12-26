package br.com.grafica.calculadora.dados.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.com.grafica.calculadora.dados.local.entidade.ClienteEntidade
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {
    @Query(
        """
        SELECT * FROM clientes 
        WHERE deletado = 0 AND (nome LIKE '%' || :consulta || '%' 
           OR documento LIKE '%' || :consulta || '%')
        ORDER BY nome ASC 
        LIMIT 10
        """
    )
    suspend fun buscarPorNomeOuDocumento(consulta: String): List<ClienteEntidade>

    @Query("SELECT * FROM clientes WHERE deletado = 0 ORDER BY nome ASC")
    fun observarTodos(): Flow<List<ClienteEntidade>>

    @Query("SELECT * FROM clientes WHERE LOWER(nome) = LOWER(:nome) AND documento = :documento AND deletado = 0 LIMIT 1")
    suspend fun encontrarPorNomeEDocumento(nome: String, documento: String): ClienteEntidade?

    @Query("SELECT * FROM clientes WHERE LOWER(nome) = LOWER(:nome) AND deletado = 0 LIMIT 1")
    suspend fun encontrarPorNomeExato(nome: String): ClienteEntidade?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(cliente: ClienteEntidade): Long

    @Update
    suspend fun atualizar(cliente: ClienteEntidade)

    @Delete
    suspend fun excluir(cliente: ClienteEntidade)

    @Query("SELECT * FROM clientes WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Long): ClienteEntidade?

    @Query("SELECT * FROM clientes WHERE uuid = :uuid LIMIT 1")
    suspend fun buscarPorUuid(uuid: String): ClienteEntidade?

    @Query("SELECT * FROM clientes WHERE pendente_sync = 1")
    suspend fun listarPendentesSync(): List<ClienteEntidade>

    @Query("UPDATE clientes SET pendente_sync = 0 WHERE id = :id AND atualizado_em = :atualizadoEmEsperado")
    suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long)

    @Query("UPDATE clientes SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE id = :id")
    suspend fun marcarDeletado(id: Long, atualizadoEm: Long)
}
