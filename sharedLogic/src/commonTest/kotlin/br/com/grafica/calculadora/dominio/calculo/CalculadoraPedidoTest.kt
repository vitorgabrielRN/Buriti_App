package br.com.grafica.calculadora.dominio.calculo

import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals

class CalculadoraPedidoTest {

    private fun assertAproximado(esperado: Double, atual: Double, delta: Double = 0.0001) {
        val diferenca = abs(esperado - atual)
        assertEquals(
            true,
            diferenca <= delta,
            "Esperado $esperado (±$delta), mas foi $atual"
        )
    }

    @Test
    fun recalculaPedidoDeBannerEmCentimetrosComTaxas() {
        val resultado = CalculadoraPedido.recalcular(
            tipoMaterial = TipoMaterial.METRAGEM,
            quantidadeTexto = "2",
            precoUnitarioTexto = "60,00",
            taxasTexto = "15,50",
            larguraCmTexto = "90",
            alturaCmTexto = "120"
        )

        assertAproximado(0.90, resultado.larguraMetros)
        assertAproximado(1.20, resultado.alturaMetros)
        assertAproximado(1.08, resultado.areaM2)
        // 1.08 * 60 * 2 = 129.60
        assertAproximado(129.60, resultado.subtotalItens)
        assertAproximado(145.10, resultado.totalFinal)
    }

    @Test
    fun recalculaPedidoUnitarioComEntradasVaziasOuInvalidas() {
        val resultado = CalculadoraPedido.recalcular(
            tipoMaterial = TipoMaterial.FOLHA_IMPRESSAO,
            quantidadeTexto = "",
            precoUnitarioTexto = "25,50",
            taxasTexto = "abc"
        )

        assertEquals(1, resultado.quantidade)
        assertAproximado(25.50, resultado.subtotalItens)
        assertAproximado(0.0, resultado.taxas)
        assertAproximado(25.50, resultado.totalFinal)
    }

    @Test
    fun recalculaPedidoLote100Corretamente() {
        val resultado = CalculadoraPedido.recalcular(
            tipoMaterial = TipoMaterial.LOTE_GRAFICO,
            quantidadeTexto = "500",
            precoUnitarioTexto = "65.0",
            taxasTexto = "10.0",
            quantidadeBaseAplicada = 100
        )

        // (500 / 100) * 65 = 325.0 + 10.0 = 335.0
        assertAproximado(325.0, resultado.subtotalItens)
        assertAproximado(335.0, resultado.totalFinal)
    }
}
