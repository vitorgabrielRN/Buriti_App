package br.com.grafica.calculadora.dados.repositorio

import br.com.grafica.calculadora.dados.local.dao.PedidoDao
import br.com.grafica.calculadora.dados.local.gerarUuid
import br.com.grafica.calculadora.dados.local.mapeador.paraDominio
import br.com.grafica.calculadora.dados.local.mapeador.paraEntidade
import br.com.grafica.calculadora.dados.local.tempoAtualMillis
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.Pedido
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento
import br.com.grafica.calculadora.dominio.repositorio.ClienteRepositorio
import br.com.grafica.calculadora.dominio.repositorio.PedidoRepositorio
import br.com.grafica.calculadora.dominio.sincronizacao.SincronizadorAtelie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PedidoRepositorioImpl(
    private val pedidoDao: PedidoDao,
    private val clienteRepositorio: ClienteRepositorio,
    private val sincronizador: SincronizadorAtelie
) : PedidoRepositorio {

    override fun observarTodosPedidos(): Flow<List<Pedido>> =
        pedidoDao.observarTodos().map { lista -> lista.map { it.paraDominio() } }

    override suspend fun salvarPedidoComCliente(
        clienteIdSelecionado: Long?,
        nomeCliente: String,
        documentoCliente: String,
        telefoneCliente: String,
        pedido: Pedido
    ): Result<Long> = runCatching {
        val clienteIdFinal = clienteRepositorio.salvarOuAtualizarCliente(
            clienteIdSelecionado = clienteIdSelecionado,
            nome = nomeCliente,
            documento = documentoCliente,
            telefone = telefoneCliente
        )

        val base = pedido.copy(
            clienteId = clienteIdFinal,
            nomeCliente = nomeCliente.trim(),
            documentoCliente = documentoCliente.trim(),
            telefoneCliente = telefoneCliente.trim()
        ).paraEntidade()

        val agora = tempoAtualMillis()
        val idSalvo = if (base.id > 0L) {
            val existente = pedidoDao.buscarPorId(base.id)
            val entidade = base.copy(
                uuid = existente?.uuid?.takeIf { it.isNotBlank() } ?: gerarUuid(),
                criadoEm = existente?.criadoEm ?: base.criadoEm,
                atualizadoEm = agora,
                deletado = false,
                pendenteSync = true
            )
            pedidoDao.atualizar(entidade)
            entidade.id
        } else {
            val entidade = base.copy(
                uuid = gerarUuid(),
                criadoEm = if (base.criadoEm > 0L) base.criadoEm else agora,
                atualizadoEm = agora,
                deletado = false,
                pendenteSync = true
            )
            pedidoDao.inserir(entidade)
        }
        sincronizador.notificarAlteracaoLocal()
        idSalvo
    }

    override suspend fun atualizarPedido(pedido: Pedido) {
        if (pedido.nomeCliente.isNotBlank()) {
            clienteRepositorio.salvarOuAtualizarCliente(
                clienteIdSelecionado = pedido.clienteId,
                nome = pedido.nomeCliente,
                documento = pedido.documentoCliente,
                telefone = pedido.telefoneCliente
            )
        }
        val base = pedido.paraEntidade()
        val existente = if (base.id > 0L) pedidoDao.buscarPorId(base.id) else null
        val agora = tempoAtualMillis()
        pedidoDao.atualizar(
            base.copy(
                uuid = existente?.uuid?.takeIf { it.isNotBlank() } ?: gerarUuid(),
                criadoEm = existente?.criadoEm ?: base.criadoEm,
                atualizadoEm = agora,
                deletado = false,
                pendenteSync = true
            )
        )
        sincronizador.notificarAlteracaoLocal()
    }

    override suspend fun atualizarEtapaPedido(pedidoId: Long, novaEtapa: EtapaPipeline) {
        pedidoDao.atualizarEtapa(pedidoId, novaEtapa, tempoAtualMillis())
        sincronizador.notificarAlteracaoLocal()
    }

    override suspend fun avancarEtapaPedido(pedido: Pedido): Boolean {
        val proxima = pedido.etapaPipeline.proximaEtapa() ?: return false
        pedidoDao.atualizarEtapa(pedido.id, proxima, tempoAtualMillis())
        sincronizador.notificarAlteracaoLocal()
        return true
    }

    override suspend fun atualizarStatusPagamento(pedidoId: Long, novoStatus: StatusPagamento) {
        pedidoDao.atualizarStatusPagamento(pedidoId, novoStatus, tempoAtualMillis())
        sincronizador.notificarAlteracaoLocal()
    }

    override suspend fun excluirPedido(pedido: Pedido) {
        pedidoDao.marcarDeletado(pedido.id, tempoAtualMillis())
        sincronizador.notificarAlteracaoLocal()
    }
}
