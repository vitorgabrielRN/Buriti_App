package br.com.grafica.calculadora.dominio.calculo

import br.com.grafica.calculadora.dominio.calculo.motores.EntradaItem
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.MetodoEntrega
import br.com.grafica.calculadora.dominio.modelo.PrioridadePrazo
import br.com.grafica.calculadora.dominio.modelo.TaxaAdicional
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.dominio.modelo.TipoTaxa
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalculadoraOrcamentoTest {

    private val taxasPadrao = listOf(
        TaxaAdicional(id = 1, tipoTaxa = TipoTaxa.URGENCIA, nome = "Taxa de Urgência", valor = 20.0, emPercentual = true, prazoLimiteDias = 2),
        TaxaAdicional(id = 2, tipoTaxa = TipoTaxa.EMERGENCIA, nome = "Taxa de Emergência", valor = 40.0, emPercentual = true, prazoLimiteDias = 0),
        TaxaAdicional(id = 3, tipoTaxa = TipoTaxa.ENTREGA, nome = "Taxa de Entrega", valor = 15.0, emPercentual = false),
        TaxaAdicional(id = 4, tipoTaxa = TipoTaxa.ADICIONAL_NOTURNO, nome = "Adicional Noturno", valor = 15.0, emPercentual = false, aplicarAposHora = 18)
    )

    private fun assertAproximado(esperado: Double, atual: Double, delta: Double = 0.001) {
        assertTrue(abs(esperado - atual) <= delta, "Esperado $esperado (±$delta), mas foi $atual")
    }

    @Test
    fun taxasAusentesRetornamZeroSemHardcode() {
        val res = CalculadoraTaxas.calcular(
            subtotalItens = 100.0,
            diasNormal = 3,
            taxas = emptyList(),
            metodoEntrega = MetodoEntrega.ENTREGA,
            prazoSolicitadoDias = 0,
            prioridadePrazo = PrioridadePrazo.EMERGENCIA,
            aplicarAdicionalNoturno = true
        )

        assertNull(res.rotuloTaxaUrgencia)
        assertAproximado(0.0, res.valorTaxaUrgencia)
        assertAproximado(0.0, res.valorTaxaEntrega)
        assertAproximado(0.0, res.valorAdicionalNoturno)
        assertAproximado(0.0, res.totalTaxas)
    }

    @Test
    fun geraOrcamentoCompletoComTaxasSeparadas() {
        val material = Material(
            id = 1,
            nome = "Sulfite A4 75g",
            tipo = TipoMaterial.FOLHA_IMPRESSAO,
            papel = "Sulfite",
            gramatura = "75g",
            formato = "A4",
            precoBase = 1.00,
            diasProducao = 2
        )

        val orc = CalculadoraOrcamento.gerar(
            material = material,
            opcaoSelecionada = null,
            faixas = emptyList(),
            taxas = taxasPadrao,
            entrada = EntradaItem(quantidade = 100, cor = CorImpressao.PB, faces = Faces.FRENTE),
            metodoEntrega = MetodoEntrega.ENTREGA,
            dataEntregaPrevista = "10/12",
            prazoProducaoSolicitadoDias = null,
            prioridadePrazo = PrioridadePrazo.URGENCIA,
            aplicarAdicionalNoturno = true
        )

        assertAproximado(100.0, orc.subtotalItens)
        assertAproximado(20.0, orc.valorTaxaUrgencia)
        assertAproximado(15.0, orc.valorTaxaEntrega)
        assertAproximado(15.0, orc.valorAdicionalNoturno)
        assertAproximado(50.0, orc.totalTaxasAdicionais)
        assertAproximado(150.0, orc.valorTotalFinal)
        assertEquals("Preto e branco", orc.corEspecificacao)
        assertEquals("Somente frente", orc.facesEspecificacao)
    }
}
