package br.com.grafica.calculadora.dados.repositorio

import br.com.grafica.calculadora.dados.local.dao.FaixaPrecoDao
import br.com.grafica.calculadora.dados.local.dao.MaterialDao
import br.com.grafica.calculadora.dados.local.mapeador.paraDominio
import br.com.grafica.calculadora.dados.local.mapeador.paraEntidade
import br.com.grafica.calculadora.dados.seed.CatalogoInicial
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.repositorio.MaterialRepositorio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MaterialRepositorioImpl(
    private val materialDao: MaterialDao,
    private val faixaPrecoDao: FaixaPrecoDao
) : MaterialRepositorio {

    override fun observarTodosMateriais(): Flow<List<Material>> =
        materialDao.observarTodos().map { lista -> lista.map { it.paraDominio() } }

    override fun observarTodasFaixasPreco(): Flow<List<FaixaPreco>> =
        faixaPrecoDao.observarTodas().map { lista -> lista.map { it.paraDominio() } }

    override suspend fun salvarMaterial(material: Material): Long {
        val entidade = material.paraEntidade()
        return if (entidade.id > 0L) {
            materialDao.atualizar(entidade)
            entidade.id
        } else {
            materialDao.inserir(entidade)
        }
    }

    override suspend fun excluirMaterial(material: Material) {
        materialDao.excluir(material.paraEntidade())
    }

    override suspend fun salvarFaixaPreco(faixa: FaixaPreco): Long {
        val entidade = faixa.paraEntidade()
        return if (entidade.id > 0L) {
            faixaPrecoDao.atualizar(entidade)
            entidade.id
        } else {
            faixaPrecoDao.inserir(entidade)
        }
    }

    override suspend fun excluirFaixaPreco(faixa: FaixaPreco) {
        faixaPrecoDao.excluir(faixa.paraEntidade())
    }

    override suspend fun garantirDadosIniciais() {
        if (materialDao.contar() == 0) {
            CatalogoInicial.materiaisProducaoPropria().forEach { seed ->
                val materialId = materialDao.inserir(seed.material)
                val faixas = seed.faixas(materialId)
                if (faixas.isNotEmpty()) {
                    faixaPrecoDao.inserirVarias(faixas)
                }
            }
        }
    }
}
