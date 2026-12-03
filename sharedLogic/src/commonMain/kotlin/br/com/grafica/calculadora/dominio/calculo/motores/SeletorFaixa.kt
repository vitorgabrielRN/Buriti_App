package br.com.grafica.calculadora.dominio.calculo.motores

import br.com.grafica.calculadora.dominio.modelo.CobrancaAcabamento
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.OpcaoAcabamento
import kotlin.math.max

object SeletorFaixa {

    /**
     * Seleciona a faixa de preço mais específica para a combinação (cor, faces) e quantidade.
     * Prioridade de especificidade:
     * 3 = cor E faces coincidem explicitamente
     * 2 = apenas cor coincide explicitamente (faces = null)
     * 1 = apenas faces coincide explicitamente (cor = null)
     * 0 = faixa genérica (cor = null, faces = null)
     */
    fun selecionar(
        faixas: List<FaixaPreco>,
        quantidade: Int,
        cor: CorImpressao? = null,
        faces: Faces? = null
    ): FaixaPreco? {
        if (faixas.isEmpty()) return null
        val qtd = max(1, quantidade)

        val compativeis = faixas.filter { faixa ->
            (faixa.cor == null || faixa.cor == cor) &&
                (faixa.faces == null || faixa.faces == faces)
        }
        if (compativeis.isEmpty()) return null

        val gruposPorEspecificidade = compativeis
            .groupBy { especificidade(it, cor, faces) }
            .entries
            .sortedByDescending { it.key }

        for ((_, grupo) in gruposPorEspecificidade) {
            val ordenadas = grupo.sortedBy { it.quantidadeMinima }
            val exata = ordenadas.firstOrNull { faixa ->
                qtd >= faixa.quantidadeMinima &&
                    (faixa.quantidadeMaxima == null || qtd <= faixa.quantidadeMaxima)
            }
            if (exata != null) return exata

            val ultima = ordenadas.lastOrNull()
            if (ultima != null && qtd > ultima.quantidadeMinima) {
                return ultima
            }
        }

        return gruposPorEspecificidade.first().value.minByOrNull { it.quantidadeMinima }
    }

    private fun especificidade(
        faixa: FaixaPreco,
        cor: CorImpressao?,
        faces: Faces?
    ): Int {
        var pontos = 0
        if (faixa.cor != null && faixa.cor == cor) pontos += 2
        if (faixa.faces != null && faixa.faces == faces) pontos += 1
        return pontos
    }

    fun formatarRotuloFaixa(faixa: FaixaPreco, unidade: String = "un"): String {
        val intervalo = if (faixa.quantidadeMaxima != null) {
            "Faixa ${faixa.quantidadeMinima} a ${faixa.quantidadeMaxima} $unidade"
        } else {
            "Faixa > ${max(0, faixa.quantidadeMinima - 1)} $unidade"
        }
        val detalhes = buildList {
            faixa.cor?.let { add(it.rotulo) }
            faixa.faces?.let { add(it.rotulo) }
        }
        return if (detalhes.isEmpty()) intervalo else "$intervalo (${detalhes.joinToString(" · ")})"
    }

    fun calcularAcabamentos(
        opcoes: List<OpcaoAcabamento>,
        multiplicadorUnidade: Int
    ): Double {
        val mult = max(1, multiplicadorUnidade)
        return opcoes.sumOf { opcao ->
            val valorSeguro = if (opcao.valor.isFinite() && opcao.valor > 0.0) opcao.valor else 0.0
            when (opcao.cobranca) {
                CobrancaAcabamento.POR_UNIDADE -> valorSeguro * mult
                CobrancaAcabamento.POR_PEDIDO -> valorSeguro
            }
        }
    }

    /**
     * Verifica se uma nova faixa se sobrepõe a alguma faixa existente do mesmo material,
     * oferta, cor e faces.
     */
    fun existeSobreposicao(
        novaFaixa: FaixaPreco,
        existentes: List<FaixaPreco>
    ): Boolean {
        val novoMax = novaFaixa.quantidadeMaxima ?: Int.MAX_VALUE
        return existentes.any { outra ->
            outra.id != novaFaixa.id &&
                outra.materialId == novaFaixa.materialId &&
                outra.ofertaFornecedorId == novaFaixa.ofertaFornecedorId &&
                outra.cor == novaFaixa.cor &&
                outra.faces == novaFaixa.faces &&
                intervalosSeSobrepoem(
                    novaFaixa.quantidadeMinima,
                    novoMax,
                    outra.quantidadeMinima,
                    outra.quantidadeMaxima ?: Int.MAX_VALUE
                )
        }
    }

    private fun intervalosSeSobrepoem(minA: Int, maxA: Int, minB: Int, maxB: Int): Boolean =
        minA <= maxB && minB <= maxA
}
