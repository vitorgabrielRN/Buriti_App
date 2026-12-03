package br.com.grafica.calculadora.apresentacao.telas.pedidos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.grafica.calculadora.dominio.calculo.CalculadoraPedido
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.Pedido
import br.com.grafica.calculadora.dominio.repositorio.FornecedorRepositorio
import br.com.grafica.calculadora.dominio.repositorio.MaterialRepositorio
import br.com.grafica.calculadora.dominio.repositorio.PedidoRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroPedidosViewModel(
    private val pedidoRepositorio: PedidoRepositorio,
    private val materialRepositorio: MaterialRepositorio,
    private val fornecedorRepositorio: FornecedorRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroPedidosEstadoUi())
    val estado: StateFlow<RegistroPedidosEstadoUi> = _estado.asStateFlow()

    init {
        observarPedidosECatalogo()
    }

    private fun observarPedidosECatalogo() {
        viewModelScope.launch {
            combine(
                pedidoRepositorio.observarTodosPedidos(),
                materialRepositorio.observarTodosMateriais(),
                fornecedorRepositorio.observarTodosFornecedores()
            ) { pedidos, materiais, fornecedores ->
                Triple(pedidos, materiais, fornecedores)
            }.collect { (pedidos, materiais, fornecedores) ->
                _estado.update { atual ->
                    recalcularFiltroEOrdenacao(
                        atual.copy(
                            todosPedidos = pedidos,
                            produtosCatalogo = materiais,
                            fornecedores = fornecedores
                        )
                    )
                }
            }
        }
    }

    fun aoReceberEvento(evento: RegistroPedidosEventoUi) {
        when (evento) {
            RegistroPedidosEventoUi.AlternarOrdenacaoPagamento -> {
                _estado.update {
                    recalcularFiltroEOrdenacao(
                        it.copy(ordenarPagamentoCrescente = !it.ordenarPagamentoCrescente)
                    )
                }
            }

            is RegistroPedidosEventoUi.SelecionarFiltroPagamento -> {
                _estado.update {
                    recalcularFiltroEOrdenacao(it.copy(filtroPagamentoSelecionado = evento.filtro))
                }
            }

            is RegistroPedidosEventoUi.AbrirEdicaoPedido -> {
                _estado.update {
                    it.copy(formularioEdicao = FormularioEdicaoPedidoUi.dePedido(evento.pedido))
                }
            }

            RegistroPedidosEventoUi.FecharEdicaoPedido -> {
                _estado.update { it.copy(formularioEdicao = null) }
            }

            is RegistroPedidosEventoUi.AtualizarFormularioEdicao -> {
                _estado.update { atual ->
                    val sanitizado = evento.formulario.copy(
                        quantidadeTexto = evento.formulario.quantidadeTexto.filter { it.isDigit() },
                        paginasTexto = evento.formulario.paginasTexto.filter { it.isDigit() }
                    )
                    atual.copy(formularioEdicao = recalcularFormulario(sanitizado))
                }
            }

            is RegistroPedidosEventoUi.SelecionarProdutoCatalogoNaEdicao -> {
                _estado.update { atual ->
                    val form = atual.formularioEdicao ?: return@update atual
                    val mat = evento.produto
                    val atualizado = form.copy(
                        nomeProduto = mat.nome,
                        especificacaoMaterial = mat.papel,
                        especificacaoAcabamento = mat.acabamentos.firstOrNull()?.nome.orEmpty(),
                        tipoMaterial = mat.tipo,
                        precoUnitarioTexto = if (mat.precoBase > 0) {
                            mat.precoBase.toString()
                        } else form.precoUnitarioTexto
                    )
                    atual.copy(formularioEdicao = recalcularFormulario(atualizado))
                }
            }

            is RegistroPedidosEventoUi.AlterarModalidadeNaEdicao -> {
                _estado.update { atual ->
                    val form = atual.formularioEdicao ?: return@update atual
                    val novoFornecedor = when (evento.modalidade) {
                        ModalidadeProducao.PROPRIA -> ""
                        ModalidadeProducao.TERCEIRIZADA -> form.nomeFornecedor.ifBlank {
                            atual.fornecedores.firstOrNull()?.nome ?: "GM PRINT"
                        }
                    }
                    atual.copy(
                        formularioEdicao = form.copy(
                            modalidade = evento.modalidade,
                            nomeFornecedor = novoFornecedor
                        )
                    )
                }
            }

            RegistroPedidosEventoUi.SalvarPedidoEditado -> salvarPedidoEditado()

            is RegistroPedidosEventoUi.ExcluirPedido -> {
                viewModelScope.launch {
                    pedidoRepositorio.excluirPedido(evento.pedido)
                    _estado.update {
                        it.copy(
                            formularioEdicao = null,
                            mensagemFeedback = "Pedido ${evento.pedido.codigoFormatado} removido."
                        )
                    }
                }
            }

            RegistroPedidosEventoUi.LimparFeedback -> {
                _estado.update { it.copy(mensagemFeedback = null) }
            }
        }
    }

    private fun recalcularFormulario(form: FormularioEdicaoPedidoUi): FormularioEdicaoPedidoUi {
        val orig = form.pedidoOriginal
        val calculo = CalculadoraPedido.recalcular(
            tipoMaterial = form.tipoMaterial,
            quantidadeTexto = form.quantidadeTexto,
            precoUnitarioTexto = form.precoUnitarioTexto,
            taxasTexto = form.taxasTexto,
            larguraCmTexto = form.larguraCmTexto,
            alturaCmTexto = form.alturaCmTexto,
            paginasTexto = form.paginasTexto,
            folhasNecessarias = orig.folhasNecessarias,
            quantidadeBaseAplicada = orig.quantidadeBaseAplicada,
            precoPorLoteFechado = orig.precoPorLoteFechado,
            valorAcabamentos = orig.valorAcabamentos
        )
        return form.copy(
            subtotalRecalculado = calculo.subtotalItens,
            taxasRecalculadas = calculo.taxas,
            totalRecalculado = calculo.totalFinal
        )
    }

    private fun salvarPedidoEditado() {
        val form = _estado.value.formularioEdicao ?: return
        val orig = form.pedidoOriginal
        val calculo = CalculadoraPedido.recalcular(
            tipoMaterial = form.tipoMaterial,
            quantidadeTexto = form.quantidadeTexto,
            precoUnitarioTexto = form.precoUnitarioTexto,
            taxasTexto = form.taxasTexto,
            larguraCmTexto = form.larguraCmTexto,
            alturaCmTexto = form.alturaCmTexto,
            paginasTexto = form.paginasTexto,
            folhasNecessarias = orig.folhasNecessarias,
            quantidadeBaseAplicada = orig.quantidadeBaseAplicada,
            precoPorLoteFechado = orig.precoPorLoteFechado,
            valorAcabamentos = orig.valorAcabamentos
        )

        val pedidoAtualizado = orig.copy(
            nomeCliente = form.nomeCliente.trim().ifBlank { orig.nomeCliente },
            telefoneCliente = form.telefoneCliente.trim(),
            nomeProduto = form.nomeProduto.trim().ifBlank { orig.nomeProduto },
            especificacaoMaterial = form.especificacaoMaterial.trim(),
            especificacaoAcabamento = form.especificacaoAcabamento.trim(),
            tipoMaterial = form.tipoMaterial,
            larguraCm = calculo.larguraCm,
            alturaCm = calculo.alturaCm,
            paginas = form.paginasTexto.toIntOrNull() ?: orig.paginas,
            quantidade = calculo.quantidade,
            precoUnitarioAplicado = calculo.precoUnitario,
            subtotalItens = calculo.subtotalItens,
            valorTotalTaxas = calculo.taxas,
            valorTotalFinal = calculo.totalFinal,
            modalidadeProducao = form.modalidade,
            nomeFornecedor = if (form.modalidade == ModalidadeProducao.TERCEIRIZADA) form.nomeFornecedor else null,
            dataPrazoEntrega = form.dataPrazo.trim().ifBlank { "20/11" },
            etapaPipeline = form.etapaPipeline,
            statusPagamento = form.statusPagamento
        )

        viewModelScope.launch {
            pedidoRepositorio.atualizarPedido(pedidoAtualizado)
            _estado.update {
                it.copy(
                    formularioEdicao = null,
                    mensagemFeedback = "Pedido ${pedidoAtualizado.codigoFormatado} atualizado com sucesso!"
                )
            }
        }
    }

    private fun recalcularFiltroEOrdenacao(estado: RegistroPedidosEstadoUi): RegistroPedidosEstadoUi {
        val filtrados = estado.todosPedidos.filter { pedido ->
            estado.filtroPagamentoSelecionado == null ||
                pedido.statusPagamento == estado.filtroPagamentoSelecionado
        }
        val ordenados = if (estado.ordenarPagamentoCrescente) {
            filtrados.sortedWith(compareBy<Pedido> { it.statusPagamento.ordemClassificacao }.thenBy { it.id })
        } else {
            filtrados.sortedWith(compareByDescending<Pedido> { it.statusPagamento.ordemClassificacao }.thenByDescending { it.id })
        }
        return estado.copy(
            pedidosFiltrados = ordenados,
            somaTotalFiltrada = ordenados.sumOf { it.valorTotalFinal }
        )
    }
}
