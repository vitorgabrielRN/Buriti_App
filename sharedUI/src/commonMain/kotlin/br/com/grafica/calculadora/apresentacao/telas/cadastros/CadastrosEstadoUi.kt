package br.com.grafica.calculadora.apresentacao.telas.cadastros

import br.com.grafica.calculadora.dominio.modelo.CobrancaAcabamento
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.Fornecedor
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.OfertaFornecedor
import br.com.grafica.calculadora.dominio.modelo.OpcaoAcabamento
import br.com.grafica.calculadora.dominio.modelo.TaxaAdicional
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.dominio.modelo.TipoTaxa

enum class SubAbaCadastros(val rotulo: String) {
    MATERIAIS("Materiais"),
    FORNECEDORES("Fornecedores"),
    FAIXAS("Faixas de Preço"),
    TAXAS_E_META("Taxas & Meta")
}

data class FormularioMaterialUi(
    val idEmEdicao: Long = 0L,
    val tipo: TipoMaterial = TipoMaterial.FOLHA_IMPRESSAO,
    val nome: String = "",
    val papel: String = "",
    val gramatura: String = "",
    val formato: String = "A4",
    val larguraFolhaCmTexto: String = "21",
    val alturaFolhaCmTexto: String = "29.7",
    val margemFolhaCmTexto: String = "0.5",
    val espacoEntreItensCmTexto: String = "0.2",
    val precoBaseTexto: String = "",
    val qtdBaseTexto: String = "1",
    val qtdMinTexto: String = "1",
    val diasProducaoTexto: String = "1",
    val ativo: Boolean = true,
    val acabamentos: List<OpcaoAcabamento> = emptyList(),
    val recortes: List<OpcaoAcabamento> = emptyList(),
    val novoExtraNome: String = "",
    val novoExtraValorTexto: String = "0",
    val novoExtraCobranca: CobrancaAcabamento = CobrancaAcabamento.POR_UNIDADE,
    val observacoes: String = ""
) {
    val emEdicao: Boolean get() = idEmEdicao > 0L
    val listaExtrasAtual: List<OpcaoAcabamento>
        get() = if (tipo == TipoMaterial.ADESIVO) recortes else acabamentos
}

data class FormularioFornecedorUi(
    val nomeFornecedor: String = "",
    val contatoFornecedor: String = "",
    val materialSelecionadoId: Long? = null,
    val fornecedorSelecionadoId: Long? = null,
    val idOfertaEmEdicao: Long = 0L,
    val precoOfertaTexto: String = "10.00",
    val qtdBaseOfertaTexto: String = "1",
    val qtdMinOfertaTexto: String = "1",
    val diasOfertaTexto: String = "2",
    val acabamentoOferta: String = "Padrão",
    val divergenciaOferta: String = ""
) {
    val ofertaEmEdicao: Boolean get() = idOfertaEmEdicao > 0L
}

data class FormularioFaixaUi(
    val materialSelecionadoId: Long? = null,
    val qtdMinTexto: String = "1",
    val qtdMaxTexto: String = "5",
    val precoFaixaTexto: String = "",
    val cor: CorImpressao? = null,
    val faces: Faces? = null,
    val precoPorLoteFechado: Boolean = false
)

data class FormularioTaxaMetaUi(
    val nomeProprietaria: String = "",
    val mesVigente: String = "Mês Atual",
    val metaMensalTexto: String = "0.0",
    val idTaxaEmEdicao: Long = 0L,
    val tipoTaxa: TipoTaxa = TipoTaxa.URGENCIA,
    val nomeTaxa: String = "Taxa de Urgência",
    val valorTaxaTexto: String = "20.0",
    val emPercentual: Boolean = true,
    val prazoLimiteTexto: String = "2"
) {
    val taxaEmEdicao: Boolean get() = idTaxaEmEdicao > 0L
}

data class CadastrosEstadoUi(
    val subAbaSelecionada: SubAbaCadastros = SubAbaCadastros.MATERIAIS,
    val materiais: List<Material> = emptyList(),
    val fornecedores: List<Fornecedor> = emptyList(),
    val ofertasFornecedores: List<OfertaFornecedor> = emptyList(),
    val faixasPreco: List<FaixaPreco> = emptyList(),
    val taxasAdicionais: List<TaxaAdicional> = emptyList(),
    val nomeProprietaria: String = "",
    val mesVigente: String = "Mês Atual",
    val metaMensal: Double = 0.0,
    val modoEstudioAtivo: Boolean = true,
    val formularioMaterial: FormularioMaterialUi = FormularioMaterialUi(),
    val formularioFornecedor: FormularioFornecedorUi = FormularioFornecedorUi(),
    val formularioFaixa: FormularioFaixaUi = FormularioFaixaUi(),
    val formularioTaxaMeta: FormularioTaxaMetaUi = FormularioTaxaMetaUi(),
    val mensagemFeedback: String? = null,
    val mensagemErro: String? = null
) {
    val materialSelecionadoFaixa: Material?
        get() = materiais.find { it.id == formularioFaixa.materialSelecionadoId }

    val faixasDoMaterialSelecionado: List<FaixaPreco>
        get() = faixasPreco.filter { it.materialId == formularioFaixa.materialSelecionadoId }
}

sealed interface CadastrosEventoUi {
    data class SelecionarSubAba(val subAba: SubAbaCadastros) : CadastrosEventoUi

    // Materiais
    data class SelecionarTipoMaterial(val tipo: TipoMaterial) : CadastrosEventoUi
    data class AtualizarFormularioMaterial(val formulario: FormularioMaterialUi) : CadastrosEventoUi
    data class AplicarFormatoFolha(val formato: String, val larguraCm: String, val alturaCm: String) : CadastrosEventoUi
    data object AdicionarExtraMaterial : CadastrosEventoUi
    data class RemoverExtraMaterial(val indice: Int) : CadastrosEventoUi
    data class CarregarMaterialParaEdicao(val material: Material) : CadastrosEventoUi
    data class DuplicarMaterial(val material: Material) : CadastrosEventoUi
    data class AlternarAtivoMaterial(val material: Material) : CadastrosEventoUi
    data object LimparFormularioMaterial : CadastrosEventoUi
    data object SubmeterMaterial : CadastrosEventoUi
    data class ExcluirMaterial(val material: Material) : CadastrosEventoUi

    // Fornecedores e ofertas
    data class AtualizarFormularioFornecedor(val formulario: FormularioFornecedorUi) : CadastrosEventoUi
    data object SubmeterFornecedor : CadastrosEventoUi
    data class ExcluirFornecedor(val fornecedor: Fornecedor) : CadastrosEventoUi
    data class CarregarOfertaParaEdicao(val oferta: OfertaFornecedor) : CadastrosEventoUi
    data object SubmeterOfertaFornecedor : CadastrosEventoUi
    data class ExcluirOfertaFornecedor(val oferta: OfertaFornecedor) : CadastrosEventoUi

    // Faixas de preço
    data class AtualizarFormularioFaixa(val formulario: FormularioFaixaUi) : CadastrosEventoUi
    data object SubmeterFaixaPreco : CadastrosEventoUi
    data class ExcluirFaixaPreco(val faixa: FaixaPreco) : CadastrosEventoUi

    // Taxas e meta
    data class AtualizarFormularioTaxaMeta(val formulario: FormularioTaxaMetaUi) : CadastrosEventoUi
    data class SelecionarTipoTaxa(val tipo: TipoTaxa) : CadastrosEventoUi
    data class CarregarTaxaParaEdicao(val taxa: TaxaAdicional) : CadastrosEventoUi
    data object SubmeterMetaEstudio : CadastrosEventoUi
    data object SubmeterTaxaAdicional : CadastrosEventoUi
    data class ExcluirTaxaAdicional(val taxa: TaxaAdicional) : CadastrosEventoUi

    data object LimparFeedback : CadastrosEventoUi
}
