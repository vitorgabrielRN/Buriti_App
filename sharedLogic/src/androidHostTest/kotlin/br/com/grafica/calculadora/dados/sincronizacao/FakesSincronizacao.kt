package br.com.grafica.calculadora.dados.sincronizacao

import br.com.grafica.calculadora.dados.local.dao.ClienteDao
import br.com.grafica.calculadora.dados.local.dao.FaixaPrecoDao
import br.com.grafica.calculadora.dados.local.dao.FornecedorDao
import br.com.grafica.calculadora.dados.local.dao.OfertaFornecedorDao
import br.com.grafica.calculadora.dados.local.dao.PedidoDao
import br.com.grafica.calculadora.dados.local.dao.ProdutoDao
import br.com.grafica.calculadora.dados.local.dao.TaxaAdicionalDao
import br.com.grafica.calculadora.dados.local.dao.UsuarioDao
import br.com.grafica.calculadora.dados.local.entidade.ClienteEntidade
import br.com.grafica.calculadora.dados.local.entidade.FaixaPrecoEntidade
import br.com.grafica.calculadora.dados.local.entidade.FornecedorEntidade
import br.com.grafica.calculadora.dados.local.entidade.OfertaFornecedorEntidade
import br.com.grafica.calculadora.dados.local.entidade.PedidoEntidade
import br.com.grafica.calculadora.dados.local.entidade.ProdutoEntidade
import br.com.grafica.calculadora.dados.local.entidade.TaxaAdicionalEntidade
import br.com.grafica.calculadora.dados.local.entidade.UsuarioEntidade
import br.com.grafica.calculadora.dados.remoto.AgendadorSincronizacao
import br.com.grafica.calculadora.dados.remoto.ColecaoRemota
import br.com.grafica.calculadora.dados.remoto.FonteRemotaSync
import br.com.grafica.calculadora.dados.remoto.IdentificadorDispositivo
import br.com.grafica.calculadora.dados.remoto.RegistroRemoto
import br.com.grafica.calculadora.dados.repositorio.ProdutoRepositorioImpl
import br.com.grafica.calculadora.dados.repositorio.TaxaRepositorioImpl
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class IdentificadorDispositivoFake(private val id: String) : IdentificadorDispositivo {
    override fun obterId(): String = id
}

class AgendadorSincronizacaoFake : AgendadorSincronizacao {
    var agendamentos: Int = 0
        private set

    override fun agendarSincronizacaoBackground() {
        agendamentos++
    }
}

class FonteRemotaSyncFake(
    var disponivel: Boolean = true
) : FonteRemotaSync {
    private val armazenamento = linkedMapOf<Triple<String, ColecaoRemota, String>, RegistroRemoto>()
    val enviosPorDispositivo = mutableMapOf<String, Int>()
    var totalEnvios: Int = 0
        private set

    override fun estaDisponivel(): Boolean = disponivel

    override suspend fun enviarLote(atelieId: String, registros: List<RegistroRemoto>) {
        registros.forEach { registro ->
            armazenamento[Triple(atelieId, registro.colecao, registro.uuid)] = registro
            val atual = enviosPorDispositivo[registro.dispositivoOrigemId] ?: 0
            enviosPorDispositivo[registro.dispositivoOrigemId] = atual + 1
            totalEnvios++
        }
    }

    override suspend fun buscarColecao(atelieId: String, colecao: ColecaoRemota): List<RegistroRemoto> =
        armazenamento.entries
            .filter { it.key.first == atelieId && it.key.second == colecao }
            .map { it.value }

    override fun observarColecao(atelieId: String, colecao: ColecaoRemota): Flow<List<RegistroRemoto>> =
        MutableStateFlow(
            armazenamento.entries
                .filter { it.key.first == atelieId && it.key.second == colecao }
                .map { it.value }
        )

    fun resetarContadoresEnvio() {
        enviosPorDispositivo.clear()
        totalEnvios = 0
    }
}

class UsuarioDaoFake : UsuarioDao {
    private var proximoId = 1L
    private val itens = MutableStateFlow<List<UsuarioEntidade>>(emptyList())

    override fun observarUsuarioLogado(): Flow<UsuarioEntidade?> =
        itens.map { lista -> lista.firstOrNull { it.logado && !it.deletado } }

    override suspend fun obterUsuarioLogado(): UsuarioEntidade? =
        itens.value.firstOrNull { it.logado && !it.deletado }

    override suspend fun buscarPorEmail(email: String): UsuarioEntidade? =
        itens.value.firstOrNull { it.email.equals(email, ignoreCase = true) && !it.deletado }

    override suspend fun inserir(usuario: UsuarioEntidade): Long {
        val id = if (usuario.id == 0L) proximoId++ else usuario.id
        val salvo = usuario.copy(id = id)
        itens.value = itens.value.filterNot { it.id == id } + salvo
        return id
    }

    override suspend fun atualizar(usuario: UsuarioEntidade) {
        itens.value = itens.value.map { if (it.id == usuario.id) usuario else it }
    }

    override suspend fun deslogarTodos() {
        itens.value = itens.value.map { it.copy(logado = false) }
    }

    override suspend fun definirLogado(usuarioId: Long) {
        itens.value = itens.value.map {
            if (it.id == usuarioId && !it.deletado) it.copy(logado = true) else it
        }
    }

    override suspend fun buscarPrimeiroAtivo(): UsuarioEntidade? =
        itens.value.filter { !it.deletado }.sortedWith(compareByDescending<UsuarioEntidade> { it.logado }.thenBy { it.id }).firstOrNull()

    override suspend fun buscarPorId(id: Long): UsuarioEntidade? =
        itens.value.firstOrNull { it.id == id }

    override suspend fun buscarPorUuid(uuid: String): UsuarioEntidade? =
        itens.value.firstOrNull { it.uuid == uuid }

    override suspend fun listarPendentesSync(): List<UsuarioEntidade> =
        itens.value.filter { it.pendenteSync }

    override suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long) {
        itens.value = itens.value.map {
            if (it.id == id && it.atualizadoEm == atualizadoEmEsperado) it.copy(pendenteSync = false) else it
        }
    }

    override suspend fun marcarDeletado(id: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.id == id) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }
}

class ClienteDaoFake : ClienteDao {
    private var proximoId = 1L
    private val itens = MutableStateFlow<List<ClienteEntidade>>(emptyList())

    fun listarTodosBruto(): List<ClienteEntidade> = itens.value

    override suspend fun buscarPorNomeOuDocumento(consulta: String): List<ClienteEntidade> =
        itens.value.filter {
            !it.deletado && (it.nome.contains(consulta, ignoreCase = true) || it.documento.contains(consulta, ignoreCase = true))
        }.sortedBy { it.nome }.take(10)

    override fun observarTodos(): Flow<List<ClienteEntidade>> =
        itens.map { lista -> lista.filter { !it.deletado }.sortedBy { it.nome } }

    override suspend fun encontrarPorNomeEDocumento(nome: String, documento: String): ClienteEntidade? =
        itens.value.firstOrNull { !it.deletado && it.nome.equals(nome, ignoreCase = true) && it.documento == documento }

    override suspend fun encontrarPorNomeExato(nome: String): ClienteEntidade? =
        itens.value.firstOrNull { !it.deletado && it.nome.equals(nome, ignoreCase = true) }

    override suspend fun inserir(cliente: ClienteEntidade): Long {
        val id = if (cliente.id == 0L) proximoId++ else cliente.id
        val salvo = cliente.copy(id = id)
        itens.value = itens.value.filterNot { it.id == id } + salvo
        return id
    }

    override suspend fun atualizar(cliente: ClienteEntidade) {
        itens.value = itens.value.map { if (it.id == cliente.id) cliente else it }
    }

    override suspend fun excluir(cliente: ClienteEntidade) {
        itens.value = itens.value.filterNot { it.id == cliente.id }
    }

    override suspend fun buscarPorId(id: Long): ClienteEntidade? =
        itens.value.firstOrNull { it.id == id }

    override suspend fun buscarPorUuid(uuid: String): ClienteEntidade? =
        itens.value.firstOrNull { it.uuid == uuid }

    override suspend fun listarPendentesSync(): List<ClienteEntidade> =
        itens.value.filter { it.pendenteSync }

    override suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long) {
        itens.value = itens.value.map {
            if (it.id == id && it.atualizadoEm == atualizadoEmEsperado) it.copy(pendenteSync = false) else it
        }
    }

    override suspend fun marcarDeletado(id: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.id == id) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }
}

class ProdutoDaoFake : ProdutoDao {
    private var proximoId = 1L
    private val itens = MutableStateFlow<List<ProdutoEntidade>>(emptyList())

    override fun observarTodos(): Flow<List<ProdutoEntidade>> =
        itens.map { lista -> lista.filter { !it.deletado }.sortedBy { it.nome } }

    override suspend fun contar(): Int = itens.value.count { !it.deletado }

    override suspend fun inserir(produto: ProdutoEntidade): Long {
        val id = if (produto.id == 0L) proximoId++ else produto.id
        val salvo = produto.copy(id = id)
        itens.value = itens.value.filterNot { it.id == id } + salvo
        return id
    }

    override suspend fun atualizar(produto: ProdutoEntidade) {
        itens.value = itens.value.map { if (it.id == produto.id) produto else it }
    }

    override suspend fun excluir(produto: ProdutoEntidade) {
        itens.value = itens.value.filterNot { it.id == produto.id }
    }

    override suspend fun buscarPorId(id: Long): ProdutoEntidade? =
        itens.value.firstOrNull { it.id == id }

    override suspend fun buscarPorUuid(uuid: String): ProdutoEntidade? =
        itens.value.firstOrNull { it.uuid == uuid }

    override suspend fun listarPendentesSync(): List<ProdutoEntidade> =
        itens.value.filter { it.pendenteSync }

    override suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long) {
        itens.value = itens.value.map {
            if (it.id == id && it.atualizadoEm == atualizadoEmEsperado) it.copy(pendenteSync = false) else it
        }
    }

    override suspend fun marcarDeletado(id: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.id == id) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }
}

class FornecedorDaoFake : FornecedorDao {
    private var proximoId = 1L
    private val itens = MutableStateFlow<List<FornecedorEntidade>>(emptyList())

    override fun observarTodos(): Flow<List<FornecedorEntidade>> =
        itens.map { lista -> lista.filter { !it.deletado }.sortedBy { it.id } }

    override suspend fun contar(): Int = itens.value.count { !it.deletado }

    override suspend fun inserir(fornecedor: FornecedorEntidade): Long {
        val id = if (fornecedor.id == 0L) proximoId++ else fornecedor.id
        val salvo = fornecedor.copy(id = id)
        itens.value = itens.value.filterNot { it.id == id } + salvo
        return id
    }

    override suspend fun atualizar(fornecedor: FornecedorEntidade) {
        itens.value = itens.value.map { if (it.id == fornecedor.id) fornecedor else it }
    }

    override suspend fun excluir(fornecedor: FornecedorEntidade) {
        itens.value = itens.value.filterNot { it.id == fornecedor.id }
    }

    override suspend fun buscarPorId(id: Long): FornecedorEntidade? =
        itens.value.firstOrNull { it.id == id }

    override suspend fun buscarPorUuid(uuid: String): FornecedorEntidade? =
        itens.value.firstOrNull { it.uuid == uuid }

    override suspend fun listarPendentesSync(): List<FornecedorEntidade> =
        itens.value.filter { it.pendenteSync }

    override suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long) {
        itens.value = itens.value.map {
            if (it.id == id && it.atualizadoEm == atualizadoEmEsperado) it.copy(pendenteSync = false) else it
        }
    }

    override suspend fun marcarDeletado(id: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.id == id) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }
}

class OfertaFornecedorDaoFake : OfertaFornecedorDao {
    private var proximoId = 1L
    private val itens = MutableStateFlow<List<OfertaFornecedorEntidade>>(emptyList())

    override fun observarTodas(): Flow<List<OfertaFornecedorEntidade>> =
        itens.map { lista -> lista.filter { !it.deletado }.sortedWith(compareBy({ it.produtoId }, { it.fornecedorId })) }

    override suspend fun inserir(oferta: OfertaFornecedorEntidade): Long {
        val id = if (oferta.id == 0L) proximoId++ else oferta.id
        val salvo = oferta.copy(id = id)
        itens.value = itens.value.filterNot { it.id == id } + salvo
        return id
    }

    override suspend fun atualizar(oferta: OfertaFornecedorEntidade) {
        itens.value = itens.value.map { if (it.id == oferta.id) oferta else it }
    }

    override suspend fun excluir(oferta: OfertaFornecedorEntidade) {
        itens.value = itens.value.filterNot { it.id == oferta.id }
    }

    override suspend fun buscarPorId(id: Long): OfertaFornecedorEntidade? =
        itens.value.firstOrNull { it.id == id }

    override suspend fun buscarPorUuid(uuid: String): OfertaFornecedorEntidade? =
        itens.value.firstOrNull { it.uuid == uuid }

    override suspend fun listarPendentesSync(): List<OfertaFornecedorEntidade> =
        itens.value.filter { it.pendenteSync }

    override suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long) {
        itens.value = itens.value.map {
            if (it.id == id && it.atualizadoEm == atualizadoEmEsperado) it.copy(pendenteSync = false) else it
        }
    }

    override suspend fun marcarDeletado(id: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.id == id) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }

    override suspend fun listarPorProdutoId(produtoId: Long): List<OfertaFornecedorEntidade> =
        itens.value.filter { it.produtoId == produtoId && !it.deletado }

    override suspend fun listarPorFornecedorId(fornecedorId: Long): List<OfertaFornecedorEntidade> =
        itens.value.filter { it.fornecedorId == fornecedorId && !it.deletado }

    override suspend fun marcarDeletadasPorProdutoId(produtoId: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.produtoId == produtoId && !it.deletado) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }

    override suspend fun marcarDeletadasPorFornecedorId(fornecedorId: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.fornecedorId == fornecedorId && !it.deletado) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }
}

class FaixaPrecoDaoFake : FaixaPrecoDao {
    private var proximoId = 1L
    private val itens = MutableStateFlow<List<FaixaPrecoEntidade>>(emptyList())

    override fun observarTodas(): Flow<List<FaixaPrecoEntidade>> =
        itens.map { lista -> lista.filter { !it.deletado }.sortedWith(compareBy({ it.produtoId }, { it.quantidadeMinima })) }

    override suspend fun inserir(faixa: FaixaPrecoEntidade): Long {
        val id = if (faixa.id == 0L) proximoId++ else faixa.id
        val salvo = faixa.copy(id = id)
        itens.value = itens.value.filterNot { it.id == id } + salvo
        return id
    }

    override suspend fun inserirVarias(faixas: List<FaixaPrecoEntidade>) {
        faixas.forEach { inserir(it) }
    }

    override suspend fun atualizar(faixa: FaixaPrecoEntidade) {
        itens.value = itens.value.map { if (it.id == faixa.id) faixa else it }
    }

    override suspend fun excluir(faixa: FaixaPrecoEntidade) {
        itens.value = itens.value.filterNot { it.id == faixa.id }
    }

    override suspend fun buscarPorId(id: Long): FaixaPrecoEntidade? =
        itens.value.firstOrNull { it.id == id }

    override suspend fun buscarPorUuid(uuid: String): FaixaPrecoEntidade? =
        itens.value.firstOrNull { it.uuid == uuid }

    override suspend fun listarPendentesSync(): List<FaixaPrecoEntidade> =
        itens.value.filter { it.pendenteSync }

    override suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long) {
        itens.value = itens.value.map {
            if (it.id == id && it.atualizadoEm == atualizadoEmEsperado) it.copy(pendenteSync = false) else it
        }
    }

    override suspend fun marcarDeletado(id: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.id == id) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }

    override suspend fun marcarDeletadasPorProdutoId(produtoId: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.produtoId == produtoId && !it.deletado) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }

    override suspend fun marcarDeletadasPorOfertaId(ofertaId: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.ofertaFornecedorId == ofertaId && !it.deletado) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }
}

class TaxaAdicionalDaoFake : TaxaAdicionalDao {
    private var proximoId = 1L
    private val itens = MutableStateFlow<List<TaxaAdicionalEntidade>>(emptyList())

    override fun observarTodas(): Flow<List<TaxaAdicionalEntidade>> =
        itens.map { lista -> lista.filter { !it.deletado }.sortedBy { it.id } }

    override suspend fun contar(): Int = itens.value.count { !it.deletado }

    override suspend fun inserir(taxa: TaxaAdicionalEntidade): Long {
        val id = if (taxa.id == 0L) proximoId++ else taxa.id
        val salvo = taxa.copy(id = id)
        itens.value = itens.value.filterNot { it.id == id } + salvo
        return id
    }

    override suspend fun inserirVarias(taxas: List<TaxaAdicionalEntidade>) {
        taxas.forEach { inserir(it) }
    }

    override suspend fun atualizar(taxa: TaxaAdicionalEntidade) {
        itens.value = itens.value.map { if (it.id == taxa.id) taxa else it }
    }

    override suspend fun excluir(taxa: TaxaAdicionalEntidade) {
        itens.value = itens.value.filterNot { it.id == taxa.id }
    }

    override suspend fun buscarPorId(id: Long): TaxaAdicionalEntidade? =
        itens.value.firstOrNull { it.id == id }

    override suspend fun buscarPorUuid(uuid: String): TaxaAdicionalEntidade? =
        itens.value.firstOrNull { it.uuid == uuid }

    override suspend fun listarPendentesSync(): List<TaxaAdicionalEntidade> =
        itens.value.filter { it.pendenteSync }

    override suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long) {
        itens.value = itens.value.map {
            if (it.id == id && it.atualizadoEm == atualizadoEmEsperado) it.copy(pendenteSync = false) else it
        }
    }

    override suspend fun marcarDeletado(id: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.id == id) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }
}

class PedidoDaoFake : PedidoDao {
    private var proximoId = 1L
    private val itens = MutableStateFlow<List<PedidoEntidade>>(emptyList())

    fun listarTodosBruto(): List<PedidoEntidade> = itens.value

    override fun observarTodos(): Flow<List<PedidoEntidade>> =
        itens.map { lista -> lista.filter { !it.deletado }.sortedByDescending { it.id } }

    override suspend fun contar(): Int = itens.value.count { !it.deletado }

    override suspend fun inserir(pedido: PedidoEntidade): Long {
        val id = if (pedido.id == 0L) proximoId++ else pedido.id
        val salvo = pedido.copy(id = id)
        itens.value = itens.value.filterNot { it.id == id } + salvo
        return id
    }

    override suspend fun inserirVarios(pedidos: List<PedidoEntidade>) {
        pedidos.forEach { inserir(it) }
    }

    override suspend fun atualizar(pedido: PedidoEntidade) {
        itens.value = itens.value.map { if (it.id == pedido.id) pedido else it }
    }

    override suspend fun atualizarEtapa(pedidoId: Long, etapa: EtapaPipeline, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.id == pedidoId) it.copy(etapaPipeline = etapa, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }

    override suspend fun atualizarStatusPagamento(pedidoId: Long, statusPagamento: StatusPagamento, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.id == pedidoId) it.copy(statusPagamento = statusPagamento, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }

    override suspend fun excluir(pedido: PedidoEntidade) {
        itens.value = itens.value.filterNot { it.id == pedido.id }
    }

    override suspend fun buscarPorId(id: Long): PedidoEntidade? =
        itens.value.firstOrNull { it.id == id }

    override suspend fun buscarPorUuid(uuid: String): PedidoEntidade? =
        itens.value.firstOrNull { it.uuid == uuid }

    override suspend fun listarPendentesSync(): List<PedidoEntidade> =
        itens.value.filter { it.pendenteSync }

    override suspend fun marcarSincronizado(id: Long, atualizadoEmEsperado: Long) {
        itens.value = itens.value.map {
            if (it.id == id && it.atualizadoEm == atualizadoEmEsperado) it.copy(pendenteSync = false) else it
        }
    }

    override suspend fun marcarDeletado(id: Long, atualizadoEm: Long) {
        itens.value = itens.value.map {
            if (it.id == id) it.copy(deletado = true, atualizadoEm = atualizadoEm, pendenteSync = true) else it
        }
    }
}

class DispositivoTeste(
    val idDispositivo: String,
    val fonteRemota: FonteRemotaSyncFake
) {
    val usuarioDao = UsuarioDaoFake()
    val clienteDao = ClienteDaoFake()
    val produtoDao = ProdutoDaoFake()
    val fornecedorDao = FornecedorDaoFake()
    val ofertaFornecedorDao = OfertaFornecedorDaoFake()
    val faixaPrecoDao = FaixaPrecoDaoFake()
    val taxaAdicionalDao = TaxaAdicionalDaoFake()
    val pedidoDao = PedidoDaoFake()

    val identificadorDispositivo = IdentificadorDispositivoFake(idDispositivo)
    val agendador = AgendadorSincronizacaoFake()

    val sincronizador = SincronizadorAtelieImpl(
        usuarioDao = usuarioDao,
        clienteDao = clienteDao,
        produtoDao = produtoDao,
        fornecedorDao = fornecedorDao,
        ofertaFornecedorDao = ofertaFornecedorDao,
        faixaPrecoDao = faixaPrecoDao,
        taxaAdicionalDao = taxaAdicionalDao,
        pedidoDao = pedidoDao,
        fonteRemotaSync = fonteRemota,
        identificadorDispositivo = identificadorDispositivo,
        agendadorSincronizacao = agendador,
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    )

    val taxaRepositorio = TaxaRepositorioImpl(
        taxaAdicionalDao = taxaAdicionalDao,
        sincronizador = sincronizador
    )

    val produtoRepositorio = ProdutoRepositorioImpl(
        produtoDao = produtoDao,
        faixaPrecoDao = faixaPrecoDao,
        ofertaFornecedorDao = ofertaFornecedorDao,
        sincronizador = sincronizador
    )
}
