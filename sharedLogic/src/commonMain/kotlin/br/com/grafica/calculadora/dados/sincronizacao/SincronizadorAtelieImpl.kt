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
import br.com.grafica.calculadora.dados.local.gerarUuid
import br.com.grafica.calculadora.dados.local.tempoAtualMillis
import br.com.grafica.calculadora.dados.remoto.AgendadorSincronizacao
import br.com.grafica.calculadora.dados.remoto.ClienteRemoto
import br.com.grafica.calculadora.dados.remoto.ColecaoRemota
import br.com.grafica.calculadora.dados.remoto.ConfiguracaoAtelieRemota
import br.com.grafica.calculadora.dados.remoto.FaixaPrecoRemota
import br.com.grafica.calculadora.dados.remoto.FonteRemotaSync
import br.com.grafica.calculadora.dados.remoto.FornecedorRemoto
import br.com.grafica.calculadora.dados.remoto.IdentificadorDispositivo
import br.com.grafica.calculadora.dados.remoto.OfertaFornecedorRemota
import br.com.grafica.calculadora.dados.remoto.PedidoRemoto
import br.com.grafica.calculadora.dados.remoto.ProdutoRemoto
import br.com.grafica.calculadora.dados.remoto.RegistroRemoto
import br.com.grafica.calculadora.dados.remoto.TaxaAdicionalRemota
import br.com.grafica.calculadora.dominio.sincronizacao.EstadoSincronizacao
import br.com.grafica.calculadora.dominio.sincronizacao.SincronizadorAtelie
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SincronizadorAtelieImpl(
    private val usuarioDao: UsuarioDao,
    private val clienteDao: ClienteDao,
    private val produtoDao: ProdutoDao,
    private val fornecedorDao: FornecedorDao,
    private val ofertaFornecedorDao: OfertaFornecedorDao,
    private val faixaPrecoDao: FaixaPrecoDao,
    private val taxaAdicionalDao: TaxaAdicionalDao,
    private val pedidoDao: PedidoDao,
    private val fonteRemotaSync: FonteRemotaSync,
    private val identificadorDispositivo: IdentificadorDispositivo,
    private val agendadorSincronizacao: AgendadorSincronizacao,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val atelieId: String = ATELIE_ID_PADRAO
) : SincronizadorAtelie {

    companion object {
        const val ATELIE_ID_PADRAO = "buriti_principal"
    }

    private val mutex = Mutex()
    private val _estadoSincronizacao = MutableStateFlow<EstadoSincronizacao>(EstadoSincronizacao.Ocioso)
    override val estadoSincronizacao: StateFlow<EstadoSincronizacao> = _estadoSincronizacao.asStateFlow()

    private val jobsObservacao = mutableListOf<Job>()
    private var jobDebounce: Job? = null
    private val bufferOrfaos = linkedMapOf<String, RegistroRemoto>()

    override fun iniciarObservacaoTempoReal() {
        if (!fonteRemotaSync.estaDisponivel()) {
            scope.launch {
                _estadoSincronizacao.value = EstadoSincronizacao.Offline(contarPendencias())
            }
            return
        }
        if (jobsObservacao.isNotEmpty()) return

        ColecaoRemota.entries.forEach { colecao ->
            val job = scope.launch {
                fonteRemotaSync.observarColecao(atelieId, colecao)
                    .catch { erro ->
                        _estadoSincronizacao.value = EstadoSincronizacao.Erro(
                            mensagem = erro.message ?: "Erro ao observar $colecao",
                            pendencias = contarPendencias()
                        )
                    }
                    .collect { registros ->
                        aplicarRegistrosRemotos(registros)
                        _estadoSincronizacao.value = EstadoSincronizacao.Sincronizado(tempoAtualMillis())
                    }
            }
            jobsObservacao.add(job)
        }
    }

    override fun pararObservacaoTempoReal() {
        jobsObservacao.forEach { it.cancel() }
        jobsObservacao.clear()
    }

    override suspend fun sincronizarAgora(): Result<Unit> = mutex.withLock {
        if (!fonteRemotaSync.estaDisponivel()) {
            _estadoSincronizacao.value = EstadoSincronizacao.Offline(contarPendencias())
            return@withLock Result.success(Unit)
        }

        _estadoSincronizacao.value = EstadoSincronizacao.Sincronizando
        return@withLock try {
            enviarPendencias()

            val todosRemotos = mutableListOf<RegistroRemoto>()
            for (colecao in ColecaoRemota.entries) {
                todosRemotos += fonteRemotaSync.buscarColecao(atelieId, colecao)
            }
            aplicarRegistrosRemotosInterno(todosRemotos)

            _estadoSincronizacao.value = EstadoSincronizacao.Sincronizado(tempoAtualMillis())
            Result.success(Unit)
        } catch (erro: Throwable) {
            _estadoSincronizacao.value = EstadoSincronizacao.Erro(
                mensagem = erro.message ?: "Erro ao sincronizar",
                pendencias = contarPendencias()
            )
            Result.failure(erro)
        }
    }

    override fun notificarAlteracaoLocal() {
        agendadorSincronizacao.agendarSincronizacaoBackground()
        jobDebounce?.cancel()
        jobDebounce = scope.launch {
            delay(400)
            sincronizarAgora()
        }
    }

    suspend fun aplicarRegistrosRemotos(registros: List<RegistroRemoto>) {
        mutex.withLock {
            aplicarRegistrosRemotosInterno(registros)
        }
    }

    private suspend fun contarPendencias(): Int {
        return usuarioDao.listarPendentesSync().size +
            taxaAdicionalDao.listarPendentesSync().size +
            clienteDao.listarPendentesSync().size +
            fornecedorDao.listarPendentesSync().size +
            produtoDao.listarPendentesSync().size +
            ofertaFornecedorDao.listarPendentesSync().size +
            faixaPrecoDao.listarPendentesSync().size +
            pedidoDao.listarPendentesSync().size
    }

    private suspend fun enviarPendencias() {
        val dispositivoId = identificadorDispositivo.obterId()
        val registros = mutableListOf<RegistroRemoto>()
        val marcacoes = mutableListOf<suspend () -> Unit>()

        val usuario = usuarioDao.obterUsuarioLogado() ?: usuarioDao.buscarPrimeiroAtivo()
        if (usuario != null && usuario.pendenteSync) {
            val idUsuario = usuario.id
            val atualizadoEmUsuario = usuario.atualizadoEm
            registros += ConfiguracaoAtelieRemota(
                uuid = "atelie",
                nome = usuario.nome,
                mesVigente = usuario.mesVigente,
                metaMensal = usuario.metaMensal,
                modoEstudioAtivo = usuario.modoEstudioAtivo,
                atualizadoEm = atualizadoEmUsuario,
                deletado = false,
                dispositivoOrigemId = dispositivoId
            )
            marcacoes += { usuarioDao.marcarSincronizado(idUsuario, atualizadoEmUsuario) }
        }

        taxaAdicionalDao.listarPendentesSync().forEach { taxa ->
            val uuid = taxa.uuid.ifBlank { gerarUuid() }
            registros += TaxaAdicionalRemota(
                uuid = uuid,
                tipoTaxa = taxa.tipoTaxa,
                nome = taxa.nome,
                valor = taxa.valor,
                emPercentual = taxa.emPercentual,
                prazoLimiteDias = taxa.prazoLimiteDias,
                aplicarAposHora = taxa.aplicarAposHora,
                descricao = taxa.descricao,
                atualizadoEm = taxa.atualizadoEm,
                deletado = taxa.deletado,
                dispositivoOrigemId = dispositivoId
            )
            marcacoes += { taxaAdicionalDao.marcarSincronizado(taxa.id, taxa.atualizadoEm) }
        }

        clienteDao.listarPendentesSync().forEach { cliente ->
            val uuid = cliente.uuid.ifBlank { gerarUuid() }
            registros += ClienteRemoto(
                uuid = uuid,
                nome = cliente.nome,
                documento = cliente.documento,
                telefone = cliente.telefone,
                criadoEm = cliente.criadoEm,
                atualizadoEm = cliente.atualizadoEm,
                deletado = cliente.deletado,
                dispositivoOrigemId = dispositivoId
            )
            marcacoes += { clienteDao.marcarSincronizado(cliente.id, cliente.atualizadoEm) }
        }

        fornecedorDao.listarPendentesSync().forEach { fornecedor ->
            val uuid = fornecedor.uuid.ifBlank { gerarUuid() }
            registros += FornecedorRemoto(
                uuid = uuid,
                nome = fornecedor.nome,
                contatoOuObservacoes = fornecedor.contatoOuObservacoes,
                diasProducaoPadrao = fornecedor.diasProducaoPadrao,
                atualizadoEm = fornecedor.atualizadoEm,
                deletado = fornecedor.deletado,
                dispositivoOrigemId = dispositivoId
            )
            marcacoes += { fornecedorDao.marcarSincronizado(fornecedor.id, fornecedor.atualizadoEm) }
        }

        produtoDao.listarPendentesSync().forEach { produto ->
            val uuid = produto.uuid.ifBlank { gerarUuid() }
            registros += ProdutoRemoto(
                uuid = uuid,
                nome = produto.nome,
                materialOuPapel = produto.materialOuPapel,
                gramatura = produto.gramatura,
                formatoOuTamanho = produto.formatoOuTamanho,
                acabamentoPadrao = produto.acabamentoPadrao,
                opcoesFaces = produto.opcoesFaces,
                modoPrecificacao = produto.modoPrecificacao,
                aceitaProducaoPropria = produto.aceitaProducaoPropria,
                precoBasePropria = produto.precoBasePropria,
                quantidadeBasePropria = produto.quantidadeBasePropria,
                quantidadeMinimaPropria = produto.quantidadeMinimaPropria,
                diasProducaoPropria = produto.diasProducaoPropria,
                acabamentoPropria = produto.acabamentoPropria,
                observacoesPropria = produto.observacoesPropria,
                atualizadoEm = produto.atualizadoEm,
                deletado = produto.deletado,
                dispositivoOrigemId = dispositivoId
            )
            marcacoes += { produtoDao.marcarSincronizado(produto.id, produto.atualizadoEm) }
        }

        ofertaFornecedorDao.listarPendentesSync().forEach { oferta ->
            val produtoUuid = produtoDao.buscarPorId(oferta.produtoId)?.uuid?.takeIf { it.isNotBlank() }
            val fornecedorUuid = fornecedorDao.buscarPorId(oferta.fornecedorId)?.uuid?.takeIf { it.isNotBlank() }
            if (produtoUuid != null && fornecedorUuid != null) {
                val uuid = oferta.uuid.ifBlank { gerarUuid() }
                registros += OfertaFornecedorRemota(
                    uuid = uuid,
                    produtoUuid = produtoUuid,
                    fornecedorUuid = fornecedorUuid,
                    nomeFornecedor = oferta.nomeFornecedor,
                    precoBase = oferta.precoBase,
                    quantidadeBase = oferta.quantidadeBase,
                    quantidadeMinima = oferta.quantidadeMinima,
                    diasProducao = oferta.diasProducao,
                    acabamento = oferta.acabamento,
                    observacaoDivergenciaMaterial = oferta.observacaoDivergenciaMaterial,
                    atualizadoEm = oferta.atualizadoEm,
                    deletado = oferta.deletado,
                    dispositivoOrigemId = dispositivoId
                )
                marcacoes += { ofertaFornecedorDao.marcarSincronizado(oferta.id, oferta.atualizadoEm) }
            }
        }

        faixaPrecoDao.listarPendentesSync().forEach { faixa ->
            val produtoUuid = produtoDao.buscarPorId(faixa.produtoId)?.uuid?.takeIf { it.isNotBlank() }
            val ofertaUuid = faixa.ofertaFornecedorId?.let { ofertaId ->
                ofertaFornecedorDao.buscarPorId(ofertaId)?.uuid?.takeIf { it.isNotBlank() }
            }
            val ofertaValida = faixa.ofertaFornecedorId == null || ofertaUuid != null
            if (produtoUuid != null && ofertaValida) {
                val uuid = faixa.uuid.ifBlank { gerarUuid() }
                registros += FaixaPrecoRemota(
                    uuid = uuid,
                    produtoUuid = produtoUuid,
                    ofertaFornecedorUuid = ofertaUuid,
                    quantidadeMinima = faixa.quantidadeMinima,
                    quantidadeMaxima = faixa.quantidadeMaxima,
                    precoUnitarioOuFaixa = faixa.precoUnitarioOuFaixa,
                    precoPorLoteFechado = faixa.precoPorLoteFechado,
                    atualizadoEm = faixa.atualizadoEm,
                    deletado = faixa.deletado,
                    dispositivoOrigemId = dispositivoId
                )
                marcacoes += { faixaPrecoDao.marcarSincronizado(faixa.id, faixa.atualizadoEm) }
            }
        }

        pedidoDao.listarPendentesSync().forEach { pedido ->
            val uuid = pedido.uuid.ifBlank { gerarUuid() }
            val clienteUuid = pedido.clienteId?.let { clienteDao.buscarPorId(it)?.uuid?.takeIf { u -> u.isNotBlank() } }
            val produtoUuid = pedido.produtoId?.let { produtoDao.buscarPorId(it)?.uuid?.takeIf { u -> u.isNotBlank() } }
            val fornecedorUuid = pedido.fornecedorId?.let { fornecedorDao.buscarPorId(it)?.uuid?.takeIf { u -> u.isNotBlank() } }

            registros += PedidoRemoto(
                uuid = uuid,
                clienteUuid = clienteUuid,
                nomeCliente = pedido.nomeCliente,
                documentoCliente = pedido.documentoCliente,
                telefoneCliente = pedido.telefoneCliente,
                produtoUuid = produtoUuid,
                nomeProduto = pedido.nomeProduto,
                especificacaoMaterial = pedido.especificacaoMaterial,
                especificacaoGramatura = pedido.especificacaoGramatura,
                especificacaoFormato = pedido.especificacaoFormato,
                especificacaoAcabamento = pedido.especificacaoAcabamento,
                especificacaoFaces = pedido.especificacaoFaces,
                modalidadeProducao = pedido.modalidadeProducao,
                fornecedorUuid = fornecedorUuid,
                nomeFornecedor = pedido.nomeFornecedor,
                observacaoDivergenciaMaterial = pedido.observacaoDivergenciaMaterial,
                modoPrecificacao = pedido.modoPrecificacao,
                quantidade = pedido.quantidade,
                larguraMetros = pedido.larguraMetros,
                alturaMetros = pedido.alturaMetros,
                descricaoFaixaAplicada = pedido.descricaoFaixaAplicada,
                precoUnitarioAplicado = pedido.precoUnitarioAplicado,
                subtotalItens = pedido.subtotalItens,
                diasPrazoProducao = pedido.diasPrazoProducao,
                dataPrazoEntrega = pedido.dataPrazoEntrega,
                metodoEntrega = pedido.metodoEntrega,
                nomeTaxaUrgenciaAplicada = pedido.nomeTaxaUrgenciaAplicada,
                valorTaxaUrgenciaAplicada = pedido.valorTaxaUrgenciaAplicada,
                valorTaxaEntregaAplicada = pedido.valorTaxaEntregaAplicada,
                valorAdicionalNoturnoAplicado = pedido.valorAdicionalNoturnoAplicado,
                valorTotalTaxas = pedido.valorTotalTaxas,
                valorTotalFinal = pedido.valorTotalFinal,
                etapaPipeline = pedido.etapaPipeline,
                statusPagamento = pedido.statusPagamento,
                criadoEm = pedido.criadoEm,
                atualizadoEm = pedido.atualizadoEm,
                deletado = pedido.deletado,
                dispositivoOrigemId = dispositivoId
            )
            marcacoes += { pedidoDao.marcarSincronizado(pedido.id, pedido.atualizadoEm) }
        }

        if (registros.isEmpty()) return

        fonteRemotaSync.enviarLote(atelieId, registros)
        marcacoes.forEach { it() }
    }

    private suspend fun aplicarRegistrosRemotosInterno(registros: List<RegistroRemoto>) {
        if (registros.isEmpty() && bufferOrfaos.isEmpty()) return

        val combinados = LinkedHashMap<String, RegistroRemoto>()
        bufferOrfaos.values.forEach { reg ->
            combinados["${reg.colecao.name}:${reg.uuid}"] = reg
        }
        registros.forEach { reg ->
            combinados["${reg.colecao.name}:${reg.uuid}"] = reg
        }
        bufferOrfaos.clear()

        val ordenados = combinados.values.sortedBy { it.colecao.ordinal }

        for (reg in ordenados) {
            when (reg) {
                is ConfiguracaoAtelieRemota -> {
                    val local = usuarioDao.obterUsuarioLogado() ?: usuarioDao.buscarPrimeiroAtivo()
                    if (local != null && local.atualizadoEm < reg.atualizadoEm) {
                        usuarioDao.atualizar(
                            local.copy(
                                nome = reg.nome,
                                mesVigente = reg.mesVigente,
                                metaMensal = reg.metaMensal,
                                modoEstudioAtivo = reg.modoEstudioAtivo,
                                atualizadoEm = reg.atualizadoEm,
                                pendenteSync = false
                            )
                        )
                    }
                }

                is TaxaAdicionalRemota -> {
                    val local = taxaAdicionalDao.buscarPorUuid(reg.uuid)
                    if (local != null && local.atualizadoEm >= reg.atualizadoEm) continue
                    taxaAdicionalDao.inserir(
                        TaxaAdicionalEntidade(
                            id = local?.id ?: 0L,
                            uuid = reg.uuid,
                            tipoTaxa = reg.tipoTaxa,
                            nome = reg.nome,
                            valor = reg.valor,
                            emPercentual = reg.emPercentual,
                            prazoLimiteDias = reg.prazoLimiteDias,
                            aplicarAposHora = reg.aplicarAposHora,
                            descricao = reg.descricao,
                            atualizadoEm = reg.atualizadoEm,
                            deletado = reg.deletado,
                            pendenteSync = false
                        )
                    )
                }

                is ClienteRemoto -> {
                    val local = clienteDao.buscarPorUuid(reg.uuid)
                    if (local != null && local.atualizadoEm >= reg.atualizadoEm) continue
                    clienteDao.inserir(
                        ClienteEntidade(
                            id = local?.id ?: 0L,
                            uuid = reg.uuid,
                            nome = reg.nome,
                            documento = reg.documento,
                            telefone = reg.telefone,
                            criadoEm = reg.criadoEm,
                            atualizadoEm = reg.atualizadoEm,
                            deletado = reg.deletado,
                            pendenteSync = false
                        )
                    )
                }

                is FornecedorRemoto -> {
                    val local = fornecedorDao.buscarPorUuid(reg.uuid)
                    if (local != null && local.atualizadoEm >= reg.atualizadoEm) continue
                    fornecedorDao.inserir(
                        FornecedorEntidade(
                            id = local?.id ?: 0L,
                            uuid = reg.uuid,
                            nome = reg.nome,
                            contatoOuObservacoes = reg.contatoOuObservacoes,
                            diasProducaoPadrao = reg.diasProducaoPadrao,
                            atualizadoEm = reg.atualizadoEm,
                            deletado = reg.deletado,
                            pendenteSync = false
                        )
                    )
                }

                is ProdutoRemoto -> {
                    val local = produtoDao.buscarPorUuid(reg.uuid)
                    if (local != null && local.atualizadoEm >= reg.atualizadoEm) continue
                    produtoDao.inserir(
                        ProdutoEntidade(
                            id = local?.id ?: 0L,
                            uuid = reg.uuid,
                            nome = reg.nome,
                            materialOuPapel = reg.materialOuPapel,
                            gramatura = reg.gramatura,
                            formatoOuTamanho = reg.formatoOuTamanho,
                            acabamentoPadrao = reg.acabamentoPadrao,
                            opcoesFaces = reg.opcoesFaces,
                            modoPrecificacao = reg.modoPrecificacao,
                            aceitaProducaoPropria = reg.aceitaProducaoPropria,
                            precoBasePropria = reg.precoBasePropria,
                            quantidadeBasePropria = reg.quantidadeBasePropria,
                            quantidadeMinimaPropria = reg.quantidadeMinimaPropria,
                            diasProducaoPropria = reg.diasProducaoPropria,
                            acabamentoPropria = reg.acabamentoPropria,
                            observacoesPropria = reg.observacoesPropria,
                            atualizadoEm = reg.atualizadoEm,
                            deletado = reg.deletado,
                            pendenteSync = false
                        )
                    )
                }

                is OfertaFornecedorRemota -> {
                    val local = ofertaFornecedorDao.buscarPorUuid(reg.uuid)
                    if (local != null && local.atualizadoEm >= reg.atualizadoEm) continue

                    val produtoLocal = produtoDao.buscarPorUuid(reg.produtoUuid)
                    val fornecedorLocal = fornecedorDao.buscarPorUuid(reg.fornecedorUuid)
                    if (produtoLocal == null || fornecedorLocal == null) {
                        if (!(reg.deletado && local == null)) {
                            bufferOrfaos[reg.uuid] = reg
                        }
                        continue
                    }

                    ofertaFornecedorDao.inserir(
                        OfertaFornecedorEntidade(
                            id = local?.id ?: 0L,
                            uuid = reg.uuid,
                            produtoId = produtoLocal.id,
                            fornecedorId = fornecedorLocal.id,
                            nomeFornecedor = reg.nomeFornecedor,
                            precoBase = reg.precoBase,
                            quantidadeBase = reg.quantidadeBase,
                            quantidadeMinima = reg.quantidadeMinima,
                            diasProducao = reg.diasProducao,
                            acabamento = reg.acabamento,
                            observacaoDivergenciaMaterial = reg.observacaoDivergenciaMaterial,
                            atualizadoEm = reg.atualizadoEm,
                            deletado = reg.deletado,
                            pendenteSync = false
                        )
                    )
                }

                is FaixaPrecoRemota -> {
                    val local = faixaPrecoDao.buscarPorUuid(reg.uuid)
                    if (local != null && local.atualizadoEm >= reg.atualizadoEm) continue

                    val produtoLocal = produtoDao.buscarPorUuid(reg.produtoUuid)
                    val ofertaLocal = reg.ofertaFornecedorUuid?.let { ofertaFornecedorDao.buscarPorUuid(it) }
                    val ofertaValida = reg.ofertaFornecedorUuid == null || ofertaLocal != null
                    if (produtoLocal == null || !ofertaValida) {
                        if (!(reg.deletado && local == null)) {
                            bufferOrfaos[reg.uuid] = reg
                        }
                        continue
                    }

                    faixaPrecoDao.inserir(
                        FaixaPrecoEntidade(
                            id = local?.id ?: 0L,
                            uuid = reg.uuid,
                            produtoId = produtoLocal.id,
                            ofertaFornecedorId = ofertaLocal?.id,
                            quantidadeMinima = reg.quantidadeMinima,
                            quantidadeMaxima = reg.quantidadeMaxima,
                            precoUnitarioOuFaixa = reg.precoUnitarioOuFaixa,
                            precoPorLoteFechado = reg.precoPorLoteFechado,
                            atualizadoEm = reg.atualizadoEm,
                            deletado = reg.deletado,
                            pendenteSync = false
                        )
                    )
                }

                is PedidoRemoto -> {
                    val local = pedidoDao.buscarPorUuid(reg.uuid)
                    if (local != null && local.atualizadoEm >= reg.atualizadoEm) continue

                    val clienteId = reg.clienteUuid?.let { clienteDao.buscarPorUuid(it)?.id }
                    val produtoId = reg.produtoUuid?.let { produtoDao.buscarPorUuid(it)?.id }
                    val fornecedorId = reg.fornecedorUuid?.let { fornecedorDao.buscarPorUuid(it)?.id }

                    pedidoDao.inserir(
                        PedidoEntidade(
                            id = local?.id ?: 0L,
                            uuid = reg.uuid,
                            clienteId = clienteId,
                            nomeCliente = reg.nomeCliente,
                            documentoCliente = reg.documentoCliente,
                            telefoneCliente = reg.telefoneCliente,
                            produtoId = produtoId,
                            nomeProduto = reg.nomeProduto,
                            especificacaoMaterial = reg.especificacaoMaterial,
                            especificacaoGramatura = reg.especificacaoGramatura,
                            especificacaoFormato = reg.especificacaoFormato,
                            especificacaoAcabamento = reg.especificacaoAcabamento,
                            especificacaoFaces = reg.especificacaoFaces,
                            modalidadeProducao = reg.modalidadeProducao,
                            fornecedorId = fornecedorId,
                            nomeFornecedor = reg.nomeFornecedor,
                            observacaoDivergenciaMaterial = reg.observacaoDivergenciaMaterial,
                            modoPrecificacao = reg.modoPrecificacao,
                            quantidade = reg.quantidade,
                            larguraMetros = reg.larguraMetros,
                            alturaMetros = reg.alturaMetros,
                            descricaoFaixaAplicada = reg.descricaoFaixaAplicada,
                            precoUnitarioAplicado = reg.precoUnitarioAplicado,
                            subtotalItens = reg.subtotalItens,
                            diasPrazoProducao = reg.diasPrazoProducao,
                            dataPrazoEntrega = reg.dataPrazoEntrega,
                            metodoEntrega = reg.metodoEntrega,
                            nomeTaxaUrgenciaAplicada = reg.nomeTaxaUrgenciaAplicada,
                            valorTaxaUrgenciaAplicada = reg.valorTaxaUrgenciaAplicada,
                            valorTaxaEntregaAplicada = reg.valorTaxaEntregaAplicada,
                            valorAdicionalNoturnoAplicado = reg.valorAdicionalNoturnoAplicado,
                            valorTotalTaxas = reg.valorTotalTaxas,
                            valorTotalFinal = reg.valorTotalFinal,
                            etapaPipeline = reg.etapaPipeline,
                            statusPagamento = reg.statusPagamento,
                            criadoEm = reg.criadoEm,
                            atualizadoEm = reg.atualizadoEm,
                            deletado = reg.deletado,
                            pendenteSync = false
                        )
                    )
                }
            }
        }
    }
}
