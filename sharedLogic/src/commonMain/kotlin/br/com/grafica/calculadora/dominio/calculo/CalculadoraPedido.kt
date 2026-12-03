package br.com.grafica.calculadora.dominio.calculo

import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import kotlin.math.ceil
import kotlin.math.max

data class ResultadoCalculoPedido(
    val quantidade: Int,
    val precoUnitario: Double,
    val taxas: Double,
    val larguraCm: Double,
    val alturaCm: Double,
    val areaM2: Double,
    val subtotalItens: Double,
    val totalFinal: Double
) {
    val larguraMetros: Double get() = larguraCm / 100.0
    val alturaMetros: Double get() = alturaCm / 100.0
}

/**
 * Regras puras para recálculo de pedido durante edição manual.
 */
object CalculadoraPedido {

    fun parsearDecimalSeguro(texto: String): Double {
        val valor = texto.trim().replace(',', '.').toDoubleOrNull() ?: return 0.0
        return if (valor.isFinite() && valor >= 0.0) valor else 0.0
    }

    fun recalcular(
        tipoMaterial: TipoMaterial,
        quantidadeTexto: String,
        precoUnitarioTexto: String,
        taxasTexto: String,
        larguraCmTexto: String = "",
        alturaCmTexto: String = "",
        paginasTexto: String = "",
        folhasNecessarias: Int = 0,
        quantidadeBaseAplicada: Int = 1,
        precoPorLoteFechado: Boolean = false,
        valorAcabamentos: Double = 0.0
    ): ResultadoCalculoPedido {
        val qtd = max(1, quantidadeTexto.trim().toIntOrNull() ?: 1)
        val precoUnitario = parsearDecimalSeguro(precoUnitarioTexto)
        val taxas = parsearDecimalSeguro(taxasTexto)
        val acabamentosSeguro = if (valorAcabamentos.isFinite() && valorAcabamentos >= 0.0) valorAcabamentos else 0.0

        val larguraCm: Double
        val alturaCm: Double
        val areaM2: Double
        val valorBase: Double

        when (tipoMaterial) {
            TipoMaterial.METRAGEM -> {
                larguraCm = CalculadoraMedidasBanner.parsearCentimetros(larguraCmTexto)
                alturaCm = CalculadoraMedidasBanner.parsearCentimetros(alturaCmTexto)
                areaM2 = CalculadoraMedidasBanner.calcularAreaM2DeCentimetros(larguraCm, alturaCm)
                valorBase = areaM2 * precoUnitario * qtd
            }

            TipoMaterial.ADESIVO -> {
                larguraCm = CalculadoraMedidasBanner.parsearCentimetros(larguraCmTexto)
                alturaCm = CalculadoraMedidasBanner.parsearCentimetros(alturaCmTexto)
                areaM2 = 0.0
                val folhas = if (folhasNecessarias > 0) folhasNecessarias else qtd
                valorBase = folhas * precoUnitario
            }

            TipoMaterial.ENCADERNACAO -> {
                larguraCm = 0.0
                alturaCm = 0.0
                areaM2 = 0.0
                val paginas = max(1, paginasTexto.trim().toIntOrNull() ?: 1)
                valorBase = paginas * qtd * precoUnitario
            }

            TipoMaterial.LOTE_GRAFICO -> {
                larguraCm = 0.0
                alturaCm = 0.0
                areaM2 = 0.0
                val base = max(1, quantidadeBaseAplicada)
                valorBase = when {
                    precoPorLoteFechado -> precoUnitario
                    base > 1 -> ceil(qtd.toDouble() / base.toDouble()).toInt() * precoUnitario
                    else -> qtd * precoUnitario
                }
            }

            TipoMaterial.FOLHA_IMPRESSAO -> {
                larguraCm = 0.0
                alturaCm = 0.0
                areaM2 = 0.0
                val folhas = if (folhasNecessarias > 0) folhasNecessarias else qtd
                valorBase = if (precoPorLoteFechado) precoUnitario else folhas * precoUnitario
            }
        }

        val subtotal = valorBase + acabamentosSeguro

        return ResultadoCalculoPedido(
            quantidade = qtd,
            precoUnitario = precoUnitario,
            taxas = taxas,
            larguraCm = larguraCm,
            alturaCm = alturaCm,
            areaM2 = areaM2,
            subtotalItens = subtotal,
            totalFinal = subtotal + taxas
        )
    }
}
