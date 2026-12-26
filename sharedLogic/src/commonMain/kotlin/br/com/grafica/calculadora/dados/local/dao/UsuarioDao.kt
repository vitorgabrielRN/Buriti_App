package br.com.grafica.calculadora.dados.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.com.grafica.calculadora.dados.local.entidade.UsuarioEntidade
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE logado = 1 AND deletado = 0 LIMIT 1")
    fun observarUsuarioLogado(): Flow<UsuarioEntidade?>

    @Query("SELECT * FROM usuarios WHERE logado = 1 AND deletado = 0 LIMIT 1")
    suspend fun obterUsuarioLogado(): UsuarioEntidade?

    @Query("SELECT * FROM usuarios WHERE LOWER(email) = LOWER(:email) AND deletado = 0 LIMIT 1")
    suspend fun buscarPorEmail(email: String): UsuarioEntidade?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(usuario: UsuarioEntidade): Long

    @Update
    suspend fun atualizar(usuario: UsuarioEntidade)

    @Query("UPDATE usuarios SET logado = 0")
    suspend fun deslogarTodos()

    @Query("UPDATE usuarios SET logado = 1 WHERE id = :usuarioId AND deletado = 0")
    suspend fun definirLogado(usuarioId: Long)

    @Query("SELECT * FROM usuarios WHERE deletado = 0 ORDER BY logado DESC, id ASC LIMIT 1")
    suspend fun buscarPrimeiroAtivo(): UsuarioEntidade?

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Long): UsuarioEntidade?

    @Query("SELECT * FROM usuarios WHERE uuid = :uuid LIMIT 1")
    suspend fun buscarPorUuid(uuid: String): UsuarioEntidade?

    @Query("SELECT * FROM usuarios WHERE pendente_sync = 1")
    suspend fun listarPendentesSync(): List<UsuarioEntidade>

    @Query("UPDATE usuarios SET pendente_sync = 0 WHERE id = :id AND atualizado_em = :atualizadoEmEsperado")
    suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long)

    @Query("UPDATE usuarios SET deletado = 1, atualizado_em = :atualizadoEm, pendente_sync = 1 WHERE id = :id")
    suspend fun marcarDeletado(id: Long, atualizadoEm: Long)
}
