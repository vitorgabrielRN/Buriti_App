package br.com.grafica.calculadora.dominio.calculo

import br.com.grafica.calculadora.dominio.modelo.MetodoEntrega
import br.com.grafica.calculadora.dominio.modelo.PrioridadePrazo
import br.com.grafica.calculadora.dominio.modelo.TaxaAdicional
import br.com.grafica.calculadora.dominio.modelo.TipoTaxa
import kotlin.math.max

data class ResultadoTaxas(
    val diasProducaoNormal: Int,
    val diasProducaoEfetivo: Int,
    val prioridadeResolvida: PrioridadePrazo,
    val rotuloTaxaUrgencia: String?,
    val valorTaxaUrgencia: Double,
    val valorTaxaEntrega: Double,
    val valorAdicionalNoturno: Double
) {
    val totalTaxas: Double
        get() = valorTaxaUrgencia + valorTaxaEntrega + valorAdicionalNoturno
}

/**
 * Regras puras para cálculo de prazos efetivos e taxas adicionais configuráveis.
 * Sem valores fixos no código: se uma taxa não estiver cadastrada, o valor aplicado é 0.0.
 */
object CalculadoraTaxas {

    fun calcularDiasEfetivo(
        diasNormal: Int,
        prioridadePrazo: PrioridadePrazo,
        prazoSolicitadoDias: Int?
    ): Int = prazoSolicitadoDias ?: when (prioridadePrazo) {
        PrioridadePrazo.EMERGENCIA -> 0
        PrioridadePrazo.URGENCIA -> max(1, diasNormal - 1)
        PrioridadePrazo.NORMAL -> diasNormal
    }

    fun calcular(
        subtotalItens: Double,
        diasNormal: Int,
        taxas: List<TaxaAdicional>,
        metodoEntrega: MetodoEntrega,
        prazoSolicitadoDias: Int?,
        prioridadePrazo: PrioridadePrazo,
        aplicarAdicionalNoturno: Boolean
    ): ResultadoTaxas {
        val diasEfetivo = calcularDiasEfetivo(diasNormal, prioridadePrazo, prazoSolicitadoDias)
        val taxaUrgencia = taxas.firstOrNull { it.tipoTaxa == TipoTaxa.URGENCIA }
        val taxaEmergencia = taxas.firstOrNull { it.tipoTaxa == TipoTaxa.EMERGENCIA }

        val prioridadeResolvida = when {
            prioridadePrazo != PrioridadePrazo.NORMAL -> prioridadePrazo
            prazoSolicitadoDias != null && prazoSolicitadoDias < diasNormal -> {
                val limiteEmergencia = taxaEmergencia?.prazoLimiteDias ?: 0
                if (prazoSolicitadoDias <= limiteEmergencia) PrioridadePrazo.EMERGENCIA
                else PrioridadePrazo.URGENCIA
            }
            else -> PrioridadePrazo.NORMAL
        }

        val (rotuloUrgencia, valorUrgencia) = when (prioridadeResolvida) {
            PrioridadePrazo.URGENCIA -> resolverRotuloEValor(taxaUrgencia, subtotalItens)
            PrioridadePrazo.EMERGENCIA -> resolverRotuloEValor(taxaEmergencia, subtotalItens)
            PrioridadePrazo.NORMAL -> null to 0.0
        }

        val taxaEntrega = taxas.firstOrNull { it.tipoTaxa == TipoTaxa.ENTREGA }
        val valorEntrega = if (metodoEntrega == MetodoEntrega.ENTREGA && taxaEntrega != null) {
            calcularValorTaxa(taxaEntrega, subtotalItens)
        } else 0.0

        val taxaNoturna = taxas.firstOrNull { it.tipoTaxa == TipoTaxa.ADICIONAL_NOTURNO }
        val valorNoturno = if (aplicarAdicionalNoturno && taxaNoturna != null) {
            calcularValorTaxa(taxaNoturna, subtotalItens)
        } else 0.0

        return ResultadoTaxas(
            diasProducaoNormal = diasNormal,
            diasProducaoEfetivo = diasEfetivo,
            prioridadeResolvida = prioridadeResolvida,
            rotuloTaxaUrgencia = rotuloUrgencia,
            valorTaxaUrgencia = valorUrgencia,
            valorTaxaEntrega = valorEntrega,
            valorAdicionalNoturno = valorNoturno
        )
    }

    private fun resolverRotuloEValor(
        taxa: TaxaAdicional?,
        subtotal: Double
    ): Pair<String?, Double> {
        if (taxa == null) return null to 0.0
        val valor = calcularValorTaxa(taxa, subtotal)
        val sufixo = if (taxa.emPercentual) " (${taxa.valor.toInt()}%)" else ""
        return "${taxa.nome}$sufixo" to valor
    }

    fun calcularValorTaxa(taxa: TaxaAdicional, subtotal: Double): Double {
        if (!taxa.valor.isFinite() || taxa.valor <= 0.0) return 0.0
        return if (taxa.emPercentual) {
            max(0.0, subtotal) * (taxa.valor / 100.0)
        } else {
            taxa.valor
        }
    }
}
