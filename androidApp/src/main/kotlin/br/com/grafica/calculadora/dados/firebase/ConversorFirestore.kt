package br.com.grafica.calculadora.dados.firebase

import br.com.grafica.calculadora.dados.remoto.ClienteRemoto
import br.com.grafica.calculadora.dados.remoto.ColecaoRemota
import br.com.grafica.calculadora.dados.remoto.ConfiguracaoAtelieRemota
import br.com.grafica.calculadora.dados.remoto.FaixaPrecoRemota
import br.com.grafica.calculadora.dados.remoto.FornecedorRemoto
import br.com.grafica.calculadora.dados.remoto.OfertaFornecedorRemota
import br.com.grafica.calculadora.dados.remoto.PedidoRemoto
import br.com.grafica.calculadora.dados.remoto.ProdutoRemoto
import br.com.grafica.calculadora.dados.remoto.RegistroRemoto
import br.com.grafica.calculadora.dados.remoto.TaxaAdicionalRemota
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.MetodoEntrega
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.ModoPrecificacao
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento
import br.com.grafica.calculadora.dominio.modelo.TipoTaxa

fun RegistroRemoto.paraMapaFirestore(): Map<String, Any?> = when (this) {
    is ConfiguracaoAtelieRemota -> mapOf(
        "uuid" to uuid,
        "nome" to nome,
        "mesVigente" to mesVigente,
        "metaMensal" to metaMensal,
        "modoEstudioAtivo" to modoEstudioAtivo,
        "atualizadoEm" to atualizadoEm,
        "deletado" to deletado,
        "dispositivoOrigemId" to dispositivoOrigemId
    )

    is TaxaAdicionalRemota -> mapOf(
        "uuid" to uuid,
        "tipoTaxa" to tipoTaxa.name,
        "nome" to nome,
        "valor" to valor,
        "emPercentual" to emPercentual,
        "prazoLimiteDias" to prazoLimiteDias,
        "aplicarAposHora" to aplicarAposHora,
        "descricao" to descricao,
        "atualizadoEm" to atualizadoEm,
        "deletado" to deletado,
        "dispositivoOrigemId" to dispositivoOrigemId
    )

    is ClienteRemoto -> mapOf(
        "uuid" to uuid,
        "nome" to nome,
        "documento" to documento,
        "telefone" to telefone,
        "criadoEm" to criadoEm,
        "atualizadoEm" to atualizadoEm,
        "deletado" to deletado,
        "dispositivoOrigemId" to dispositivoOrigemId
    )

    is FornecedorRemoto -> mapOf(
        "uuid" to uuid,
        "nome" to nome,
        "contatoOuObservacoes" to contatoOuObservacoes,
        "diasProducaoPadrao" to diasProducaoPadrao,
        "atualizadoEm" to atualizadoEm,
        "deletado" to deletado,
        "dispositivoOrigemId" to dispositivoOrigemId
    )

    is ProdutoRemoto -> mapOf(
        "uuid" to uuid,
        "nome" to nome,
        "materialOuPapel" to materialOuPapel,
        "gramatura" to gramatura,
        "formatoOuTamanho" to formatoOuTamanho,
        "acabamentoPadrao" to acabamentoPadrao,
        "opcoesFaces" to opcoesFaces,
        "modoPrecificacao" to modoPrecificacao.name,
        "aceitaProducaoPropria" to aceitaProducaoPropria,
        "precoBasePropria" to precoBasePropria,
        "quantidadeBasePropria" to quantidadeBasePropria,
        "quantidadeMinimaPropria" to quantidadeMinimaPropria,
        "diasProducaoPropria" to diasProducaoPropria,
        "acabamentoPropria" to acabamentoPropria,
        "observacoesPropria" to observacoesPropria,
        "atualizadoEm" to atualizadoEm,
        "deletado" to deletado,
        "dispositivoOrigemId" to dispositivoOrigemId
    )

    is OfertaFornecedorRemota -> mapOf(
        "uuid" to uuid,
        "produtoUuid" to produtoUuid,
        "fornecedorUuid" to fornecedorUuid,
        "nomeFornecedor" to nomeFornecedor,
        "precoBase" to precoBase,
        "quantidadeBase" to quantidadeBase,
        "quantidadeMinima" to quantidadeMinima,
        "diasProducao" to diasProducao,
        "acabamento" to acabamento,
        "observacaoDivergenciaMaterial" to observacaoDivergenciaMaterial,
        "atualizadoEm" to atualizadoEm,
        "deletado" to deletado,
        "dispositivoOrigemId" to dispositivoOrigemId
    )

    is FaixaPrecoRemota -> mapOf(
        "uuid" to uuid,
        "produtoUuid" to produtoUuid,
        "ofertaFornecedorUuid" to ofertaFornecedorUuid,
        "quantidadeMinima" to quantidadeMinima,
        "quantidadeMaxima" to quantidadeMaxima,
        "precoUnitarioOuFaixa" to precoUnitarioOuFaixa,
        "precoPorLoteFechado" to precoPorLoteFechado,
        "atualizadoEm" to atualizadoEm,
        "deletado" to deletado,
        "dispositivoOrigemId" to dispositivoOrigemId
    )

    is PedidoRemoto -> mapOf(
        "uuid" to uuid,
        "clienteUuid" to clienteUuid,
        "nomeCliente" to nomeCliente,
        "documentoCliente" to documentoCliente,
        "telefoneCliente" to telefoneCliente,
        "produtoUuid" to produtoUuid,
        "nomeProduto" to nomeProduto,
        "especificacaoMaterial" to especificacaoMaterial,
        "especificacaoGramatura" to especificacaoGramatura,
        "especificacaoFormato" to especificacaoFormato,
        "especificacaoAcabamento" to especificacaoAcabamento,
        "especificacaoFaces" to especificacaoFaces,
        "modalidadeProducao" to modalidadeProducao.name,
        "fornecedorUuid" to fornecedorUuid,
        "nomeFornecedor" to nomeFornecedor,
        "observacaoDivergenciaMaterial" to observacaoDivergenciaMaterial,
        "modoPrecificacao" to modoPrecificacao.name,
        "quantidade" to quantidade,
        "larguraMetros" to larguraMetros,
        "alturaMetros" to alturaMetros,
        "descricaoFaixaAplicada" to descricaoFaixaAplicada,
        "precoUnitarioAplicado" to precoUnitarioAplicado,
        "subtotalItens" to subtotalItens,
        "diasPrazoProducao" to diasPrazoProducao,
        "dataPrazoEntrega" to dataPrazoEntrega,
        "metodoEntrega" to metodoEntrega.name,
        "nomeTaxaUrgenciaAplicada" to nomeTaxaUrgenciaAplicada,
        "valorTaxaUrgenciaAplicada" to valorTaxaUrgenciaAplicada,
        "valorTaxaEntregaAplicada" to valorTaxaEntregaAplicada,
        "valorAdicionalNoturnoAplicado" to valorAdicionalNoturnoAplicado,
        "valorTotalTaxas" to valorTotalTaxas,
        "valorTotalFinal" to valorTotalFinal,
        "etapaPipeline" to etapaPipeline.name,
        "statusPagamento" to statusPagamento.name,
        "criadoEm" to criadoEm,
        "atualizadoEm" to atualizadoEm,
        "deletado" to deletado,
        "dispositivoOrigemId" to dispositivoOrigemId
    )
}

fun paraRegistroRemoto(
    colecao: ColecaoRemota,
    documentoId: String,
    dados: Map<String, Any?>
): RegistroRemoto? = runCatching {
    val uuid = dados.texto("uuid").ifBlank { documentoId }
    val atualizadoEm = dados.longSeguro("atualizadoEm")
    val deletado = dados.booleanoSeguro("deletado")
    val dispositivoOrigemId = dados.texto("dispositivoOrigemId")

    when (colecao) {
        ColecaoRemota.CONFIGURACOES -> ConfiguracaoAtelieRemota(
            uuid = uuid,
            nome = dados.texto("nome"),
            mesVigente = dados.texto("mesVigente"),
            metaMensal = dados.doubleSeguro("metaMensal"),
            modoEstudioAtivo = dados.booleanoSeguro("modoEstudioAtivo"),
            atualizadoEm = atualizadoEm,
            deletado = deletado,
            dispositivoOrigemId = dispositivoOrigemId
        )

        ColecaoRemota.TAXAS_ADICIONAIS -> TaxaAdicionalRemota(
            uuid = uuid,
            tipoTaxa = dados.enumSeguro("tipoTaxa", TipoTaxa.PERSONALIZADA),
            nome = dados.texto("nome"),
            valor = dados.doubleSeguro("valor"),
            emPercentual = dados.booleanoSeguro("emPercentual"),
            prazoLimiteDias = dados.intOpcional("prazoLimiteDias"),
            aplicarAposHora = dados.intOpcional("aplicarAposHora"),
            descricao = dados.texto("descricao"),
            atualizadoEm = atualizadoEm,
            deletado = deletado,
            dispositivoOrigemId = dispositivoOrigemId
        )

        ColecaoRemota.CLIENTES -> ClienteRemoto(
            uuid = uuid,
            nome = dados.texto("nome"),
            documento = dados.texto("documento"),
            telefone = dados.texto("telefone"),
            criadoEm = dados.longSeguro("criadoEm"),
            atualizadoEm = atualizadoEm,
            deletado = deletado,
            dispositivoOrigemId = dispositivoOrigemId
        )

        ColecaoRemota.FORNECEDORES -> FornecedorRemoto(
            uuid = uuid,
            nome = dados.texto("nome"),
            contatoOuObservacoes = dados.texto("contatoOuObservacoes"),
            diasProducaoPadrao = dados.intSeguro("diasProducaoPadrao", padrao = 3),
            atualizadoEm = atualizadoEm,
            deletado = deletado,
            dispositivoOrigemId = dispositivoOrigemId
        )

        ColecaoRemota.PRODUTOS -> ProdutoRemoto(
            uuid = uuid,
            nome = dados.texto("nome"),
            materialOuPapel = dados.texto("materialOuPapel"),
            gramatura = dados.texto("gramatura"),
            formatoOuTamanho = dados.texto("formatoOuTamanho"),
            acabamentoPadrao = dados.texto("acabamentoPadrao"),
            opcoesFaces = dados.texto("opcoesFaces"),
            modoPrecificacao = dados.enumSeguro("modoPrecificacao", ModoPrecificacao.FAIXA_QUANTIDADE),
            aceitaProducaoPropria = dados.booleanoSeguro("aceitaProducaoPropria", padrao = true),
            precoBasePropria = dados.doubleSeguro("precoBasePropria"),
            quantidadeBasePropria = dados.intSeguro("quantidadeBasePropria", padrao = 1),
            quantidadeMinimaPropria = dados.intSeguro("quantidadeMinimaPropria", padrao = 1),
            diasProducaoPropria = dados.intSeguro("diasProducaoPropria", padrao = 2),
            acabamentoPropria = dados.texto("acabamentoPropria"),
            observacoesPropria = dados.texto("observacoesPropria"),
            atualizadoEm = atualizadoEm,
            deletado = deletado,
            dispositivoOrigemId = dispositivoOrigemId
        )

        ColecaoRemota.OFERTAS_FORNECEDOR -> OfertaFornecedorRemota(
            uuid = uuid,
            produtoUuid = dados.texto("produtoUuid"),
            fornecedorUuid = dados.texto("fornecedorUuid"),
            nomeFornecedor = dados.texto("nomeFornecedor"),
            precoBase = dados.doubleSeguro("precoBase"),
            quantidadeBase = dados.intSeguro("quantidadeBase"),
            quantidadeMinima = dados.intSeguro("quantidadeMinima"),
            diasProducao = dados.intSeguro("diasProducao"),
            acabamento = dados.texto("acabamento"),
            observacaoDivergenciaMaterial = dados.texto("observacaoDivergenciaMaterial"),
            atualizadoEm = atualizadoEm,
            deletado = deletado,
            dispositivoOrigemId = dispositivoOrigemId
        )

        ColecaoRemota.FAIXAS_PRECO -> FaixaPrecoRemota(
            uuid = uuid,
            produtoUuid = dados.texto("produtoUuid"),
            ofertaFornecedorUuid = dados.textoOpcional("ofertaFornecedorUuid"),
            quantidadeMinima = dados.intSeguro("quantidadeMinima"),
            quantidadeMaxima = dados.intOpcional("quantidadeMaxima"),
            precoUnitarioOuFaixa = dados.doubleSeguro("precoUnitarioOuFaixa"),
            precoPorLoteFechado = dados.booleanoSeguro("precoPorLoteFechado"),
            atualizadoEm = atualizadoEm,
            deletado = deletado,
            dispositivoOrigemId = dispositivoOrigemId
        )

        ColecaoRemota.PEDIDOS -> PedidoRemoto(
            uuid = uuid,
            clienteUuid = dados.textoOpcional("clienteUuid"),
            nomeCliente = dados.texto("nomeCliente"),
            documentoCliente = dados.texto("documentoCliente"),
            telefoneCliente = dados.texto("telefoneCliente"),
            produtoUuid = dados.textoOpcional("produtoUuid"),
            nomeProduto = dados.texto("nomeProduto"),
            especificacaoMaterial = dados.texto("especificacaoMaterial"),
            especificacaoGramatura = dados.texto("especificacaoGramatura"),
            especificacaoFormato = dados.texto("especificacaoFormato"),
            especificacaoAcabamento = dados.texto("especificacaoAcabamento"),
            especificacaoFaces = dados.texto("especificacaoFaces"),
            modalidadeProducao = dados.enumSeguro("modalidadeProducao", ModalidadeProducao.PROPRIA),
            fornecedorUuid = dados.textoOpcional("fornecedorUuid"),
            nomeFornecedor = dados.textoOpcional("nomeFornecedor"),
            observacaoDivergenciaMaterial = dados.texto("observacaoDivergenciaMaterial"),
            modoPrecificacao = dados.enumSeguro("modoPrecificacao", ModoPrecificacao.FAIXA_QUANTIDADE),
            quantidade = dados.intSeguro("quantidade"),
            larguraMetros = dados.doubleSeguro("larguraMetros"),
            alturaMetros = dados.doubleSeguro("alturaMetros"),
            descricaoFaixaAplicada = dados.texto("descricaoFaixaAplicada"),
            precoUnitarioAplicado = dados.doubleSeguro("precoUnitarioAplicado"),
            subtotalItens = dados.doubleSeguro("subtotalItens"),
            diasPrazoProducao = dados.intSeguro("diasPrazoProducao"),
            dataPrazoEntrega = dados.texto("dataPrazoEntrega"),
            metodoEntrega = dados.enumSeguro("metodoEntrega", MetodoEntrega.RETIRADA),
            nomeTaxaUrgenciaAplicada = dados.textoOpcional("nomeTaxaUrgenciaAplicada"),
            valorTaxaUrgenciaAplicada = dados.doubleSeguro("valorTaxaUrgenciaAplicada"),
            valorTaxaEntregaAplicada = dados.doubleSeguro("valorTaxaEntregaAplicada"),
            valorAdicionalNoturnoAplicado = dados.doubleSeguro("valorAdicionalNoturnoAplicado"),
            valorTotalTaxas = dados.doubleSeguro("valorTotalTaxas"),
            valorTotalFinal = dados.doubleSeguro("valorTotalFinal"),
            etapaPipeline = dados.enumSeguro("etapaPipeline", EtapaPipeline.ORCAMENTO),
            statusPagamento = dados.enumSeguro("statusPagamento", StatusPagamento.A_COBRAR),
            criadoEm = dados.longSeguro("criadoEm"),
            atualizadoEm = atualizadoEm,
            deletado = deletado,
            dispositivoOrigemId = dispositivoOrigemId
        )
    }
}.getOrNull()

private fun Map<String, Any?>.texto(chave: String): String =
    (this[chave] as? String).orEmpty()

private fun Map<String, Any?>.textoOpcional(chave: String): String? =
    this[chave] as? String

private fun Map<String, Any?>.longSeguro(chave: String, padrao: Long = 0L): Long =
    (this[chave] as? Number)?.toLong() ?: padrao

private fun Map<String, Any?>.intSeguro(chave: String, padrao: Int = 0): Int =
    (this[chave] as? Number)?.toInt() ?: padrao

private fun Map<String, Any?>.intOpcional(chave: String): Int? =
    (this[chave] as? Number)?.toInt()

private fun Map<String, Any?>.doubleSeguro(chave: String, padrao: Double = 0.0): Double =
    (this[chave] as? Number)?.toDouble() ?: padrao

private fun Map<String, Any?>.booleanoSeguro(chave: String, padrao: Boolean = false): Boolean =
    (this[chave] as? Boolean) ?: padrao

private inline fun <reified T : Enum<T>> Map<String, Any?>.enumSeguro(
    chave: String,
    padrao: T
): T {
    val nome = this[chave] as? String ?: return padrao
    return runCatching { enumValueOf<T>(nome) }.getOrDefault(padrao)
}
