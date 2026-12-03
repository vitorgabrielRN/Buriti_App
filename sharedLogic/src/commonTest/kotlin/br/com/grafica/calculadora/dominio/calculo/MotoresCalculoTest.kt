package br.com.grafica.calculadora.dominio.calculo

import br.com.grafica.calculadora.dominio.calculo.motores.CalculadoraItem
import br.com.grafica.calculadora.dominio.calculo.motores.CalculoAproveitamentoFolha
import br.com.grafica.calculadora.dominio.calculo.motores.EntradaItem
import br.com.grafica.calculadora.dominio.calculo.motores.SeletorFaixa
import br.com.grafica.calculadora.dominio.modelo.CobrancaAcabamento
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.OpcaoAcabamento
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MotoresCalculoTest {

    private fun assertAproximado(esperado: Double, atual: Double, delta: Double = 0.001) {
        assertTrue(abs(esperado - atual) <= delta, "Esperado $esperado (±$delta), mas foi $atual")
    }

    @Test
    fun aproveitamentoFolhaA4SemEspaco() {
        // A4 (21 x 29.7), margem 0.5 -> útil 20 x 28.7
        val r1 = CalculoAproveitamentoFolha.calcular(21.0, 29.7, 0.5, 0.0, 3.0, 3.0, 100)
        assertTrue(r1.cabeNaFolha)
        assertEquals(54, r1.itensPorFolha) // 6 x 9
        assertEquals(2, r1.folhasNecessarias)

        val r2 = CalculoAproveitamentoFolha.calcular(21.0, 29.7, 0.5, 0.0, 20.0, 20.0, 50)
        assertTrue(r2.cabeNaFolha)
        assertEquals(1, r2.itensPorFolha)
        assertEquals(50, r2.folhasNecessarias)

        // 5 x 8 cm: normal = 4x3 = 12; rotacionado (8x5) = 2x5 = 10 -> normal vence com 12
        // 8 x 5 cm: normal = 2x5 = 10; rotacionado = 4x3 = 12 -> rotacionado vence com 12
        val r3 = CalculoAproveitamentoFolha.calcular(21.0, 29.7, 0.5, 0.0, 8.0, 5.0, 30)
        assertTrue(r3.cabeNaFolha)
        assertEquals(12, r3.itensPorFolha)
        assertTrue(r3.rotacionado)
        assertEquals(3, r3.folhasNecessarias)
    }

    @Test
    fun aproveitamentoFolhaItemMaiorQueFolhaRetornaFalso() {
        val r = CalculoAproveitamentoFolha.calcular(21.0, 29.7, 0.5, 0.2, 35.0, 10.0, 10)
        assertFalse(r.cabeNaFolha)
        assertEquals(0, r.itensPorFolha)
        assertEquals(0, r.folhasNecessarias)
    }

    @Test
    fun seletorFaixaPriorizaEspecificidadeCorEFaces() {
        val faixas = listOf(
            FaixaPreco(id = 1, materialId = 1, quantidadeMinima = 1, quantidadeMaxima = 10, cor = null, faces = null, precoUnitarioOuFaixa = 1.00),
            FaixaPreco(id = 2, materialId = 1, quantidadeMinima = 1, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, faces = null, precoUnitarioOuFaixa = 2.00),
            FaixaPreco(id = 3, materialId = 1, quantidadeMinima = 1, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 3.50)
        )

        val selecionada = SeletorFaixa.selecionar(faixas, 5, CorImpressao.COLORIDO, Faces.FRENTE_VERSO)
        assertEquals(3L, selecionada?.id)

        val selecionadaSoCor = SeletorFaixa.selecionar(faixas, 5, CorImpressao.COLORIDO, Faces.FRENTE)
        assertEquals(2L, selecionadaSoCor?.id)

        val selecionadaGenerica = SeletorFaixa.selecionar(faixas, 5, CorImpressao.PB, Faces.FRENTE)
        assertEquals(1L, selecionadaGenerica?.id)
    }

    @Test
    fun motorAdesivoCobraPorFolhaComFaixaERecorteEspecial() {
        val material = Material(
            id = 10,
            nome = "Adesivo A4 Glossy",
            tipo = TipoMaterial.ADESIVO,
            formato = "A4",
            larguraFolhaCm = 21.0,
            alturaFolhaCm = 29.7,
            margemFolhaCm = 0.5,
            espacoEntreItensCm = 0.0,
            precoBase = 6.00
        )
        val faixas = listOf(
            FaixaPreco(id = 1, materialId = 10, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 6.00),
            FaixaPreco(id = 2, materialId = 10, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 5.00),
            FaixaPreco(id = 3, materialId = 10, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 4.00)
        )
        val recorteEspecial = OpcaoAcabamento("Recorte especial", 2.00, CobrancaAcabamento.POR_UNIDADE)

        // 20x20 cm -> 1 por folha -> 50 folhas -> faixa >10 (R$ 4,00/fl) + recorte R$ 2,00/fl = R$ 300,00
        val res = CalculadoraItem.calcular(
            material = material,
            faixas = faixas,
            entrada = EntradaItem(
                quantidade = 50,
                cor = CorImpressao.COLORIDO,
                recorte = recorteEspecial,
                larguraCm = 20.0,
                alturaCm = 20.0
            )
        )

        assertTrue(res.itemCabeNaFolha)
        assertEquals(1, res.itensPorFolha)
        assertEquals(50, res.folhasNecessarias)
        assertAproximado(4.00, res.precoUnitarioAplicado)
        assertAproximado(200.00, res.valorBase)
        assertAproximado(100.00, res.valorAcabamentos)
        assertAproximado(300.00, res.subtotal)
    }

    @Test
    fun motorFolhaImpressaoComAcabamentosPorUnidadeEPorPedido() {
        val material = Material(
            id = 1,
            nome = "Sulfite A4 75g",
            tipo = TipoMaterial.FOLHA_IMPRESSAO,
            precoBase = 1.00
        )
        val faixas = listOf(
            FaixaPreco(id = 1, materialId = 1, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 2.50),
            FaixaPreco(id = 2, materialId = 1, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 2.00)
        )
        val plastificacao = OpcaoAcabamento("Plastificação", 3.00, CobrancaAcabamento.POR_UNIDADE)
        val dobra = OpcaoAcabamento("Setup dobra", 5.00, CobrancaAcabamento.POR_PEDIDO)

        val res = CalculadoraItem.calcular(
            material = material,
            faixas = faixas,
            entrada = EntradaItem(
                quantidade = 7,
                cor = CorImpressao.COLORIDO,
                faces = Faces.FRENTE_VERSO,
                acabamentos = listOf(plastificacao, dobra)
            )
        )

        assertAproximado(2.00, res.precoUnitarioAplicado)
        assertAproximado(14.00, res.valorBase)
        assertAproximado(26.00, res.valorAcabamentos) // 7*3 + 5
        assertAproximado(40.00, res.subtotal)
    }

    @Test
    fun motorPorAreaBanner90x120() {
        val material = Material(
            id = 20,
            nome = "Lona 440g",
            tipo = TipoMaterial.METRAGEM,
            precoBase = 60.0
        )
        val res = CalculadoraItem.calcular(
            material = material,
            faixas = emptyList(),
            entrada = EntradaItem(quantidade = 2, larguraCm = 90.0, alturaCm = 120.0)
        )

        assertAproximado(1.08, res.areaM2)
        assertAproximado(129.60, res.subtotal)
    }

    @Test
    fun motorPorLoteFechadoEArredondamentoDeLotes() {
        val material = Material(
            id = 30,
            nome = "Cartão de Visita",
            tipo = TipoMaterial.LOTE_GRAFICO,
            precoBase = 65.0,
            quantidadeBase = 100
        )
        // Sem faixa: 250 un com lote base 100 -> 3 lotes * 65 = 195
        val resBase = CalculadoraItem.calcular(
            material = material,
            faixas = emptyList(),
            entrada = EntradaItem(quantidade = 250)
        )
        assertAproximado(195.0, resBase.subtotal)

        // Com faixa lote fechado
        val faixaLote = FaixaPreco(
            id = 1,
            materialId = 30,
            quantidadeMinima = 500,
            quantidadeMaxima = 1000,
            precoUnitarioOuFaixa = 120.0,
            precoPorLoteFechado = true
        )
        val resLote = CalculadoraItem.calcular(
            material = material,
            faixas = listOf(faixaLote),
            entrada = EntradaItem(quantidade = 500)
        )
        assertTrue(resLote.precoPorLoteFechado)
        assertAproximado(120.0, resLote.subtotal)
    }

    @Test
    fun motorEncadernacaoCalculaPaginasMaisAcabamentoPorUnidade() {
        val material = Material(
            id = 40,
            nome = "Apostila Sulfite 75g",
            tipo = TipoMaterial.ENCADERNACAO,
            precoBase = 0.30
        )
        val espiral = OpcaoAcabamento("Espiral", 8.00, CobrancaAcabamento.POR_UNIDADE)
        val res = CalculadoraItem.calcular(
            material = material,
            faixas = emptyList(),
            entrada = EntradaItem(
                quantidade = 3,
                paginas = 50,
                cor = CorImpressao.PB,
                faces = Faces.FRENTE_VERSO,
                acabamentos = listOf(espiral)
            )
        )
        // 50 * 3 * 0.30 = 45.0 + 3 * 8.0 = 69.0
        assertAproximado(45.0, res.valorBase)
        assertAproximado(24.0, res.valorAcabamentos)
        assertAproximado(69.0, res.subtotal)
    }

    @Test
    fun detectaSobreposicaoDeFaixasComMesmaCorEFaces() {
        val existente = FaixaPreco(
            id = 1,
            materialId = 1,
            quantidadeMinima = 1,
            quantidadeMaxima = 5,
            cor = CorImpressao.COLORIDO,
            faces = Faces.FRENTE,
            precoUnitarioOuFaixa = 2.0
        )
        val sobreposta = FaixaPreco(
            id = 0,
            materialId = 1,
            quantidadeMinima = 5,
            quantidadeMaxima = 10,
            cor = CorImpressao.COLORIDO,
            faces = Faces.FRENTE,
            precoUnitarioOuFaixa = 1.8
        )
        val outraCor = sobreposta.copy(cor = CorImpressao.PB)
        val semSobreposicao = sobreposta.copy(quantidadeMinima = 6)

        assertTrue(SeletorFaixa.existeSobreposicao(sobreposta, listOf(existente)))
        assertFalse(SeletorFaixa.existeSobreposicao(outraCor, listOf(existente)))
        assertFalse(SeletorFaixa.existeSobreposicao(semSobreposicao, listOf(existente)))
    }
}
