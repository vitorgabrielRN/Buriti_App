package br.com.grafica.calculadora.dominio.calculo

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals

class CalculadoraMedidasBannerTest {

    private fun assertAproximado(esperado: Double, atual: Double, delta: Double = 0.0001) {
        val diferenca = abs(esperado - atual)
        assertEquals(
            true,
            diferenca <= delta,
            "Esperado $esperado (±$delta), mas foi $atual"
        )
    }

    @Test
    fun banner90Por120CmDeveResultarEm1Ponto08M2() {
        val area = CalculadoraMedidasBanner.calcularAreaM2DeTextosCm("90", "120")
        assertAproximado(1.08, area)
    }

    @Test
    fun converteCentimetrosParaMetrosCorretamente() {
        assertAproximado(0.90, CalculadoraMedidasBanner.centimetrosParaMetros(90.0))
        assertAproximado(1.20, CalculadoraMedidasBanner.centimetrosParaMetros(120.0))
        assertAproximado(0.0, CalculadoraMedidasBanner.centimetrosParaMetros(0.0))
        assertAproximado(0.0, CalculadoraMedidasBanner.centimetrosParaMetros(-50.0))
    }

    @Test
    fun aceitaValoresQuebradosComVirgulaEPonto() {
        val areaVirgula = CalculadoraMedidasBanner.calcularAreaM2DeTextosCm("90,5", "120,5")
        val areaPonto = CalculadoraMedidasBanner.calcularAreaM2DeTextosCm("90.5", "120.5")
        assertAproximado(1.090525, areaVirgula, delta = 0.00001)
        assertAproximado(areaPonto, areaVirgula, delta = 0.00001)
    }

    @Test
    fun trataEntradasVaziasZeroNegativasEInvalidasComSeguranca() {
        assertEquals(0.0, CalculadoraMedidasBanner.calcularAreaM2DeTextosCm("", "120"))
        assertEquals(0.0, CalculadoraMedidasBanner.calcularAreaM2DeTextosCm("90", ""))
        assertEquals(0.0, CalculadoraMedidasBanner.calcularAreaM2DeTextosCm("0", "120"))
        assertEquals(0.0, CalculadoraMedidasBanner.calcularAreaM2DeTextosCm("abc", "120"))
        assertEquals(0.0, CalculadoraMedidasBanner.calcularAreaM2DeTextosCm("-90", "120"))
        assertEquals(0.0, CalculadoraMedidasBanner.parsearCentimetros("   "))
    }

    @Test
    fun calculaSubtotalDeBannerEmCentimetros() {
        // 90x120 cm = 1.08 m², R$ 50/m², 2 unidades -> R$ 108.00
        val subtotal = CalculadoraMedidasBanner.calcularSubtotalPorCm(
            larguraCm = 90.0,
            alturaCm = 120.0,
            precoPorM2 = 50.0,
            quantidade = 2
        )
        assertAproximado(108.0, subtotal)
    }

    @Test
    fun converteMetrosParaTextoCentimetrosNaEdicao() {
        assertEquals("90", CalculadoraMedidasBanner.metrosParaCentimetrosTexto(0.90))
        assertEquals("120", CalculadoraMedidasBanner.metrosParaCentimetrosTexto(1.20))
        assertEquals("90.5", CalculadoraMedidasBanner.metrosParaCentimetrosTexto(0.905))
        assertEquals("100", CalculadoraMedidasBanner.metrosParaCentimetrosTexto(0.0))
        assertEquals("100", CalculadoraMedidasBanner.metrosParaCentimetrosTexto(-1.0))
    }
}
