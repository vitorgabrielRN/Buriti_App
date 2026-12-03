package br.com.grafica.calculadora.dominio.modelo

data class OpcaoComparativoFornecedor(
    val chaveOpcao: String,
    val modalidade: ModalidadeProducao,
    val fornecedorId: Long?,
    val ofertaFornecedorId: Long?,
    val titulo: String,
    val precoBase: Double,
    val quantidadeBase: Int,
    val quantidadeMinima: Int,
    val diasProducao: Int,
    val acabamento: String,
    val observacaoDivergenciaMaterial: String,
    val precoAplicadoPorUnidadeOuLote: Double,
    val descricaoFaixaAplicada: String,
    val subtotalEstimado: Double,
    val atendeQuantidadeMinima: Boolean
)

data class Orcamento(
    val nomeProduto: String,
    val tipoMaterial: TipoMaterial,
    val materialEspecificacao: String,
    val gramaturaEspecificacao: String,
    val formatoEspecificacao: String,
    val corEspecificacao: String,
    val acabamentoEspecificacao: String,
    val facesEspecificacao: String,
    val modalidadeProducao: ModalidadeProducao,
    val nomeFornecedor: String?,
    val observacaoDivergenciaMaterial: String,
    val quantidadeSolicitada: Int,
    val quantidadeEfetiva: Int,
    val quantidadeMinimaExigida: Int,
    val atendeQuantidadeMinima: Boolean,
    val paginas: Int = 0,
    val larguraCm: Double = 0.0,
    val alturaCm: Double = 0.0,
    val areaMetrosQuadrados: Double = 0.0,
    val itensPorFolha: Int = 0,
    val folhasNecessarias: Int = 0,
    val itemCabeNaFolha: Boolean = true,
    val quantidadeBaseAplicada: Int = 1,
    val precoPorLoteFechado: Boolean = false,
    val precoUnitarioAplicado: Double,
    val descricaoFaixaAplicada: String,
    val valorBaseItens: Double,
    val valorAcabamentos: Double,
    val subtotalItens: Double,
    val diasProducaoNormal: Int,
    val diasProducaoEfetivo: Int,
    val dataEntregaPrevista: String,
    val rotuloTaxaUrgencia: String?,
    val valorTaxaUrgencia: Double,
    val valorTaxaEntrega: Double,
    val valorAdicionalNoturno: Double,
    val totalTaxasAdicionais: Double,
    val valorTotalFinal: Double
) {
    val larguraMetros: Double get() = larguraCm / 100.0
    val alturaMetros: Double get() = alturaCm / 100.0
}
