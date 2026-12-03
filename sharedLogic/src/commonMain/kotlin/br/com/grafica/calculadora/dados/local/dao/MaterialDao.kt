package br.com.grafica.calculadora.dados.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.com.grafica.calculadora.dados.local.entidade.FaixaPrecoEntidade
import br.com.grafica.calculadora.dados.local.entidade.MaterialEntidade
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialDao {
    @Query("SELECT * FROM materiais ORDER BY tipo ASC, nome ASC")
    fun observarTodos(): Flow<List<MaterialEntidade>>

    @Query("SELECT COUNT(*) FROM materiais")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(material: MaterialEntidade): Long

    @Update
    suspend fun atualizar(material: MaterialEntidade)

    @Delete
    suspend fun excluir(material: MaterialEntidade)
}

@Dao
interface FaixaPrecoDao {
    @Query("SELECT * FROM faixas_preco ORDER BY material_id ASC, quantidade_minima ASC")
    fun observarTodas(): Flow<List<FaixaPrecoEntidade>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(faixa: FaixaPrecoEntidade): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirVarias(faixas: List<FaixaPrecoEntidade>)

    @Update
    suspend fun atualizar(faixa: FaixaPrecoEntidade)

    @Delete
    suspend fun excluir(faixa: FaixaPrecoEntidade)
}
