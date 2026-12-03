package br.com.grafica.calculadora.apresentacao.telas.pedidos

import br.com.grafica.calculadora.dominio.calculo.CalculadoraPedido
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.Fornecedor
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.Pedido
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial

data class FormularioEdicaoPedidoUi(
    val pedidoOriginal: Pedido,
    val nomeCliente: String,
    val telefoneCliente: String,
    val nomeProduto: String,
    val especificacaoMaterial: String,
    val especificacaoAcabamento: String,
    val tipoMaterial: TipoMaterial,
    val larguraCmTexto: String,
    val alturaCmTexto: String,
    val paginasTexto: String,
    val quantidadeTexto: String,
    val precoUnitarioTexto: String,
    val taxasTexto: String,
    val modalidade: ModalidadeProducao,
    val nomeFornecedor: String,
    val dataPrazo: String,
    val etapaPipeline: EtapaPipeline,
    val statusPagamento: StatusPagamento,
    val subtotalRecalculado: Double,
    val taxasRecalculadas: Double,
    val totalRecalculado: Double
) {
    companion object {
        fun dePedido(pedido: Pedido): FormularioEdicaoPedidoUi {
            val larguraCm = if (pedido.larguraCm > 0.0) pedido.larguraCm.toString() else ""
            val alturaCm = if (pedido.alturaCm > 0.0) pedido.alturaCm.toString() else ""
            val paginas = if (pedido.paginas > 0) pedido.paginas.toString() else ""
            val calculo = CalculadoraPedido.recalcular(
                tipoMaterial = pedido.tipoMaterial,
                quantidadeTexto = pedido.quantidade.toString(),
                precoUnitarioTexto = pedido.precoUnitarioAplicado.toString(),
                taxasTexto = pedido.valorTotalTaxas.toString(),
                larguraCmTexto = larguraCm,
                alturaCmTexto = alturaCm,
                paginasTexto = paginas,
                folhasNecessarias = pedido.folhasNecessarias,
                quantidadeBaseAplicada = pedido.quantidadeBaseAplicada,
                precoPorLoteFechado = pedido.precoPorLoteFechado,
                valorAcabamentos = pedido.valorAcabamentos
            )
            return FormularioEdicaoPedidoUi(
                pedidoOriginal = pedido,
                nomeCliente = pedido.nomeCliente,
                telefoneCliente = pedido.telefoneCliente,
                nomeProduto = pedido.nomeProduto,
                especificacaoMaterial = pedido.especificacaoMaterial,
                especificacaoAcabamento = pedido.especificacaoAcabamento,
                tipoMaterial = pedido.tipoMaterial,
                larguraCmTexto = larguraCm,
                alturaCmTexto = alturaCm,
                paginasTexto = paginas,
                quantidadeTexto = pedido.quantidade.toString(),
                precoUnitarioTexto = pedido.precoUnitarioAplicado.toString(),
                taxasTexto = pedido.valorTotalTaxas.toString(),
                modalidade = pedido.modalidadeProducao,
                nomeFornecedor = pedido.nomeFornecedor.orEmpty(),
                dataPrazo = pedido.dataPrazoEntrega,
                etapaPipeline = pedido.etapaPipeline,
                statusPagamento = pedido.statusPagamento,
                subtotalRecalculado = calculo.subtotalItens,
                taxasRecalculadas = calculo.taxas,
                totalRecalculado = calculo.totalFinal
            )
        }
    }
}

data class RegistroPedidosEstadoUi(
    val todosPedidos: List<Pedido> = emptyList(),
    val pedidosFiltrados: List<Pedido> = emptyList(),
    val filtroPagamentoSelecionado: StatusPagamento? = null,
    val ordenarPagamentoCrescente: Boolean = true,
    val somaTotalFiltrada: Double = 0.0,
    val formularioEdicao: FormularioEdicaoPedidoUi? = null,
    val produtosCatalogo: List<Material> = emptyList(),
    val fornecedores: List<Fornecedor> = emptyList(),
    val mensagemFeedback: String? = null
)

sealed interface RegistroPedidosEventoUi {
    data object AlternarOrdenacaoPagamento : RegistroPedidosEventoUi
    data class SelecionarFiltroPagamento(val filtro: StatusPagamento?) : RegistroPedidosEventoUi
    data class AbrirEdicaoPedido(val pedido: Pedido) : RegistroPedidosEventoUi
    data object FecharEdicaoPedido : RegistroPedidosEventoUi
    data class AtualizarFormularioEdicao(val formulario: FormularioEdicaoPedidoUi) : RegistroPedidosEventoUi
    data class SelecionarProdutoCatalogoNaEdicao(val produto: Material) : RegistroPedidosEventoUi
    data class AlterarModalidadeNaEdicao(val modalidade: ModalidadeProducao) : RegistroPedidosEventoUi
    data object SalvarPedidoEditado : RegistroPedidosEventoUi
    data class ExcluirPedido(val pedido: Pedido) : RegistroPedidosEventoUi
    data object LimparFeedback : RegistroPedidosEventoUi
}
