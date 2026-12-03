package br.com.grafica.calculadora.dominio.modelo

import kotlinx.serialization.Serializable

@Serializable
enum class CampoMaterial {
    FORMATO,
    PAPEL,
    GRAMATURA,
    COR,
    FACES,
    ACABAMENTO,
    RECORTE,
    DIMENSOES_CM,
    DIMENSOES_ITEM_CM,
    PAGINAS
}

@Serializable
enum class CorImpressao(val rotulo: String) {
    PB("Preto e branco"),
    COLORIDO("Colorido")
}

@Serializable
enum class Faces(val rotulo: String) {
    FRENTE("Somente frente"),
    FRENTE_VERSO("Frente e verso")
}

@Serializable
enum class CobrancaAcabamento(val rotulo: String) {
    POR_UNIDADE("Por unidade/folha"),
    POR_PEDIDO("Por pedido")
}

@Serializable
data class OpcaoAcabamento(
    val nome: String,
    val valor: Double = 0.0,
    val cobranca: CobrancaAcabamento = CobrancaAcabamento.POR_UNIDADE
)

@Serializable
enum class TipoMaterial(
    val rotulo: String,
    val campos: Set<CampoMaterial>,
    val rotuloUnidadePreco: String
) {
    FOLHA_IMPRESSAO(
        rotulo = "Folha de impressão",
        campos = setOf(
            CampoMaterial.FORMATO,
            CampoMaterial.PAPEL,
            CampoMaterial.GRAMATURA,
            CampoMaterial.COR,
            CampoMaterial.FACES,
            CampoMaterial.ACABAMENTO
        ),
        rotuloUnidadePreco = "por folha"
    ),
    ADESIVO(
        rotulo = "Adesivo",
        campos = setOf(
            CampoMaterial.FORMATO,
            CampoMaterial.PAPEL,
            CampoMaterial.GRAMATURA,
            CampoMaterial.COR,
            CampoMaterial.RECORTE,
            CampoMaterial.DIMENSOES_ITEM_CM
        ),
        rotuloUnidadePreco = "por folha"
    ),
    METRAGEM(
        rotulo = "Metragem (lona/banner)",
        campos = setOf(
            CampoMaterial.DIMENSOES_CM,
            CampoMaterial.ACABAMENTO
        ),
        rotuloUnidadePreco = "por m²"
    ),
    LOTE_GRAFICO(
        rotulo = "Lote gráfico",
        campos = setOf(
            CampoMaterial.FORMATO,
            CampoMaterial.GRAMATURA,
            CampoMaterial.FACES,
            CampoMaterial.ACABAMENTO
        ),
        rotuloUnidadePreco = "por lote"
    ),
    ENCADERNACAO(
        rotulo = "Encadernação",
        campos = setOf(
            CampoMaterial.PAGINAS,
            CampoMaterial.COR,
            CampoMaterial.FACES,
            CampoMaterial.ACABAMENTO
        ),
        rotuloUnidadePreco = "por página"
    );

    fun exibe(campo: CampoMaterial): Boolean = campo in campos
}

data class Material(
    val id: Long = 0,
    val nome: String,
    val tipo: TipoMaterial = TipoMaterial.FOLHA_IMPRESSAO,
    val origem: ModalidadeProducao = ModalidadeProducao.PROPRIA,
    val fornecedorId: Long? = null,
    val papel: String = "",
    val gramatura: String = "",
    val formato: String = "",
    val larguraFolhaCm: Double = 21.0,
    val alturaFolhaCm: Double = 29.7,
    val margemFolhaCm: Double = 0.5,
    val espacoEntreItensCm: Double = 0.2,
    val precoBase: Double = 0.0,
    val quantidadeBase: Int = 1,
    val quantidadeMinima: Int = 1,
    val diasProducao: Int = 2,
    val ativo: Boolean = true,
    val acabamentos: List<OpcaoAcabamento> = emptyList(),
    val recortes: List<OpcaoAcabamento> = emptyList(),
    val observacoes: String = ""
) {
    val aceitaProducaoPropria: Boolean
        get() = origem == ModalidadeProducao.PROPRIA
}
