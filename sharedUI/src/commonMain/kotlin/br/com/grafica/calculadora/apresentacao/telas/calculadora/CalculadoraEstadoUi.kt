package br.com.grafica.calculadora.apresentacao.telas.calculadora

import br.com.grafica.calculadora.dominio.modelo.Cliente
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.MetodoEntrega
import br.com.grafica.calculadora.dominio.modelo.OfertaFornecedor
import br.com.grafica.calculadora.dominio.modelo.OpcaoAcabamento
import br.com.grafica.calculadora.dominio.modelo.OpcaoComparativoFornecedor
import br.com.grafica.calculadora.dominio.modelo.Orcamento
import br.com.grafica.calculadora.dominio.modelo.Pedido
import br.com.grafica.calculadora.dominio.modelo.PrioridadePrazo
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento
import br.com.grafica.calculadora.dominio.modelo.TaxaAdicional
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial

data class CalculadoraEstadoUi(
    // Catálogo
    val materiais: List<Material> = emptyList(),
    val ofertasFornecedores: List<OfertaFornecedor> = emptyList(),
    val faixasPreco: List<FaixaPreco> = emptyList(),
    val taxasAdicionais: List<TaxaAdicional> = emptyList(),

    // Edição de pedido existente
    val pedidoIdEmEdicao: Long? = null,
    val etapaPipeline: EtapaPipeline = EtapaPipeline.ORCAMENTO,

    // 1. Cliente
    val clienteIdSelecionado: Long? = null,
    val nomeCliente: String = "",
    val documentoCliente: String = "",
    val telefoneCliente: String = "",
    val sugestoesClientes: List<Cliente> = emptyList(),
    val exibirSugestoesClientes: Boolean = false,

    // 2. Tipo & Material
    val tipoSelecionado: TipoMaterial? = null,
    val consultaMaterial: String = "",
    val exibirSugestoesMateriais: Boolean = false,
    val materialSelecionado: Material? = null,

    // 3. Parâmetros dinâmicos por tipo
    val quantidadeTexto: String = "1",
    val larguraCmTexto: String = "100",
    val alturaCmTexto: String = "100",
    val usarAproveitamentoFolha: Boolean = false,
    val paginasTexto: String = "50",
    val precoPersonalizadoTexto: String = "",
    val corImpressao: CorImpressao = CorImpressao.COLORIDO,
    val faces: Faces = Faces.FRENTE,
    val acabamentosSelecionados: List<OpcaoAcabamento> = emptyList(),
    val recorteSelecionado: OpcaoAcabamento? = null,

    // 4. Prazos, entrega e pagamento
    val prioridadePrazo: PrioridadePrazo = PrioridadePrazo.NORMAL,
    val prazoProducaoSolicitadoTexto: String = "",
    val dataEntregaPrevista: String = "",
    val dataEntregaEditadaManualmente: Boolean = false,
    val metodoEntrega: MetodoEntrega = MetodoEntrega.RETIRADA,
    val aplicarAdicionalNoturno: Boolean = false,
    val statusPagamento: StatusPagamento = StatusPagamento.A_COBRAR,

    // 5. Comparativo (onde produzir)
    val opcoesComparativo: List<OpcaoComparativoFornecedor> = emptyList(),
    val chaveOpcaoSelecionada: String = "PROPRIA",

    // Resultado / fluxo
    val orcamentoCalculado: Orcamento? = null,
    val exibirConfirmacao: Boolean = false,
    val salvando: Boolean = false,
    val mensagemSucesso: String? = null,
    val mensagemErro: String? = null
) {
    val materiaisAtivosFiltrados: List<Material>
        get() = materiais.filter { mat ->
            mat.ativo && (tipoSelecionado == null || mat.tipo == tipoSelecionado)
        }
}

sealed interface CalculadoraEventoUi {
    // Cliente
    data class AlterarNomeCliente(val nome: String) : CalculadoraEventoUi
    data class AlterarDocumentoCliente(val documento: String) : CalculadoraEventoUi
    data class AlterarTelefoneCliente(val telefone: String) : CalculadoraEventoUi
    data class SelecionarSugestaoCliente(val cliente: Cliente) : CalculadoraEventoUi
    data object FecharSugestoesClientes : CalculadoraEventoUi

    // Tipo e Material
    data class SelecionarTipoMaterial(val tipo: TipoMaterial?) : CalculadoraEventoUi
    data class AlterarBuscaMaterial(val consulta: String) : CalculadoraEventoUi
    data class SelecionarMaterial(val material: Material) : CalculadoraEventoUi
    data object AlternarListaMateriais : CalculadoraEventoUi

    // Parâmetros do item
    data class AlterarQuantidade(val quantidade: String) : CalculadoraEventoUi
    data class IncrementarQuantidade(val passo: Int) : CalculadoraEventoUi
    data class SelecionarQuantidadeRapida(val quantidade: Int) : CalculadoraEventoUi
    data class AlterarLarguraCm(val largura: String) : CalculadoraEventoUi
    data class AlterarAlturaCm(val altura: String) : CalculadoraEventoUi
    data class AlternarAproveitamentoFolha(val ativo: Boolean) : CalculadoraEventoUi
    data class AlterarPaginas(val paginas: String) : CalculadoraEventoUi
    data class AlterarPrecoPersonalizado(val preco: String) : CalculadoraEventoUi
    data class SelecionarCor(val cor: CorImpressao) : CalculadoraEventoUi
    data class SelecionarFaces(val faces: Faces) : CalculadoraEventoUi
    data class AlternarAcabamento(val acabamento: OpcaoAcabamento) : CalculadoraEventoUi
    data class SelecionarRecorte(val recorte: OpcaoAcabamento?) : CalculadoraEventoUi

    // Prazos / entrega / pagamento
    data class AlterarPrioridadePrazo(val prioridade: PrioridadePrazo) : CalculadoraEventoUi
    data class AlterarPrazoProducaoSolicitado(val dias: String) : CalculadoraEventoUi
    data class AlterarDataEntrega(val data: String) : CalculadoraEventoUi
    data class AlterarMetodoEntrega(val metodo: MetodoEntrega) : CalculadoraEventoUi
    data class AlternarAdicionalNoturno(val ativo: Boolean) : CalculadoraEventoUi
    data class AlterarStatusPagamento(val status: StatusPagamento) : CalculadoraEventoUi

    // Comparativo
    data class SelecionarOpcaoComparativo(val opcao: OpcaoComparativoFornecedor) : CalculadoraEventoUi

    // Fluxo de confirmação
    data object SolicitarConfirmacao : CalculadoraEventoUi
    data object VoltarParaEdicao : CalculadoraEventoUi
    data object ConfirmarOrcamento : CalculadoraEventoUi

    data object LimparFormulario : CalculadoraEventoUi
    data object LimparMensagens : CalculadoraEventoUi

    data class CarregarPedidoParaEdicao(val pedido: Pedido) : CalculadoraEventoUi
}
