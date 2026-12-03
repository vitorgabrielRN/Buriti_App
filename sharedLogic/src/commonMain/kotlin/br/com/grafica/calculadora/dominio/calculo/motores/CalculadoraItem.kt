package br.com.grafica.calculadora.dominio.calculo.motores

import br.com.grafica.calculadora.dominio.calculo.CalculadoraMedidasBanner
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.OpcaoAcabamento
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.round

data class EntradaItem(
    val quantidade: Int,
    val cor: CorImpressao? = null,
    val faces: Faces? = null,
    val acabamentos: List<OpcaoAcabamento> = emptyList(),
    val recorte: OpcaoAcabamento? = null,
    val larguraCm: Double = 0.0,
    val alturaCm: Double = 0.0,
    val usarAproveitamentoFolha: Boolean = false,
    val paginas: Int = 0,
    val precoPersonalizado: Double? = null
)

data class ResultadoItem(
    val precoUnitarioAplicado: Double,
    val descricaoFaixa: String,
    val valorBase: Double,
    val valorAcabamentos: Double,
    val subtotal: Double,
    val areaM2: Double = 0.0,
    val itensPorFolha: Int = 0,
    val folhasNecessarias: Int = 0,
    val itemCabeNaFolha: Boolean = true,
    val quantidadeBaseAplicada: Int = 1,
    val precoPorLoteFechado: Boolean = false,
    val quantidadeMinimaAtendida: Boolean = true
)

object CalculadoraItem {

    fun calcular(
        material: Material,
        faixas: List<FaixaPreco>,
        entrada: EntradaItem,
        precoBaseOverride: Double? = null,
        quantidadeBaseOverride: Int? = null,
        quantidadeMinimaOverride: Int? = null
    ): ResultadoItem {
        val precoBase = precoBaseOverride ?: material.precoBase
        val qtdBase = max(1, quantidadeBaseOverride ?: material.quantidadeBase)
        val qtdMinima = max(1, quantidadeMinimaOverride ?: material.quantidadeMinima)

        return when (material.tipo) {
            TipoMaterial.FOLHA_IMPRESSAO -> MotorPorUnidade.calcular(
                material = material,
                faixas = faixas,
                entrada = entrada,
                precoBase = precoBase,
                quantidadeMinima = qtdMinima
            )
            TipoMaterial.ADESIVO -> MotorAdesivo.calcular(
                material = material,
                faixas = faixas,
                entrada = entrada,
                precoBase = precoBase,
                quantidadeMinima = qtdMinima
            )
            TipoMaterial.METRAGEM -> MotorPorArea.calcular(
                faixas = faixas,
                entrada = entrada,
                precoBase = precoBase,
                quantidadeMinima = qtdMinima
            )
            TipoMaterial.LOTE_GRAFICO -> MotorPorLote.calcular(
                faixas = faixas,
                entrada = entrada,
                precoBase = precoBase,
                quantidadeBase = qtdBase,
                quantidadeMinima = qtdMinima
            )
            TipoMaterial.ENCADERNACAO -> MotorEncadernacao.calcular(
                faixas = faixas,
                entrada = entrada,
                precoBase = precoBase,
                quantidadeMinima = qtdMinima
            )
        }
    }
}

object MotorPorUnidade {

    fun calcular(
        material: Material,
        faixas: List<FaixaPreco>,
        entrada: EntradaItem,
        precoBase: Double = material.precoBase,
        quantidadeMinima: Int = material.quantidadeMinima
    ): ResultadoItem {
        val qtd = max(1, entrada.quantidade)

        var itensPorFolha = 0
        var folhasCobradas = qtd
        if (entrada.usarAproveitamentoFolha) {
            val aprov = CalculoAproveitamentoFolha.calcular(
                larguraFolhaCm = material.larguraFolhaCm,
                alturaFolhaCm = material.alturaFolhaCm,
                margemCm = material.margemFolhaCm,
                espacoEntreItensCm = material.espacoEntreItensCm,
                larguraItemCm = entrada.larguraCm,
                alturaItemCm = entrada.alturaCm,
                quantidadeItens = qtd
            )
            if (!aprov.cabeNaFolha) {
                return ResultadoItem(
                    precoUnitarioAplicado = 0.0,
                    descricaoFaixa = "Item não cabe na folha (${material.formato.ifBlank { "padrão" }})",
                    valorBase = 0.0,
                    valorAcabamentos = 0.0,
                    subtotal = 0.0,
                    itensPorFolha = 0,
                    folhasNecessarias = 0,
                    itemCabeNaFolha = false,
                    quantidadeMinimaAtendida = false
                )
            }
            itensPorFolha = aprov.itensPorFolha
            folhasCobradas = aprov.folhasNecessarias
        }

        val faixa = if (entrada.precoPersonalizado == null) {
            SeletorFaixa.selecionar(faixas, folhasCobradas, entrada.cor, entrada.faces)
        } else null

        val precoAplicado = entrada.precoPersonalizado ?: faixa?.precoUnitarioOuFaixa ?: precoBase
        val valorBase = if (faixa?.precoPorLoteFechado == true && entrada.precoPersonalizado == null) {
            faixa.precoUnitarioOuFaixa
        } else {
            folhasCobradas * precoAplicado
        }
        val valorAcab = SeletorFaixa.calcularAcabamentos(entrada.acabamentos, folhasCobradas)

        val rotuloBase = when {
            entrada.precoPersonalizado != null -> "Preço personalizado"
            faixa != null -> SeletorFaixa.formatarRotuloFaixa(faixa, "fls")
            else -> "Unitário (por folha)"
        }
        val descricao = if (entrada.usarAproveitamentoFolha) {
            "$itensPorFolha/folha · $folhasCobradas fls ($rotuloBase)"
        } else {
            rotuloBase
        }

        return ResultadoItem(
            precoUnitarioAplicado = precoAplicado,
            descricaoFaixa = descricao,
            valorBase = valorBase,
            valorAcabamentos = valorAcab,
            subtotal = valorBase + valorAcab,
            itensPorFolha = itensPorFolha,
            folhasNecessarias = if (entrada.usarAproveitamentoFolha) folhasCobradas else qtd,
            itemCabeNaFolha = true,
            precoPorLoteFechado = faixa?.precoPorLoteFechado == true && entrada.precoPersonalizado == null,
            quantidadeMinimaAtendida = folhasCobradas >= quantidadeMinima
        )
    }
}

object MotorAdesivo {

    fun calcular(
        material: Material,
        faixas: List<FaixaPreco>,
        entrada: EntradaItem,
        precoBase: Double = material.precoBase,
        quantidadeMinima: Int = material.quantidadeMinima
    ): ResultadoItem {
        val qtdAdesivos = max(1, entrada.quantidade)
        val aprov = CalculoAproveitamentoFolha.calcular(
            larguraFolhaCm = material.larguraFolhaCm,
            alturaFolhaCm = material.alturaFolhaCm,
            margemCm = material.margemFolhaCm,
            espacoEntreItensCm = material.espacoEntreItensCm,
            larguraItemCm = entrada.larguraCm,
            alturaItemCm = entrada.alturaCm,
            quantidadeItens = qtdAdesivos
        )

        if (!aprov.cabeNaFolha) {
            return ResultadoItem(
                precoUnitarioAplicado = 0.0,
                descricaoFaixa = "Adesivo não cabe na folha (${material.formato.ifBlank { "padrão" }})",
                valorBase = 0.0,
                valorAcabamentos = 0.0,
                subtotal = 0.0,
                itensPorFolha = 0,
                folhasNecessarias = 0,
                itemCabeNaFolha = false,
                quantidadeMinimaAtendida = false
            )
        }

        val folhas = aprov.folhasNecessarias
        val faixa = if (entrada.precoPersonalizado == null) {
            SeletorFaixa.selecionar(faixas, folhas, entrada.cor, faces = null)
        } else null

        val precoFolha = entrada.precoPersonalizado ?: faixa?.precoUnitarioOuFaixa ?: precoBase
        val valorBase = folhas * precoFolha

        val opcoesExtras = buildList {
            entrada.recorte?.let { add(it) }
            addAll(entrada.acabamentos)
        }
        val valorAcab = SeletorFaixa.calcularAcabamentos(opcoesExtras, folhas)

        val rotuloBase = when {
            entrada.precoPersonalizado != null -> "Preço personalizado"
            faixa != null -> SeletorFaixa.formatarRotuloFaixa(faixa, "fls")
            else -> "Por folha"
        }
        val descricao = "${aprov.itensPorFolha}/folha · $folhas fls ($rotuloBase)"

        return ResultadoItem(
            precoUnitarioAplicado = precoFolha,
            descricaoFaixa = descricao,
            valorBase = valorBase,
            valorAcabamentos = valorAcab,
            subtotal = valorBase + valorAcab,
            itensPorFolha = aprov.itensPorFolha,
            folhasNecessarias = folhas,
            itemCabeNaFolha = true,
            quantidadeMinimaAtendida = folhas >= quantidadeMinima
        )
    }
}

object MotorPorArea {

    fun calcular(
        faixas: List<FaixaPreco>,
        entrada: EntradaItem,
        precoBase: Double,
        quantidadeMinima: Int
    ): ResultadoItem {
        val qtd = max(1, entrada.quantidade)
        val areaM2 = CalculadoraMedidasBanner.calcularAreaM2DeCentimetros(entrada.larguraCm, entrada.alturaCm)
        val faixa = if (entrada.precoPersonalizado == null) {
            SeletorFaixa.selecionar(faixas, qtd)
        } else null

        val precoM2 = entrada.precoPersonalizado ?: faixa?.precoUnitarioOuFaixa ?: precoBase
        val valorBase = areaM2 * precoM2 * qtd
        val valorAcab = SeletorFaixa.calcularAcabamentos(entrada.acabamentos, qtd)

        val descricao = "${formatarDecimal2(areaM2)} m² × Qtd $qtd"

        return ResultadoItem(
            precoUnitarioAplicado = precoM2,
            descricaoFaixa = descricao,
            valorBase = valorBase,
            valorAcabamentos = valorAcab,
            subtotal = valorBase + valorAcab,
            areaM2 = areaM2,
            quantidadeMinimaAtendida = qtd >= quantidadeMinima
        )
    }

    private fun formatarDecimal2(valor: Double): String {
        val arredondado = round(valor * 100.0).toLong()
        val inteiro = arredondado / 100
        val decimal = abs(arredondado % 100).toString().padStart(2, '0')
        return "$inteiro,$decimal"
    }
}

object MotorPorLote {

    fun calcular(
        faixas: List<FaixaPreco>,
        entrada: EntradaItem,
        precoBase: Double,
        quantidadeBase: Int,
        quantidadeMinima: Int
    ): ResultadoItem {
        val qtd = max(1, entrada.quantidade)
        val base = max(1, quantidadeBase)

        val faixa = if (entrada.precoPersonalizado == null) {
            SeletorFaixa.selecionar(faixas, qtd, cor = null, faces = entrada.faces)
        } else null

        val precoAplicado: Double
        val valorBase: Double
        val descricao: String
        val loteFechado: Boolean

        if (faixa != null) {
            precoAplicado = faixa.precoUnitarioOuFaixa
            loteFechado = faixa.precoPorLoteFechado
            valorBase = if (loteFechado) precoAplicado else qtd * precoAplicado
            descricao = SeletorFaixa.formatarRotuloFaixa(faixa, "un")
        } else {
            precoAplicado = entrada.precoPersonalizado ?: precoBase
            loteFechado = false
            if (base > 1) {
                val lotes = ceil(qtd.toDouble() / base.toDouble()).toInt()
                valorBase = lotes * precoAplicado
                descricao = "$lotes lote(s) de $base un"
            } else {
                valorBase = qtd * precoAplicado
                descricao = "Unitário (Qtd base 1)"
            }
        }

        val valorAcab = SeletorFaixa.calcularAcabamentos(entrada.acabamentos, qtd)

        return ResultadoItem(
            precoUnitarioAplicado = precoAplicado,
            descricaoFaixa = descricao,
            valorBase = valorBase,
            valorAcabamentos = valorAcab,
            subtotal = valorBase + valorAcab,
            quantidadeBaseAplicada = base,
            precoPorLoteFechado = loteFechado,
            quantidadeMinimaAtendida = qtd >= quantidadeMinima
        )
    }
}

object MotorEncadernacao {

    fun calcular(
        faixas: List<FaixaPreco>,
        entrada: EntradaItem,
        precoBase: Double,
        quantidadeMinima: Int
    ): ResultadoItem {
        val qtd = max(1, entrada.quantidade)
        val paginas = max(1, entrada.paginas)
        val totalPaginas = paginas * qtd

        val faixa = if (entrada.precoPersonalizado == null) {
            SeletorFaixa.selecionar(faixas, totalPaginas, entrada.cor, entrada.faces)
        } else null

        val precoPagina = entrada.precoPersonalizado ?: faixa?.precoUnitarioOuFaixa ?: precoBase
        val valorBase = totalPaginas * precoPagina
        val valorAcab = SeletorFaixa.calcularAcabamentos(entrada.acabamentos, qtd)

        val rotuloBase = when {
            entrada.precoPersonalizado != null -> "Preço personalizado"
            faixa != null -> SeletorFaixa.formatarRotuloFaixa(faixa, "págs")
            else -> "Por página"
        }
        val descricao = "$paginas págs × $qtd un ($rotuloBase)"

        return ResultadoItem(
            precoUnitarioAplicado = precoPagina,
            descricaoFaixa = descricao,
            valorBase = valorBase,
            valorAcabamentos = valorAcab,
            subtotal = valorBase + valorAcab,
            quantidadeMinimaAtendida = qtd >= quantidadeMinima
        )
    }
}
