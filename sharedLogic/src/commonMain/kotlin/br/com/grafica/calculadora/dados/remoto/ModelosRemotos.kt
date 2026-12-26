package br.com.grafica.calculadora.dados.remoto

import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.MetodoEntrega
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.ModoPrecificacao
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento
import br.com.grafica.calculadora.dominio.modelo.TipoTaxa
import kotlinx.serialization.Serializable

sealed interface RegistroRemoto {
    val uuid: String
    val atualizadoEm: Long
    val deletado: Boolean
    val dispositivoOrigemId: String
    val colecao: ColecaoRemota
}

@Serializable
data class ConfiguracaoAtelieRemota(
    override val uuid: String = "atelie",
    val nome: String,
    val mesVigente: String,
    val metaMensal: Double,
    val modoEstudioAtivo: Boolean,
    override val atualizadoEm: Long,
    override val deletado: Boolean = false,
    override val dispositivoOrigemId: String = ""
) : RegistroRemoto {
    override val colecao: ColecaoRemota get() = ColecaoRemota.CONFIGURACOES
}

@Serializable
data class TaxaAdicionalRemota(
    override val uuid: String,
    val tipoTaxa: TipoTaxa,
    val nome: String,
    val valor: Double,
    val emPercentual: Boolean,
    val prazoLimiteDias: Int? = null,
    val aplicarAposHora: Int? = null,
    val descricao: String = "",
    override val atualizadoEm: Long,
    override val deletado: Boolean = false,
    override val dispositivoOrigemId: String = ""
) : RegistroRemoto {
    override val colecao: ColecaoRemota get() = ColecaoRemota.TAXAS_ADICIONAIS
}

@Serializable
data class ClienteRemoto(
    override val uuid: String,
    val nome: String,
    val documento: String = "",
    val telefone: String = "",
    val criadoEm: Long,
    override val atualizadoEm: Long,
    override val deletado: Boolean = false,
    override val dispositivoOrigemId: String = ""
) : RegistroRemoto {
    override val colecao: ColecaoRemota get() = ColecaoRemota.CLIENTES
}

@Serializable
data class FornecedorRemoto(
    override val uuid: String,
    val nome: String,
    val contatoOuObservacoes: String = "",
    val diasProducaoPadrao: Int = 3,
    override val atualizadoEm: Long,
    override val deletado: Boolean = false,
    override val dispositivoOrigemId: String = ""
) : RegistroRemoto {
    override val colecao: ColecaoRemota get() = ColecaoRemota.FORNECEDORES
}

@Serializable
data class ProdutoRemoto(
    override val uuid: String,
    val nome: String,
    val materialOuPapel: String = "",
    val gramatura: String = "",
    val formatoOuTamanho: String = "",
    val acabamentoPadrao: String = "",
    val opcoesFaces: String = "",
    val modoPrecificacao: ModoPrecificacao = ModoPrecificacao.FAIXA_QUANTIDADE,
    val aceitaProducaoPropria: Boolean = true,
    val precoBasePropria: Double = 0.0,
    val quantidadeBasePropria: Int = 1,
    val quantidadeMinimaPropria: Int = 1,
    val diasProducaoPropria: Int = 2,
    val acabamentoPropria: String = "",
    val observacoesPropria: String = "",
    override val atualizadoEm: Long,
    override val deletado: Boolean = false,
    override val dispositivoOrigemId: String = ""
) : RegistroRemoto {
    override val colecao: ColecaoRemota get() = ColecaoRemota.PRODUTOS
}

@Serializable
data class OfertaFornecedorRemota(
    override val uuid: String,
    val produtoUuid: String,
    val fornecedorUuid: String,
    val nomeFornecedor: String,
    val precoBase: Double,
    val quantidadeBase: Int,
    val quantidadeMinima: Int,
    val diasProducao: Int,
    val acabamento: String = "",
    val observacaoDivergenciaMaterial: String = "",
    override val atualizadoEm: Long,
    override val deletado: Boolean = false,
    override val dispositivoOrigemId: String = ""
) : RegistroRemoto {
    override val colecao: ColecaoRemota get() = ColecaoRemota.OFERTAS_FORNECEDOR
}

@Serializable
data class FaixaPrecoRemota(
    override val uuid: String,
    val produtoUuid: String,
    val ofertaFornecedorUuid: String? = null,
    val quantidadeMinima: Int,
    val quantidadeMaxima: Int? = null,
    val precoUnitarioOuFaixa: Double,
    val precoPorLoteFechado: Boolean = false,
    override val atualizadoEm: Long,
    override val deletado: Boolean = false,
    override val dispositivoOrigemId: String = ""
) : RegistroRemoto {
    override val colecao: ColecaoRemota get() = ColecaoRemota.FAIXAS_PRECO
}

@Serializable
data class PedidoRemoto(
    override val uuid: String,
    val clienteUuid: String? = null,
    val nomeCliente: String,
    val documentoCliente: String = "",
    val telefoneCliente: String = "",
    val produtoUuid: String? = null,
    val nomeProduto: String,
    val especificacaoMaterial: String = "",
    val especificacaoGramatura: String = "",
    val especificacaoFormato: String = "",
    val especificacaoAcabamento: String = "",
    val especificacaoFaces: String = "",
    val modalidadeProducao: ModalidadeProducao,
    val fornecedorUuid: String? = null,
    val nomeFornecedor: String? = null,
    val observacaoDivergenciaMaterial: String = "",
    val modoPrecificacao: ModoPrecificacao,
    val quantidade: Int,
    val larguraMetros: Double = 0.0,
    val alturaMetros: Double = 0.0,
    val descricaoFaixaAplicada: String = "",
    val precoUnitarioAplicado: Double,
    val subtotalItens: Double,
    val diasPrazoProducao: Int,
    val dataPrazoEntrega: String = "",
    val metodoEntrega: MetodoEntrega,
    val nomeTaxaUrgenciaAplicada: String? = null,
    val valorTaxaUrgenciaAplicada: Double = 0.0,
    val valorTaxaEntregaAplicada: Double = 0.0,
    val valorAdicionalNoturnoAplicado: Double = 0.0,
    val valorTotalTaxas: Double = 0.0,
    val valorTotalFinal: Double,
    val etapaPipeline: EtapaPipeline = EtapaPipeline.ORCAMENTO,
    val statusPagamento: StatusPagamento = StatusPagamento.A_COBRAR,
    val criadoEm: Long,
    override val atualizadoEm: Long,
    override val deletado: Boolean = false,
    override val dispositivoOrigemId: String = ""
) : RegistroRemoto {
    override val colecao: ColecaoRemota get() = ColecaoRemota.PEDIDOS
}
