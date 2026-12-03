package br.com.grafica.calculadora.dados.local.mapeador

import br.com.grafica.calculadora.dados.local.entidade.FaixaPrecoEntidade
import br.com.grafica.calculadora.dados.local.entidade.FornecedorEntidade
import br.com.grafica.calculadora.dados.local.entidade.MaterialEntidade
import br.com.grafica.calculadora.dados.local.entidade.OfertaFornecedorEntidade
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.Fornecedor
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.OfertaFornecedor

fun MaterialEntidade.paraDominio(): Material = Material(
    id = id,
    nome = nome,
    tipo = tipo,
    origem = origem,
    fornecedorId = fornecedorId,
    papel = papel,
    gramatura = gramatura,
    formato = formato,
    larguraFolhaCm = larguraFolhaCm,
    alturaFolhaCm = alturaFolhaCm,
    margemFolhaCm = margemFolhaCm,
    espacoEntreItensCm = espacoEntreItensCm,
    precoBase = precoBase,
    quantidadeBase = quantidadeBase,
    quantidadeMinima = quantidadeMinima,
    diasProducao = diasProducao,
    ativo = ativo,
    acabamentos = acabamentos,
    recortes = recortes,
    observacoes = observacoes
)

fun Material.paraEntidade(): MaterialEntidade = MaterialEntidade(
    id = id,
    nome = nome,
    tipo = tipo,
    origem = origem,
    fornecedorId = fornecedorId,
    papel = papel,
    gramatura = gramatura,
    formato = formato,
    larguraFolhaCm = larguraFolhaCm,
    alturaFolhaCm = alturaFolhaCm,
    margemFolhaCm = margemFolhaCm,
    espacoEntreItensCm = espacoEntreItensCm,
    precoBase = precoBase,
    quantidadeBase = quantidadeBase,
    quantidadeMinima = quantidadeMinima,
    diasProducao = diasProducao,
    ativo = ativo,
    acabamentos = acabamentos,
    recortes = recortes,
    observacoes = observacoes
)

fun FornecedorEntidade.paraDominio(): Fornecedor = Fornecedor(
    id = id,
    nome = nome,
    contatoOuObservacoes = contatoOuObservacoes,
    diasProducaoPadrao = diasProducaoPadrao
)

fun Fornecedor.paraEntidade(): FornecedorEntidade = FornecedorEntidade(
    id = id,
    nome = nome,
    contatoOuObservacoes = contatoOuObservacoes,
    diasProducaoPadrao = diasProducaoPadrao
)

fun OfertaFornecedorEntidade.paraDominio(): OfertaFornecedor = OfertaFornecedor(
    id = id,
    materialId = materialId,
    fornecedorId = fornecedorId,
    nomeFornecedor = nomeFornecedor,
    precoBase = precoBase,
    quantidadeBase = quantidadeBase,
    quantidadeMinima = quantidadeMinima,
    diasProducao = diasProducao,
    acabamento = acabamento,
    observacaoDivergenciaMaterial = observacaoDivergenciaMaterial
)

fun OfertaFornecedor.paraEntidade(): OfertaFornecedorEntidade = OfertaFornecedorEntidade(
    id = id,
    materialId = materialId,
    fornecedorId = fornecedorId,
    nomeFornecedor = nomeFornecedor,
    precoBase = precoBase,
    quantidadeBase = quantidadeBase,
    quantidadeMinima = quantidadeMinima,
    diasProducao = diasProducao,
    acabamento = acabamento,
    observacaoDivergenciaMaterial = observacaoDivergenciaMaterial
)

fun FaixaPrecoEntidade.paraDominio(): FaixaPreco = FaixaPreco(
    id = id,
    materialId = materialId,
    ofertaFornecedorId = ofertaFornecedorId,
    quantidadeMinima = quantidadeMinima,
    quantidadeMaxima = quantidadeMaxima,
    cor = cor,
    faces = faces,
    precoUnitarioOuFaixa = precoUnitarioOuFaixa,
    precoPorLoteFechado = precoPorLoteFechado
)

fun FaixaPreco.paraEntidade(): FaixaPrecoEntidade = FaixaPrecoEntidade(
    id = id,
    materialId = materialId,
    ofertaFornecedorId = ofertaFornecedorId,
    quantidadeMinima = quantidadeMinima,
    quantidadeMaxima = quantidadeMaxima,
    cor = cor,
    faces = faces,
    precoUnitarioOuFaixa = precoUnitarioOuFaixa,
    precoPorLoteFechado = precoPorLoteFechado
)
