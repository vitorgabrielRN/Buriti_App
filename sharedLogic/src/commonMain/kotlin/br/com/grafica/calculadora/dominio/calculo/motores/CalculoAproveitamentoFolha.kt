package br.com.grafica.calculadora.dominio.calculo.motores

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

data class ResultadoAproveitamento(
    val itensPorFolha: Int,
    val folhasNecessarias: Int,
    val cabeNaFolha: Boolean,
    val rotacionado: Boolean
)

/**
 * Calcula quantos itens retangulares (adesivos, tags, cartões) cabem em uma folha,
 * considerando margens, espaço entre itens e rotação de 90° para máximo aproveitamento.
 */
object CalculoAproveitamentoFolha {

    private const val EPSILON = 1e-9

    fun calcular(
        larguraFolhaCm: Double,
        alturaFolhaCm: Double,
        margemCm: Double,
        espacoEntreItensCm: Double,
        larguraItemCm: Double,
        alturaItemCm: Double,
        quantidadeItens: Int
    ): ResultadoAproveitamento {
        if (
            !larguraFolhaCm.isFinite() || !alturaFolhaCm.isFinite() ||
            !larguraItemCm.isFinite() || !alturaItemCm.isFinite() ||
            larguraItemCm <= 0.0 || alturaItemCm <= 0.0
        ) {
            return ResultadoAproveitamento(0, 0, cabeNaFolha = false, rotacionado = false)
        }

        val margemSegura = if (margemCm.isFinite() && margemCm >= 0.0) margemCm else 0.0
        val espacoSeguro = if (espacoEntreItensCm.isFinite() && espacoEntreItensCm >= 0.0) espacoEntreItensCm else 0.0

        val larguraUtil = larguraFolhaCm - (2.0 * margemSegura)
        val alturaUtil = alturaFolhaCm - (2.0 * margemSegura)
        if (larguraUtil <= 0.0 || alturaUtil <= 0.0) {
            return ResultadoAproveitamento(0, 0, cabeNaFolha = false, rotacionado = false)
        }

        val normal = cabemNaDimensao(larguraUtil, larguraItemCm, espacoSeguro) *
            cabemNaDimensao(alturaUtil, alturaItemCm, espacoSeguro)

        val rotacionado = cabemNaDimensao(larguraUtil, alturaItemCm, espacoSeguro) *
            cabemNaDimensao(alturaUtil, larguraItemCm, espacoSeguro)

        val melhorPorFolha = max(normal, rotacionado)
        if (melhorPorFolha <= 0) {
            return ResultadoAproveitamento(0, 0, cabeNaFolha = false, rotacionado = false)
        }

        val qtdSegura = max(1, quantidadeItens)
        val folhas = ceil(qtdSegura.toDouble() / melhorPorFolha.toDouble()).toInt()

        return ResultadoAproveitamento(
            itensPorFolha = melhorPorFolha,
            folhasNecessarias = folhas,
            cabeNaFolha = true,
            rotacionado = rotacionado > normal
        )
    }

    private fun cabemNaDimensao(areaUtil: Double, tamanhoItem: Double, espaco: Double): Int {
        if (tamanhoItem > areaUtil + EPSILON) return 0
        return floor((areaUtil + espaco + EPSILON) / (tamanhoItem + espaco)).toInt().coerceAtLeast(0)
    }
}
