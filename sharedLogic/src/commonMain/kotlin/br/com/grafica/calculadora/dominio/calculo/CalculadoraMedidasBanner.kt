package br.com.grafica.calculadora.dominio.calculo

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.round

/**
 * Regras puras de conversão e cálculo de área para produtos vendidos por m² (ex: banners).
 * A entrada da UI é sempre em centímetros (cm); a conversão para metros ocorre somente aqui.
 */
object CalculadoraMedidasBanner {

    private const val CM_POR_METRO = 100.0

    /**
     * Faz o parsing seguro de um texto numérico (aceita vírgula ou ponto).
     * Entradas vazias, inválidas ou negativas retornam 0.0.
     */
    fun parsearCentimetros(texto: String): Double {
        val normalizado = texto.trim().replace(',', '.')
        val valor = normalizado.toDoubleOrNull() ?: return 0.0
        return if (valor.isFinite() && valor > 0.0) valor else 0.0
    }

    /** Converte centímetros em metros (`cm / 100.0`), garantindo valor não negativo. */
    fun centimetrosParaMetros(centimetros: Double): Double {
        if (!centimetros.isFinite() || centimetros <= 0.0) return 0.0
        return centimetros / CM_POR_METRO
    }

    /** Converte texto em centímetros diretamente para metros. */
    fun textoCentimetrosParaMetros(texto: String): Double =
        centimetrosParaMetros(parsearCentimetros(texto))

    /** Calcula a área em m² a partir de largura e altura em metros. */
    fun calcularAreaM2DeMetros(larguraMetros: Double, alturaMetros: Double): Double {
        val l = if (larguraMetros.isFinite()) max(0.0, larguraMetros) else 0.0
        val a = if (alturaMetros.isFinite()) max(0.0, alturaMetros) else 0.0
        return l * a
    }

    /** Calcula a área em m² a partir de largura e altura em centímetros. */
    fun calcularAreaM2DeCentimetros(larguraCm: Double, alturaCm: Double): Double =
        calcularAreaM2DeMetros(
            larguraMetros = centimetrosParaMetros(larguraCm),
            alturaMetros = centimetrosParaMetros(alturaCm)
        )

    /** Calcula a área em m² diretamente a partir dos textos digitados em centímetros. */
    fun calcularAreaM2DeTextosCm(larguraCmTexto: String, alturaCmTexto: String): Double =
        calcularAreaM2DeCentimetros(
            larguraCm = parsearCentimetros(larguraCmTexto),
            alturaCm = parsearCentimetros(alturaCmTexto)
        )

    /** Calcula o subtotal de um item por m² a partir das dimensões em centímetros. */
    fun calcularSubtotalPorCm(
        larguraCm: Double,
        alturaCm: Double,
        precoPorM2: Double,
        quantidade: Int
    ): Double {
        val area = calcularAreaM2DeCentimetros(larguraCm, alturaCm)
        val precoSeguro = if (precoPorM2.isFinite()) max(0.0, precoPorM2) else 0.0
        val qtdSegura = max(1, quantidade)
        return area * precoSeguro * qtdSegura
    }

    /**
     * Converte metros (armazenados em pedidos salvos) para texto em centímetros para exibição/edição.
     * Ex: 0.90 -> "90", 1.20 -> "120", 0.905 -> "90.5".
     */
    fun metrosParaCentimetrosTexto(metros: Double, padrao: String = "100"): String {
        if (!metros.isFinite() || metros <= 0.0) return padrao
        val cm = round(metros * CM_POR_METRO * 100.0) / 100.0
        val inteiro = cm.toLong()
        return if (abs(cm - inteiro) < 0.0001) {
            inteiro.toString()
        } else {
            cm.toString()
        }
    }
}
