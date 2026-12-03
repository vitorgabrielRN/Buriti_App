package br.com.grafica.calculadora.apresentacao.telas.calculadora

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.grafica.calculadora.dominio.calculo.CalculadoraMedidasBanner
import br.com.grafica.calculadora.dominio.calculo.CalculadoraOrcamento
import br.com.grafica.calculadora.dominio.calculo.CalculadoraTaxas
import br.com.grafica.calculadora.dominio.calculo.motores.EntradaItem
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.OfertaFornecedor
import br.com.grafica.calculadora.dominio.modelo.Pedido
import br.com.grafica.calculadora.dominio.modelo.PrioridadePrazo
import br.com.grafica.calculadora.dominio.modelo.TaxaAdicional
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.dominio.repositorio.ClienteRepositorio
import br.com.grafica.calculadora.dominio.repositorio.FornecedorRepositorio
import br.com.grafica.calculadora.dominio.repositorio.MaterialRepositorio
import br.com.grafica.calculadora.dominio.repositorio.PedidoRepositorio
import br.com.grafica.calculadora.dominio.repositorio.TaxaRepositorio
import br.com.grafica.calculadora.nucleo.utilitarios.dataHojeMaisDias
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CalculadoraOrcamentoViewModel(
    private val clienteRepositorio: ClienteRepositorio,
    private val materialRepositorio: MaterialRepositorio,
    private val fornecedorRepositorio: FornecedorRepositorio,
    private val taxaRepositorio: TaxaRepositorio,
    private val pedidoRepositorio: PedidoRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow(CalculadoraEstadoUi())
    val estado: StateFlow<CalculadoraEstadoUi> = _estado.asStateFlow()

    private var jobBuscaCliente: Job? = null

    init {
        observarCatalogoETaxas()
    }

    private fun observarCatalogoETaxas() {
        viewModelScope.launch {
            combine(
                materialRepositorio.observarTodosMateriais(),
                fornecedorRepositorio.observarTodasOfertas(),
                materialRepositorio.observarTodasFaixasPreco(),
                taxaRepositorio.observarTodasTaxas()
            ) { materiais, ofertas, faixas, taxas ->
                CatalogoCarregado(materiais, ofertas, faixas, taxas)
            }.collect { catalogo ->
                _estado.update { atual ->
                    val materialAtual = atual.materialSelecionado
                        ?.let { sel -> catalogo.materiais.find { it.id == sel.id } }
                    recalcular(
                        atual.copy(
                            materiais = catalogo.materiais,
                            ofertasFornecedores = catalogo.ofertas,
                            faixasPreco = catalogo.faixas,
                            taxasAdicionais = catalogo.taxas,
                            materialSelecionado = materialAtual
                        )
                    )
                }
            }
        }
    }

    fun aoReceberEvento(evento: CalculadoraEventoUi) {
        when (evento) {
            // ---------- 1. Cliente ----------
            is CalculadoraEventoUi.AlterarNomeCliente -> {
                _estado.update { it.copy(nomeCliente = evento.nome, clienteIdSelecionado = null, mensagemErro = null) }
                buscarClientesAutocomplete(evento.nome)
            }

            is CalculadoraEventoUi.AlterarDocumentoCliente -> {
                _estado.update { it.copy(documentoCliente = evento.documento, clienteIdSelecionado = null) }
                buscarClientesAutocomplete(evento.documento)
            }

            is CalculadoraEventoUi.AlterarTelefoneCliente ->
                _estado.update { it.copy(telefoneCliente = evento.telefone) }

            is CalculadoraEventoUi.SelecionarSugestaoCliente -> _estado.update {
                it.copy(
                    clienteIdSelecionado = evento.cliente.id,
                    nomeCliente = evento.cliente.nome,
                    documentoCliente = evento.cliente.documento,
                    telefoneCliente = evento.cliente.telefone,
                    exibirSugestoesClientes = false,
                    sugestoesClientes = emptyList()
                )
            }

            CalculadoraEventoUi.FecharSugestoesClientes ->
                _estado.update { it.copy(exibirSugestoesClientes = false) }

            // ---------- 2. Tipo & Material ----------
            is CalculadoraEventoUi.SelecionarTipoMaterial -> _estado.update { atual ->
                val manterMaterial = atual.materialSelecionado?.let {
                    evento.tipo == null || it.tipo == evento.tipo
                } ?: false
                recalcular(
                    atual.copy(
                        tipoSelecionado = evento.tipo,
                        materialSelecionado = if (manterMaterial) atual.materialSelecionado else null,
                        consultaMaterial = if (manterMaterial) atual.consultaMaterial else "",
                        exibirSugestoesMateriais = !manterMaterial,
                        mensagemErro = null
                    )
                )
            }

            is CalculadoraEventoUi.AlterarBuscaMaterial -> _estado.update {
                it.copy(consultaMaterial = evento.consulta, exibirSugestoesMateriais = true, mensagemErro = null)
            }

            CalculadoraEventoUi.AlternarListaMateriais -> _estado.update {
                it.copy(exibirSugestoesMateriais = !it.exibirSugestoesMateriais)
            }

            is CalculadoraEventoUi.SelecionarMaterial -> _estado.update { atual ->
                recalcular(aplicarMaterial(atual, evento.material))
            }

            // ---------- 3. Parâmetros do item ----------
            is CalculadoraEventoUi.AlterarQuantidade -> {
                val limpa = evento.quantidade.filter { it.isDigit() }.take(7)
                _estado.update { recalcular(it.copy(quantidadeTexto = limpa)) }
            }

            is CalculadoraEventoUi.IncrementarQuantidade -> _estado.update {
                val atual = it.quantidadeTexto.toIntOrNull() ?: 0
                val nova = (atual + evento.passo).coerceAtLeast(1)
                recalcular(it.copy(quantidadeTexto = nova.toString()))
            }

            is CalculadoraEventoUi.SelecionarQuantidadeRapida ->
                _estado.update { recalcular(it.copy(quantidadeTexto = evento.quantidade.toString())) }

            is CalculadoraEventoUi.AlterarLarguraCm ->
                _estado.update { recalcular(it.copy(larguraCmTexto = evento.largura.replace(',', '.'))) }

            is CalculadoraEventoUi.AlterarAlturaCm ->
                _estado.update { recalcular(it.copy(alturaCmTexto = evento.altura.replace(',', '.'))) }

            is CalculadoraEventoUi.AlternarAproveitamentoFolha -> _estado.update { atual ->
                recalcular(
                    atual.copy(
                        usarAproveitamentoFolha = evento.ativo,
                        larguraCmTexto = if (evento.ativo && atual.larguraCmTexto == "100") "5" else atual.larguraCmTexto,
                        alturaCmTexto = if (evento.ativo && atual.alturaCmTexto == "100") "5" else atual.alturaCmTexto
                    )
                )
            }

            is CalculadoraEventoUi.AlterarPaginas -> {
                val limpa = evento.paginas.filter { it.isDigit() }.take(5)
                _estado.update { recalcular(it.copy(paginasTexto = limpa)) }
            }

            is CalculadoraEventoUi.AlterarPrecoPersonalizado ->
                _estado.update { recalcular(it.copy(precoPersonalizadoTexto = evento.preco.replace(',', '.'))) }

            is CalculadoraEventoUi.SelecionarCor ->
                _estado.update { recalcular(it.copy(corImpressao = evento.cor)) }

            is CalculadoraEventoUi.SelecionarFaces ->
                _estado.update { recalcular(it.copy(faces = evento.faces)) }

            is CalculadoraEventoUi.AlternarAcabamento -> _estado.update { atual ->
                val jaExiste = atual.acabamentosSelecionados.any { it.nome == evento.acabamento.nome }
                val novaLista = if (jaExiste) {
                    atual.acabamentosSelecionados.filterNot { it.nome == evento.acabamento.nome }
                } else {
                    atual.acabamentosSelecionados + evento.acabamento
                }
                recalcular(atual.copy(acabamentosSelecionados = novaLista))
            }

            is CalculadoraEventoUi.SelecionarRecorte ->
                _estado.update { recalcular(it.copy(recorteSelecionado = evento.recorte)) }

            // ---------- 4. Prazos / entrega / pagamento ----------
            is CalculadoraEventoUi.AlterarPrioridadePrazo -> _estado.update {
                recalcular(
                    it.copy(
                        prioridadePrazo = evento.prioridade,
                        prazoProducaoSolicitadoTexto = "",
                        dataEntregaEditadaManualmente = false
                    )
                )
            }

            is CalculadoraEventoUi.AlterarPrazoProducaoSolicitado -> {
                val limpo = evento.dias.filter { it.isDigit() }.take(3)
                _estado.update {
                    recalcular(it.copy(prazoProducaoSolicitadoTexto = limpo, dataEntregaEditadaManualmente = false))
                }
            }

            is CalculadoraEventoUi.AlterarDataEntrega -> _estado.update {
                recalcular(it.copy(dataEntregaPrevista = evento.data, dataEntregaEditadaManualmente = true))
            }

            is CalculadoraEventoUi.AlterarMetodoEntrega ->
                _estado.update { recalcular(it.copy(metodoEntrega = evento.metodo)) }

            is CalculadoraEventoUi.AlternarAdicionalNoturno ->
                _estado.update { recalcular(it.copy(aplicarAdicionalNoturno = evento.ativo)) }

            is CalculadoraEventoUi.AlterarStatusPagamento ->
                _estado.update { it.copy(statusPagamento = evento.status) }

            // ---------- 5. Comparativo ----------
            is CalculadoraEventoUi.SelecionarOpcaoComparativo -> _estado.update { atual ->
                val qtdAtual = atual.quantidadeTexto.toIntOrNull() ?: 1
                val qtdAjustada = maxOf(qtdAtual, evento.opcao.quantidadeMinima)
                recalcular(
                    atual.copy(
                        chaveOpcaoSelecionada = evento.opcao.chaveOpcao,
                        quantidadeTexto = qtdAjustada.toString(),
                        precoPersonalizadoTexto = "",
                        dataEntregaEditadaManualmente = false
                    )
                )
            }

            // ---------- Fluxo de confirmação ----------
            CalculadoraEventoUi.SolicitarConfirmacao -> solicitarConfirmacao()
            CalculadoraEventoUi.VoltarParaEdicao -> _estado.update { it.copy(exibirConfirmacao = false) }
            CalculadoraEventoUi.ConfirmarOrcamento -> salvarOrcamento()

            CalculadoraEventoUi.LimparFormulario -> limparFormulario()
            CalculadoraEventoUi.LimparMensagens ->
                _estado.update { it.copy(mensagemSucesso = null, mensagemErro = null) }

            is CalculadoraEventoUi.CarregarPedidoParaEdicao -> carregarPedido(evento.pedido)
        }
    }

    private fun aplicarMaterial(atual: CalculadoraEstadoUi, material: Material): CalculadoraEstadoUi {
        val chavePadrao = if (material.aceitaProducaoPropria) {
            "PROPRIA"
        } else {
            atual.ofertasFornecedores.firstOrNull { it.materialId == material.id }
                ?.let { "FORNECEDOR_${it.id}" } ?: "PROPRIA"
        }

        val (larguraPadrao, alturaPadrao) = when (material.tipo) {
            TipoMaterial.ADESIVO -> "5" to "5"
            TipoMaterial.METRAGEM -> "100" to "100"
            else -> "5" to "5"
        }

        val qtdPadrao = when (material.tipo) {
            TipoMaterial.ADESIVO -> "50"
            TipoMaterial.LOTE_GRAFICO -> maxOf(material.quantidadeMinima, material.quantidadeBase).toString()
            else -> material.quantidadeMinima.coerceAtLeast(1).toString()
        }

        return atual.copy(
            tipoSelecionado = material.tipo,
            materialSelecionado = material,
            consultaMaterial = material.nome,
            exibirSugestoesMateriais = false,
            chaveOpcaoSelecionada = chavePadrao,
            quantidadeTexto = qtdPadrao,
            larguraCmTexto = larguraPadrao,
            alturaCmTexto = alturaPadrao,
            usarAproveitamentoFolha = false,
            paginasTexto = "50",
            precoPersonalizadoTexto = "",
            corImpressao = CorImpressao.COLORIDO,
            faces = Faces.FRENTE,
            acabamentosSelecionados = emptyList(),
            recorteSelecionado = material.recortes.firstOrNull(),
            prazoProducaoSolicitadoTexto = "",
            dataEntregaEditadaManualmente = false,
            mensagemErro = null
        )
    }

    private fun buscarClientesAutocomplete(consulta: String) {
        jobBuscaCliente?.cancel()
        if (consulta.isBlank()) {
            _estado.update { it.copy(sugestoesClientes = emptyList(), exibirSugestoesClientes = false) }
            return
        }
        jobBuscaCliente = viewModelScope.launch {
            delay(150)
            val encontrados = clienteRepositorio.buscarClientesPorNomeOuDocumento(consulta.trim())
            _estado.update {
                it.copy(sugestoesClientes = encontrados, exibirSugestoesClientes = encontrados.isNotEmpty())
            }
        }
    }

    private fun carregarPedido(pedido: Pedido) {
        _estado.update { atual ->
            val materialEncontrado = atual.materiais.find { it.id == pedido.produtoId }
                ?: atual.materiais.find { it.nome.equals(pedido.nomeProduto, ignoreCase = true) }

            val chaveOpcao = if (pedido.modalidadeProducao == ModalidadeProducao.TERCEIRIZADA) {
                atual.ofertasFornecedores.find {
                    it.materialId == materialEncontrado?.id &&
                        (it.fornecedorId == pedido.fornecedorId || it.nomeFornecedor == pedido.nomeFornecedor)
                }?.let { "FORNECEDOR_${it.id}" } ?: "PROPRIA"
            } else "PROPRIA"

            val corCarregada = CorImpressao.entries.firstOrNull {
                it.rotulo.equals(pedido.especificacaoCor, ignoreCase = true)
            } ?: CorImpressao.COLORIDO

            val facesCarregadas = Faces.entries.firstOrNull {
                it.rotulo.equals(pedido.especificacaoFaces, ignoreCase = true)
            } ?: Faces.FRENTE

            val nomesAcab = pedido.especificacaoAcabamento.split(",").map { it.trim() }.filter { it.isNotBlank() }
            val acabamentosCarregados = materialEncontrado?.acabamentos
                ?.filter { op -> nomesAcab.any { it.equals(op.nome, ignoreCase = true) } }
                .orEmpty()
            val recorteCarregado = materialEncontrado?.recortes
                ?.firstOrNull { op -> nomesAcab.any { it.equals(op.nome, ignoreCase = true) } }
                ?: materialEncontrado?.recortes?.firstOrNull()

            recalcular(
                atual.copy(
                    pedidoIdEmEdicao = pedido.id,
                    etapaPipeline = pedido.etapaPipeline,
                    clienteIdSelecionado = pedido.clienteId,
                    nomeCliente = pedido.nomeCliente,
                    documentoCliente = pedido.documentoCliente,
                    telefoneCliente = pedido.telefoneCliente,
                    tipoSelecionado = materialEncontrado?.tipo ?: pedido.tipoMaterial,
                    materialSelecionado = materialEncontrado,
                    consultaMaterial = materialEncontrado?.nome ?: pedido.nomeProduto,
                    exibirSugestoesMateriais = false,
                    chaveOpcaoSelecionada = chaveOpcao,
                    quantidadeTexto = pedido.quantidade.toString(),
                    larguraCmTexto = if (pedido.larguraCm > 0.0) pedido.larguraCm.toString() else "100",
                    alturaCmTexto = if (pedido.alturaCm > 0.0) pedido.alturaCm.toString() else "100",
                    usarAproveitamentoFolha = pedido.tipoMaterial == TipoMaterial.FOLHA_IMPRESSAO && pedido.itensPorFolha > 0,
                    paginasTexto = if (pedido.paginas > 0) pedido.paginas.toString() else "50",
                    precoPersonalizadoTexto = pedido.precoUnitarioAplicado.toString(),
                    corImpressao = corCarregada,
                    faces = facesCarregadas,
                    acabamentosSelecionados = acabamentosCarregados,
                    recorteSelecionado = recorteCarregado,
                    metodoEntrega = pedido.metodoEntrega,
                    dataEntregaPrevista = pedido.dataPrazoEntrega,
                    dataEntregaEditadaManualmente = true,
                    prazoProducaoSolicitadoTexto = pedido.diasPrazoProducao.toString(),
                    prioridadePrazo = when {
                        pedido.nomeTaxaUrgenciaAplicada?.contains("Emergência", ignoreCase = true) == true -> PrioridadePrazo.EMERGENCIA
                        pedido.valorTaxaUrgenciaAplicada > 0.0 -> PrioridadePrazo.URGENCIA
                        else -> PrioridadePrazo.NORMAL
                    },
                    aplicarAdicionalNoturno = pedido.valorAdicionalNoturnoAplicado > 0.0,
                    statusPagamento = pedido.statusPagamento,
                    exibirConfirmacao = false,
                    mensagemErro = null,
                    mensagemSucesso = null
                )
            )
        }
    }

    private fun limparFormulario() {
        _estado.update { atual ->
            CalculadoraEstadoUi(
                materiais = atual.materiais,
                ofertasFornecedores = atual.ofertasFornecedores,
                faixasPreco = atual.faixasPreco,
                taxasAdicionais = atual.taxasAdicionais,
                mensagemSucesso = atual.mensagemSucesso
            )
        }
    }

    private fun solicitarConfirmacao() {
        val erro = validar(_estado.value)
        _estado.update {
            if (erro != null) it.copy(mensagemErro = erro, exibirConfirmacao = false)
            else it.copy(mensagemErro = null, exibirConfirmacao = true)
        }
    }

    private fun validar(s: CalculadoraEstadoUi): String? {
        val mat = s.materialSelecionado
        val orcamento = s.orcamentoCalculado
        return when {
            s.nomeCliente.isBlank() -> "Informe o nome do cliente."
            mat == null || orcamento == null -> "Selecione um material na lista."
            (s.quantidadeTexto.toIntOrNull() ?: 0) < 1 -> "Informe uma quantidade válida."
            mat.tipo == TipoMaterial.METRAGEM && orcamento.areaMetrosQuadrados <= 0.0 ->
                "Informe largura e altura válidas em centímetros."
            (mat.tipo == TipoMaterial.ADESIVO || (mat.tipo == TipoMaterial.FOLHA_IMPRESSAO && s.usarAproveitamentoFolha)) &&
                !orcamento.itemCabeNaFolha ->
                "O item (${s.larguraCmTexto}×${s.alturaCmTexto} cm) não cabe na folha ${mat.formato.ifBlank { "configurada" }}."
            mat.tipo == TipoMaterial.ENCADERNACAO && (s.paginasTexto.toIntOrNull() ?: 0) < 1 ->
                "Informe a quantidade de páginas."
            !orcamento.atendeQuantidadeMinima ->
                "A quantidade mínima para esta opção é de ${orcamento.quantidadeMinimaExigida}."
            orcamento.valorTotalFinal <= 0.0 -> "O valor total está zerado. Verifique o preço do material."
            else -> null
        }
    }

    private fun salvarOrcamento() {
        val s = _estado.value
        if (s.salvando) return
        val erro = validar(s)
        val orcamento = s.orcamentoCalculado
        if (erro != null || orcamento == null) {
            _estado.update { it.copy(mensagemErro = erro, exibirConfirmacao = false) }
            return
        }

        val opcaoSelecionada = s.opcoesComparativo.find { it.chaveOpcao == s.chaveOpcaoSelecionada }
        val pedido = Pedido(
            id = s.pedidoIdEmEdicao ?: 0L,
            clienteId = s.clienteIdSelecionado,
            nomeCliente = s.nomeCliente.trim(),
            documentoCliente = s.documentoCliente.trim(),
            telefoneCliente = s.telefoneCliente.trim(),
            produtoId = s.materialSelecionado?.id,
            nomeProduto = orcamento.nomeProduto,
            tipoMaterial = orcamento.tipoMaterial,
            especificacaoMaterial = orcamento.materialEspecificacao,
            especificacaoGramatura = orcamento.gramaturaEspecificacao,
            especificacaoFormato = orcamento.formatoEspecificacao,
            especificacaoCor = orcamento.corEspecificacao,
            especificacaoAcabamento = orcamento.acabamentoEspecificacao,
            especificacaoFaces = orcamento.facesEspecificacao,
            modalidadeProducao = orcamento.modalidadeProducao,
            fornecedorId = opcaoSelecionada?.fornecedorId,
            nomeFornecedor = orcamento.nomeFornecedor,
            observacaoDivergenciaMaterial = orcamento.observacaoDivergenciaMaterial,
            quantidade = orcamento.quantidadeEfetiva,
            paginas = orcamento.paginas,
            larguraCm = orcamento.larguraCm,
            alturaCm = orcamento.alturaCm,
            itensPorFolha = orcamento.itensPorFolha,
            folhasNecessarias = orcamento.folhasNecessarias,
            quantidadeBaseAplicada = orcamento.quantidadeBaseAplicada,
            precoPorLoteFechado = orcamento.precoPorLoteFechado,
            descricaoFaixaAplicada = orcamento.descricaoFaixaAplicada,
            precoUnitarioAplicado = orcamento.precoUnitarioAplicado,
            valorAcabamentos = orcamento.valorAcabamentos,
            subtotalItens = orcamento.subtotalItens,
            diasPrazoProducao = orcamento.diasProducaoEfetivo,
            dataPrazoEntrega = orcamento.dataEntregaPrevista,
            metodoEntrega = s.metodoEntrega,
            nomeTaxaUrgenciaAplicada = orcamento.rotuloTaxaUrgencia,
            valorTaxaUrgenciaAplicada = orcamento.valorTaxaUrgencia,
            valorTaxaEntregaAplicada = orcamento.valorTaxaEntrega,
            valorAdicionalNoturnoAplicado = orcamento.valorAdicionalNoturno,
            valorTotalTaxas = orcamento.totalTaxasAdicionais,
            valorTotalFinal = orcamento.valorTotalFinal,
            etapaPipeline = if (s.pedidoIdEmEdicao != null) s.etapaPipeline else EtapaPipeline.ORCAMENTO,
            statusPagamento = s.statusPagamento
        )

        _estado.update { it.copy(salvando = true) }
        viewModelScope.launch {
            pedidoRepositorio.salvarPedidoComCliente(
                clienteIdSelecionado = s.clienteIdSelecionado,
                nomeCliente = s.nomeCliente,
                documentoCliente = s.documentoCliente,
                telefoneCliente = s.telefoneCliente,
                pedido = pedido
            ).onSuccess { idSalvo ->
                val codigo = "#${idSalvo.toString().padStart(4, '0')}"
                _estado.update { atual ->
                    CalculadoraEstadoUi(
                        materiais = atual.materiais,
                        ofertasFornecedores = atual.ofertasFornecedores,
                        faixasPreco = atual.faixasPreco,
                        taxasAdicionais = atual.taxasAdicionais,
                        mensagemSucesso = "Orçamento $codigo confirmado e salvo!"
                    )
                }
            }.onFailure { e ->
                _estado.update {
                    it.copy(salvando = false, exibirConfirmacao = false, mensagemErro = "Erro ao salvar: ${e.message}")
                }
            }
        }
    }

    private fun recalcular(estado: CalculadoraEstadoUi): CalculadoraEstadoUi {
        val material = estado.materialSelecionado
            ?: return estado.copy(orcamentoCalculado = null, opcoesComparativo = emptyList())

        val qtd = estado.quantidadeTexto.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val larguraCm = CalculadoraMedidasBanner.parsearCentimetros(estado.larguraCmTexto)
        val alturaCm = CalculadoraMedidasBanner.parsearCentimetros(estado.alturaCmTexto)
        val paginas = estado.paginasTexto.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val precoCustom = estado.precoPersonalizadoTexto.toDoubleOrNull()?.takeIf { it > 0.0 }
        val diasSolicitados = estado.prazoProducaoSolicitadoTexto.toIntOrNull()

        val entrada = EntradaItem(
            quantidade = qtd,
            cor = estado.corImpressao,
            faces = estado.faces,
            acabamentos = estado.acabamentosSelecionados,
            recorte = if (material.tipo == TipoMaterial.ADESIVO) estado.recorteSelecionado else null,
            larguraCm = larguraCm,
            alturaCm = alturaCm,
            usarAproveitamentoFolha = material.tipo == TipoMaterial.FOLHA_IMPRESSAO && estado.usarAproveitamentoFolha,
            paginas = paginas,
            precoPersonalizado = precoCustom
        )

        val ofertasMaterial = estado.ofertasFornecedores.filter { it.materialId == material.id }
        val faixasMaterial = estado.faixasPreco.filter { it.materialId == material.id }

        val opcoes = CalculadoraOrcamento.compararFornecedores(
            material = material,
            ofertas = ofertasMaterial,
            faixas = faixasMaterial,
            entrada = entrada
        )
        val opcaoSelecionada = opcoes.find { it.chaveOpcao == estado.chaveOpcaoSelecionada } ?: opcoes.firstOrNull()

        val diasNormal = opcaoSelecionada?.diasProducao ?: material.diasProducao
        val diasEfetivo = CalculadoraTaxas.calcularDiasEfetivo(
            diasNormal = diasNormal,
            prioridadePrazo = estado.prioridadePrazo,
            prazoSolicitadoDias = diasSolicitados
        )
        val dataEntrega = if (estado.dataEntregaEditadaManualmente && estado.dataEntregaPrevista.isNotBlank()) {
            estado.dataEntregaPrevista
        } else {
            dataHojeMaisDias(diasEfetivo)
        }

        val orcamento = CalculadoraOrcamento.gerar(
            material = material,
            opcaoSelecionada = opcaoSelecionada,
            faixas = faixasMaterial,
            taxas = estado.taxasAdicionais,
            entrada = entrada,
            metodoEntrega = estado.metodoEntrega,
            dataEntregaPrevista = dataEntrega,
            prazoProducaoSolicitadoDias = diasSolicitados,
            prioridadePrazo = estado.prioridadePrazo,
            aplicarAdicionalNoturno = estado.aplicarAdicionalNoturno
        )

        return estado.copy(
            opcoesComparativo = opcoes,
            chaveOpcaoSelecionada = opcaoSelecionada?.chaveOpcao ?: "PROPRIA",
            dataEntregaPrevista = dataEntrega,
            orcamentoCalculado = orcamento
        )
    }

    private class CatalogoCarregado(
        val materiais: List<Material>,
        val ofertas: List<OfertaFornecedor>,
        val faixas: List<FaixaPreco>,
        val taxas: List<TaxaAdicional>
    )
}
