package br.com.grafica.calculadora.dominio.calculo

import br.com.grafica.calculadora.dominio.calculo.motores.CalculadoraItem
import br.com.grafica.calculadora.dominio.calculo.motores.EntradaItem
import br.com.grafica.calculadora.dominio.modelo.CampoMaterial
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.MetodoEntrega
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.OfertaFornecedor
import br.com.grafica.calculadora.dominio.modelo.OpcaoComparativoFornecedor
import br.com.grafica.calculadora.dominio.modelo.Orcamento
import br.com.grafica.calculadora.dominio.modelo.PrioridadePrazo
import br.com.grafica.calculadora.dominio.modelo.TaxaAdicional
import kotlin.math.max

/**
 * Orquestra o comparativo de opções (Produção Própria × Fornecedores) e a geração do [Orcamento] completo.
 */
object CalculadoraOrcamento {

    fun compararFornecedores(
        material: Material,
        ofertas: List<OfertaFornecedor>,
        faixas: List<FaixaPreco>,
        entrada: EntradaItem
    ): List<OpcaoComparativoFornecedor> {
        val opcoes = mutableListOf<OpcaoComparativoFornecedor>()

        if (material.aceitaProducaoPropria) {
            val faixasProprias = faixas.filter { it.ofertaFornecedorId == null }
            val resultado = CalculadoraItem.calcular(
                material = material,
                faixas = faixasProprias,
                entrada = entrada
            )
            opcoes.add(
                OpcaoComparativoFornecedor(
                    chaveOpcao = "PROPRIA",
                    modalidade = ModalidadeProducao.PROPRIA,
                    fornecedorId = null,
                    ofertaFornecedorId = null,
                    titulo = "Produção Própria (Ateliê)",
                    precoBase = material.precoBase,
                    quantidadeBase = material.quantidadeBase,
                    quantidadeMinima = material.quantidadeMinima,
                    diasProducao = material.diasProducao,
                    acabamento = material.acabamentos.joinToString(", ") { it.nome },
                    observacaoDivergenciaMaterial = material.observacoes,
                    precoAplicadoPorUnidadeOuLote = resultado.precoUnitarioAplicado,
                    descricaoFaixaAplicada = resultado.descricaoFaixa,
                    subtotalEstimado = resultado.subtotal,
                    atendeQuantidadeMinima = resultado.quantidadeMinimaAtendida
                )
            )
        }

        ofertas.forEach { oferta ->
            val faixasOferta = faixas.filter { it.ofertaFornecedorId == oferta.id }
            val resultado = CalculadoraItem.calcular(
                material = material,
                faixas = faixasOferta,
                entrada = entrada,
                precoBaseOverride = oferta.precoBase,
                quantidadeBaseOverride = oferta.quantidadeBase,
                quantidadeMinimaOverride = oferta.quantidadeMinima
            )
            opcoes.add(
                OpcaoComparativoFornecedor(
                    chaveOpcao = "FORNECEDOR_${oferta.id}",
                    modalidade = ModalidadeProducao.TERCEIRIZADA,
                    fornecedorId = oferta.fornecedorId,
                    ofertaFornecedorId = oferta.id,
                    titulo = oferta.nomeFornecedor,
                    precoBase = oferta.precoBase,
                    quantidadeBase = oferta.quantidadeBase,
                    quantidadeMinima = oferta.quantidadeMinima,
                    diasProducao = oferta.diasProducao,
                    acabamento = oferta.acabamento,
                    observacaoDivergenciaMaterial = oferta.observacaoDivergenciaMaterial,
                    precoAplicadoPorUnidadeOuLote = resultado.precoUnitarioAplicado,
                    descricaoFaixaAplicada = resultado.descricaoFaixa,
                    subtotalEstimado = resultado.subtotal,
                    atendeQuantidadeMinima = resultado.quantidadeMinimaAtendida
                )
            )
        }

        return opcoes
    }

    fun gerar(
        material: Material,
        opcaoSelecionada: OpcaoComparativoFornecedor?,
        faixas: List<FaixaPreco>,
        taxas: List<TaxaAdicional>,
        entrada: EntradaItem,
        metodoEntrega: MetodoEntrega,
        dataEntregaPrevista: String,
        prazoProducaoSolicitadoDias: Int?,
        prioridadePrazo: PrioridadePrazo,
        aplicarAdicionalNoturno: Boolean
    ): Orcamento {
        val qtdSegura = max(1, entrada.quantidade)
        val modalidade = opcaoSelecionada?.modalidade ?: material.origem
        val qtdMinima = opcaoSelecionada?.quantidadeMinima ?: material.quantidadeMinima
        val qtdBase = opcaoSelecionada?.quantidadeBase ?: material.quantidadeBase
        val precoPadrao = opcaoSelecionada?.precoBase ?: material.precoBase

        val faixasRelevantes = when {
            opcaoSelecionada?.ofertaFornecedorId != null ->
                faixas.filter { it.ofertaFornecedorId == opcaoSelecionada.ofertaFornecedorId }
            modalidade == ModalidadeProducao.PROPRIA ->
                faixas.filter { it.ofertaFornecedorId == null }
            else -> emptyList()
        }

        val resultadoItem = CalculadoraItem.calcular(
            material = material,
            faixas = faixasRelevantes,
            entrada = entrada,
            precoBaseOverride = precoPadrao,
            quantidadeBaseOverride = qtdBase,
            quantidadeMinimaOverride = qtdMinima
        )

        val diasNormal = opcaoSelecionada?.diasProducao ?: material.diasProducao
        val resultadoTaxas = CalculadoraTaxas.calcular(
            subtotalItens = resultadoItem.subtotal,
            diasNormal = diasNormal,
            taxas = taxas,
            metodoEntrega = metodoEntrega,
            prazoSolicitadoDias = prazoProducaoSolicitadoDias,
            prioridadePrazo = prioridadePrazo,
            aplicarAdicionalNoturno = aplicarAdicionalNoturno
        )

        val acabamentosTexto = buildList {
            entrada.recorte?.let { add(it.nome) }
            addAll(entrada.acabamentos.map { it.nome })
        }.joinToString(", ").ifBlank {
            opcaoSelecionada?.acabamento.orEmpty()
        }

        val corTexto = if (material.tipo.exibe(CampoMaterial.COR)) {
            entrada.cor?.rotulo.orEmpty()
        } else ""

        val facesTexto = if (material.tipo.exibe(CampoMaterial.FACES)) {
            entrada.faces?.rotulo.orEmpty()
        } else ""

        return Orcamento(
            nomeProduto = material.nome,
            tipoMaterial = material.tipo,
            materialEspecificacao = material.papel,
            gramaturaEspecificacao = material.gramatura,
            formatoEspecificacao = material.formato,
            corEspecificacao = corTexto,
            acabamentoEspecificacao = acabamentosTexto,
            facesEspecificacao = facesTexto,
            modalidadeProducao = modalidade,
            nomeFornecedor = if (modalidade == ModalidadeProducao.TERCEIRIZADA) opcaoSelecionada?.titulo else null,
            observacaoDivergenciaMaterial = opcaoSelecionada?.observacaoDivergenciaMaterial.orEmpty(),
            quantidadeSolicitada = qtdSegura,
            quantidadeEfetiva = qtdSegura,
            quantidadeMinimaExigida = qtdMinima,
            atendeQuantidadeMinima = resultadoItem.quantidadeMinimaAtendida,
            paginas = if (material.tipo.exibe(CampoMaterial.PAGINAS)) max(1, entrada.paginas) else 0,
            larguraCm = entrada.larguraCm,
            alturaCm = entrada.alturaCm,
            areaMetrosQuadrados = resultadoItem.areaM2,
            itensPorFolha = resultadoItem.itensPorFolha,
            folhasNecessarias = resultadoItem.folhasNecessarias,
            itemCabeNaFolha = resultadoItem.itemCabeNaFolha,
            quantidadeBaseAplicada = resultadoItem.quantidadeBaseAplicada,
            precoPorLoteFechado = resultadoItem.precoPorLoteFechado,
            precoUnitarioAplicado = resultadoItem.precoUnitarioAplicado,
            descricaoFaixaAplicada = resultadoItem.descricaoFaixa,
            valorBaseItens = resultadoItem.valorBase,
            valorAcabamentos = resultadoItem.valorAcabamentos,
            subtotalItens = resultadoItem.subtotal,
            diasProducaoNormal = resultadoTaxas.diasProducaoNormal,
            diasProducaoEfetivo = resultadoTaxas.diasProducaoEfetivo,
            dataEntregaPrevista = dataEntregaPrevista,
            rotuloTaxaUrgencia = resultadoTaxas.rotuloTaxaUrgencia,
            valorTaxaUrgencia = resultadoTaxas.valorTaxaUrgencia,
            valorTaxaEntrega = resultadoTaxas.valorTaxaEntrega,
            valorAdicionalNoturno = resultadoTaxas.valorAdicionalNoturno,
            totalTaxasAdicionais = resultadoTaxas.totalTaxas,
            valorTotalFinal = resultadoItem.subtotal + resultadoTaxas.totalTaxas
        )
    }
}
