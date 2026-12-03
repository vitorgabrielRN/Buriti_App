package br.com.grafica.calculadora.dados.local

import androidx.room.TypeConverter
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.MetodoEntrega
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.OpcaoAcabamento
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.dominio.modelo.TipoTaxa
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ConversoresRoom {

    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun deTipoMaterial(valor: TipoMaterial): String = valor.name

    @TypeConverter
    fun paraTipoMaterial(valor: String): TipoMaterial =
        runCatching { TipoMaterial.valueOf(valor) }.getOrDefault(TipoMaterial.FOLHA_IMPRESSAO)

    @TypeConverter
    fun deCorImpressao(valor: CorImpressao?): String? = valor?.name

    @TypeConverter
    fun paraCorImpressao(valor: String?): CorImpressao? =
        valor?.let { runCatching { CorImpressao.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun deFaces(valor: Faces?): String? = valor?.name

    @TypeConverter
    fun paraFaces(valor: String?): Faces? =
        valor?.let { runCatching { Faces.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun deListaAcabamentos(valor: List<OpcaoAcabamento>): String =
        json.encodeToString(valor)

    @TypeConverter
    fun paraListaAcabamentos(valor: String): List<OpcaoAcabamento> =
        if (valor.isBlank()) emptyList()
        else runCatching { json.decodeFromString<List<OpcaoAcabamento>>(valor) }.getOrDefault(emptyList())

    @TypeConverter
    fun deModalidadeProducao(valor: ModalidadeProducao): String = valor.name

    @TypeConverter
    fun paraModalidadeProducao(valor: String): ModalidadeProducao =
        runCatching { ModalidadeProducao.valueOf(valor) }.getOrDefault(ModalidadeProducao.PROPRIA)

    @TypeConverter
    fun deTipoTaxa(valor: TipoTaxa): String = valor.name

    @TypeConverter
    fun paraTipoTaxa(valor: String): TipoTaxa =
        runCatching { TipoTaxa.valueOf(valor) }.getOrDefault(TipoTaxa.PERSONALIZADA)

    @TypeConverter
    fun deEtapaPipeline(valor: EtapaPipeline): String = valor.name

    @TypeConverter
    fun paraEtapaPipeline(valor: String): EtapaPipeline =
        runCatching { EtapaPipeline.valueOf(valor) }.getOrDefault(EtapaPipeline.ORCAMENTO)

    @TypeConverter
    fun deStatusPagamento(valor: StatusPagamento): String = valor.name

    @TypeConverter
    fun paraStatusPagamento(valor: String): StatusPagamento =
        runCatching { StatusPagamento.valueOf(valor) }.getOrDefault(StatusPagamento.A_COBRAR)

    @TypeConverter
    fun deMetodoEntrega(valor: MetodoEntrega): String = valor.name

    @TypeConverter
    fun paraMetodoEntrega(valor: String): MetodoEntrega =
        runCatching { MetodoEntrega.valueOf(valor) }.getOrDefault(MetodoEntrega.RETIRADA)
}
