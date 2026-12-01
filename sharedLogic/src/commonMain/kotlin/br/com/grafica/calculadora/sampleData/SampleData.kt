package br.com.grafica.calculadora.sampleData

import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.MetodoEntrega
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.ModoPrecificacao
import br.com.grafica.calculadora.dominio.modelo.Pedido
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento

/**
 * Dados falsos para usar em @Preview e testes.
 * Veja o tutorial em doc/samples_previews.md.
 */
object Samples {

    // ---- Pedidos individuais (um por situação) ----

    /** Pedido comum, ainda em orçamento, a cobrar. */
    val pedidoOrcamento = Pedido(
        id = 1,
        nomeCliente = "Maria Silva",
        telefoneCliente = "(84) 99999-1111",
        nomeProduto = "Convite de Casamento",
        especificacaoMaterial = "Papel Opalina",
        especificacaoGramatura = "240g",
        especificacaoFormato = "15x21cm",
        especificacaoAcabamento = "Hot Stamping",
        especificacaoFaces = "Frente",
        quantidade = 100,
        valorTotalFinal = 450.0,
        etapaPipeline = EtapaPipeline.ORCAMENTO,
    )

    /** Em produção, pagamento 50/50. */
    val pedidoProducao = Pedido(
        id = 2,
        nomeCliente = "Mariana Costa",
        nomeProduto = "Cartão de Visita",
        especificacaoMaterial = "Couchê",
        especificacaoGramatura = "300g",
        especificacaoFormato = "9x5cm",
        especificacaoAcabamento = "Verniz localizado",
        especificacaoFaces = "Frente e verso",
        quantidade = 500,
        valorTotalFinal = 180.0,
        etapaPipeline = EtapaPipeline.PRODUCAO,
        statusPagamento = StatusPagamento.MEIO_A_MEIO,
    )

    /** Pronto para retirada, 100% pago. */
    val pedidoPronto = Pedido(
        id = 3,
        nomeCliente = "João Pereira",
        nomeProduto = "Adesivo Redondo",
        especificacaoMaterial = "Vinil",
        especificacaoGramatura = "-",
        especificacaoFormato = "5cm",
        especificacaoAcabamento = "Laminação fosca",
        especificacaoFaces = "Frente",
        quantidade = 200,
        valorTotalFinal = 95.5,
        etapaPipeline = EtapaPipeline.PRONTO,
        statusPagamento = StatusPagamento.PAGO_100,
    )

    /** Terceirizado, com urgência e entrega (valores altos e textos longos). */
    val pedidoUrgenteTerceirizado = Pedido(
        id = 4,
        nomeCliente = "Associação Comercial e Empresarial de Natal e Região Metropolitana",
        nomeProduto = "Banner em Lona com Ilhós e Acabamento Reforçado",
        especificacaoMaterial = "Lona 440g",
        especificacaoGramatura = "440g",
        especificacaoFormato = "3x1m",
        especificacaoAcabamento = "Ilhós + bainha",
        especificacaoFaces = "Frente",
        modalidadeProducao = ModalidadeProducao.TERCEIRIZADA,
        nomeFornecedor = "Gráfica Parceira Ltda",
        modoPrecificacao = ModoPrecificacao.AREA_M2,
        larguraMetros = 3.0,
        alturaMetros = 1.0,
        quantidade = 2,
        nomeTaxaUrgenciaAplicada = "Urgência",
        valorTaxaUrgenciaAplicada = 60.0,
        valorTaxaEntregaAplicada = 25.0,
        valorTotalTaxas = 85.0,
        metodoEntrega = MetodoEntrega.ENTREGA,
        valorTotalFinal = 1234.56,
        etapaPipeline = EtapaPipeline.PRODUCAO,
    )

    /** Pedido mínimo, só com o obrigatório. */
    val pedidoMinimo = Pedido(
        nomeCliente = "Cliente",
        nomeProduto = "Produto",
        especificacaoMaterial = "",
        especificacaoGramatura = "",
        especificacaoFormato = "",
        especificacaoAcabamento = "",
        especificacaoFaces = "",
    )

    // ---- Listas prontas ----

    /** Lista vazia: testa o "estado vazio". */
    val listaVazia: List<Pedido> = emptyList()

    /** Um único pedido: testa singular ("1 demanda"). */
    val listaUmPedido: List<Pedido> = listOf(pedidoOrcamento)

    /** Mistura de todas as etapas e pagamentos. */
    val listaPedidos: List<Pedido> = listOf(
        pedidoOrcamento,
        pedidoProducao,
        pedidoPronto,
        pedidoUrgenteTerceirizado,
    )

    /** Lista grande (30 itens) para testar rolagem. IDs únicos. */
    val listaGrande: List<Pedido> = List(30) { i ->
        val base = listaPedidos[i % listaPedidos.size]
        base.copy(id = 100L + i, nomeCliente = "${base.nomeCliente} #${i + 1}")
    }

    /** Só os pedidos de uma etapa. Ex.: Samples.porEtapa(EtapaPipeline.PRONTO). */
    fun porEtapa(etapa: EtapaPipeline): List<Pedido> =
        listaGrande.filter { it.etapaPipeline == etapa }
}

/** Atalho antigo, mantido para não quebrar imports existentes. */
val samplesListaPedido: List<Pedido> = Samples.listaPedidos
