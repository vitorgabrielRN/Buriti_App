package br.com.grafica.calculadora.dados.repositorio

import br.com.grafica.calculadora.dados.local.dao.FaixaPrecoDao
import br.com.grafica.calculadora.dados.local.dao.FornecedorDao
import br.com.grafica.calculadora.dados.local.dao.OfertaFornecedorDao
import br.com.grafica.calculadora.dados.local.gerarUuid
import br.com.grafica.calculadora.dados.local.mapeador.paraDominio
import br.com.grafica.calculadora.dados.local.mapeador.paraEntidade
import br.com.grafica.calculadora.dados.local.tempoAtualMillis
import br.com.grafica.calculadora.dominio.modelo.Fornecedor
import br.com.grafica.calculadora.dominio.modelo.OfertaFornecedor
import br.com.grafica.calculadora.dominio.repositorio.FornecedorRepositorio
import br.com.grafica.calculadora.dominio.sincronizacao.SincronizadorAtelie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FornecedorRepositorioImpl(
    private val fornecedorDao: FornecedorDao,
    private val ofertaFornecedorDao: OfertaFornecedorDao,
    private val faixaPrecoDao: FaixaPrecoDao,
    private val sincronizador: SincronizadorAtelie
) : FornecedorRepositorio {

    override fun observarTodosFornecedores(): Flow<List<Fornecedor>> =
        fornecedorDao.observarTodos().map { lista -> lista.map { it.paraDominio() } }

    override fun observarTodasOfertas(): Flow<List<OfertaFornecedor>> =
        ofertaFornecedorDao.observarTodas().map { lista -> lista.map { it.paraDominio() } }

    override suspend fun salvarFornecedor(fornecedor: Fornecedor): Long {
        val base = fornecedor.paraEntidade()
        val agora = tempoAtualMillis()
        val idSalvo = if (base.id > 0L) {
            val existente = fornecedorDao.buscarPorId(base.id)
            val entidade = base.copy(
                uuid = existente?.uuid?.takeIf { it.isNotBlank() } ?: gerarUuid(),
                atualizadoEm = agora,
                deletado = false,
                pendenteSync = true
            )
            fornecedorDao.atualizar(entidade)
            entidade.id
        } else {
            val entidade = base.copy(
                uuid = gerarUuid(),
                atualizadoEm = agora,
                deletado = false,
                pendenteSync = true
            )
            fornecedorDao.inserir(entidade)
        }
        sincronizador.notificarAlteracaoLocal()
        return idSalvo
    }

    override suspend fun excluirFornecedor(fornecedor: Fornecedor) {
        val agora = tempoAtualMillis()
        val ofertas = ofertaFornecedorDao.listarPorFornecedorId(fornecedor.id)
        ofertas.forEach { oferta ->
            faixaPrecoDao.marcarDeletadasPorOfertaId(oferta.id, agora)
        }
        ofertaFornecedorDao.marcarDeletadasPorFornecedorId(fornecedor.id, agora)
        fornecedorDao.marcarDeletado(fornecedor.id, agora)
        sincronizador.notificarAlteracaoLocal()
    }

    override suspend fun salvarOfertaFornecedor(oferta: OfertaFornecedor): Long {
        val base = oferta.paraEntidade()
        val agora = tempoAtualMillis()
        val idSalvo = if (base.id > 0L) {
            val existente = ofertaFornecedorDao.buscarPorId(base.id)
            val entidade = base.copy(
                uuid = existente?.uuid?.takeIf { it.isNotBlank() } ?: gerarUuid(),
                atualizadoEm = agora,
                deletado = false,
                pendenteSync = true
            )
            ofertaFornecedorDao.atualizar(entidade)
            entidade.id
        } else {
            val entidade = base.copy(
                uuid = gerarUuid(),
                atualizadoEm = agora,
                deletado = false,
                pendenteSync = true
            )
            ofertaFornecedorDao.inserir(entidade)
        }
        sincronizador.notificarAlteracaoLocal()
        return idSalvo
    }

    override suspend fun excluirOfertaFornecedor(oferta: OfertaFornecedor) {
        val agora = tempoAtualMillis()
        faixaPrecoDao.marcarDeletadasPorOfertaId(oferta.id, agora)
        ofertaFornecedorDao.marcarDeletado(oferta.id, agora)
        sincronizador.notificarAlteracaoLocal()
    }
}
