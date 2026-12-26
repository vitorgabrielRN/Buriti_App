package br.com.grafica.calculadora.dados.remoto

enum class ColecaoRemota(val nomeColecao: String) {
    CONFIGURACOES("configuracoes"),
    TAXAS_ADICIONAIS("taxas_adicionais"),
    CLIENTES("clientes"),
    FORNECEDORES("fornecedores"),
    PRODUTOS("produtos"),
    OFERTAS_FORNECEDOR("ofertas_fornecedor"),
    FAIXAS_PRECO("faixas_preco"),
    PEDIDOS("pedidos")
}
