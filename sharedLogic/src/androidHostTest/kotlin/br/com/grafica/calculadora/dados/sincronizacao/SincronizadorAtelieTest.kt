package br.com.grafica.calculadora.dados.sincronizacao

import br.com.grafica.calculadora.dados.local.entidade.ClienteEntidade
import br.com.grafica.calculadora.dados.local.entidade.FaixaPrecoEntidade
import br.com.grafica.calculadora.dados.local.entidade.FornecedorEntidade
import br.com.grafica.calculadora.dados.local.entidade.OfertaFornecedorEntidade
import br.com.grafica.calculadora.dados.local.entidade.PedidoEntidade
import br.com.grafica.calculadora.dados.local.entidade.ProdutoEntidade
import br.com.grafica.calculadora.dados.remoto.ColecaoRemota
import br.com.grafica.calculadora.dados.remoto.FaixaPrecoRemota
import br.com.grafica.calculadora.dados.remoto.FornecedorRemoto
import br.com.grafica.calculadora.dados.remoto.OfertaFornecedorRemota
import br.com.grafica.calculadora.dados.remoto.ProdutoRemoto
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.MetodoEntrega
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.ModoPrecificacao
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SincronizadorAtelieTest {

    @Test
    fun semColisaoDeIdsEntreDoisCelulares() = runBlocking {
        val fonteRemota = FonteRemotaSyncFake()
        val celularA = DispositivoTeste("celular-a", fonteRemota)
        val celularB = DispositivoTeste("celular-b", fonteRemota)

        val clienteAId = celularA.clienteDao.inserir(
            ClienteEntidade(
                uuid = "cli-uuid-a",
                nome = "Cliente A",
                documento = "111",
                telefone = "11999990001",
                criadoEm = 100L,
                atualizadoEm = 100L,
                deletado = false,
                pendenteSync = true
            )
        )
        val clienteBId = celularB.clienteDao.inserir(
            ClienteEntidade(
                uuid = "cli-uuid-b",
                nome = "Cliente B",
                documento = "222",
                telefone = "11999990002",
                criadoEm = 101L,
                atualizadoEm = 101L,
                deletado = false,
                pendenteSync = true
            )
        )
        assertEquals(1L, clienteAId)
        assertEquals(1L, clienteBId)

        val pedidoAId = celularA.pedidoDao.inserir(
            PedidoEntidade(
                uuid = "ped-uuid-a",
                clienteId = clienteAId,
                nomeCliente = "Cliente A",
                nomeProduto = "Cartão",
                especificacaoMaterial = "Couchê",
                especificacaoGramatura = "300g",
                especificacaoFormato = "9x5cm",
                especificacaoAcabamento = "Laminação",
                especificacaoFaces = "4x4",
                modalidadeProducao = ModalidadeProducao.PROPRIA,
                quantidade = 100,
                precoUnitarioAplicado = 0.5,
                subtotalItens = 50.0,
                diasPrazoProducao = 2,
                valorTotalTaxas = 0.0,
                valorTotalFinal = 50.0,
                metodoEntrega = MetodoEntrega.RETIRADA,
                etapaPipeline = EtapaPipeline.ORCAMENTO,
                statusPagamento = StatusPagamento.A_COBRAR,
                criadoEm = 100L,
                atualizadoEm = 100L,
                deletado = false,
                pendenteSync = true
            )
        )
        val pedidoBId = celularB.pedidoDao.inserir(
            PedidoEntidade(
                uuid = "ped-uuid-b",
                clienteId = clienteBId,
                nomeCliente = "Cliente B",
                nomeProduto = "Banner",
                especificacaoMaterial = "Lona",
                especificacaoGramatura = "440g",
                especificacaoFormato = "1x1m",
                especificacaoAcabamento = "Ilhós",
                especificacaoFaces = "4x0",
                modalidadeProducao = ModalidadeProducao.PROPRIA,
                quantidade = 2,
                precoUnitarioAplicado = 60.0,
                subtotalItens = 120.0,
                diasPrazoProducao = 3,
                valorTotalTaxas = 0.0,
                valorTotalFinal = 120.0,
                metodoEntrega = MetodoEntrega.ENTREGA,
                etapaPipeline = EtapaPipeline.ORCAMENTO,
                statusPagamento = StatusPagamento.A_COBRAR,
                criadoEm = 101L,
                atualizadoEm = 101L,
                deletado = false,
                pendenteSync = true
            )
        )
        assertEquals(1L, pedidoAId)
        assertEquals(1L, pedidoBId)

        assertTrue(celularA.sincronizador.sincronizarAgora().isSuccess)
        assertTrue(celularB.sincronizador.sincronizarAgora().isSuccess)
        assertTrue(celularA.sincronizador.sincronizarAgora().isSuccess)

        val clientesA = celularA.clienteDao.observarTodos().first()
        val clientesB = celularB.clienteDao.observarTodos().first()
        val pedidosA = celularA.pedidoDao.observarTodos().first()
        val pedidosB = celularB.pedidoDao.observarTodos().first()

        assertEquals(2, clientesA.size)
        assertEquals(2, clientesB.size)
        assertEquals(2, pedidosA.size)
        assertEquals(2, pedidosB.size)
        assertTrue(clientesA.all { !it.deletado && !it.pendenteSync })
        assertTrue(clientesB.all { !it.deletado && !it.pendenteSync })
        assertTrue(pedidosA.all { !it.deletado && !it.pendenteSync })
        assertTrue(pedidosB.all { !it.deletado && !it.pendenteSync })
    }

    @Test
    fun foreignKeysEChegadaForaDeOrdemBufferOrfaos() = runBlocking {
        val fonteRemota = FonteRemotaSyncFake()
        val celularA = DispositivoTeste("celular-a", fonteRemota)
        val celularB = DispositivoTeste("celular-b", fonteRemota)

        val prodIdA = celularA.produtoDao.inserir(
            ProdutoEntidade(
                uuid = "prod-uuid-1",
                nome = "Adesivo Vinil",
                materialOuPapel = "Vinil",
                gramatura = "120g",
                formatoOuTamanho = "A4",
                acabamentoPadrao = "Meio corte",
                opcoesFaces = "4x0",
                modoPrecificacao = ModoPrecificacao.FAIXA_QUANTIDADE,
                atualizadoEm = 200L,
                pendenteSync = true
            )
        )
        val fornIdA = celularA.fornecedorDao.inserir(
            FornecedorEntidade(
                uuid = "forn-uuid-1",
                nome = "Gráfica Parceira",
                atualizadoEm = 200L,
                pendenteSync = true
            )
        )
        val ofertaIdA = celularA.ofertaFornecedorDao.inserir(
            OfertaFornecedorEntidade(
                uuid = "oferta-uuid-1",
                produtoId = prodIdA,
                fornecedorId = fornIdA,
                nomeFornecedor = "Gráfica Parceira",
                precoBase = 100.0,
                quantidadeBase = 100,
                quantidadeMinima = 50,
                diasProducao = 3,
                atualizadoEm = 200L,
                pendenteSync = true
            )
        )
        celularA.faixaPrecoDao.inserir(
            FaixaPrecoEntidade(
                uuid = "faixa-uuid-1",
                produtoId = prodIdA,
                ofertaFornecedorId = ofertaIdA,
                quantidadeMinima = 100,
                quantidadeMaxima = 500,
                precoUnitarioOuFaixa = 0.90,
                atualizadoEm = 200L,
                pendenteSync = true
            )
        )
        assertTrue(celularA.sincronizador.sincronizarAgora().isSuccess)

        val prodRemoto = fonteRemota.buscarColecao(SincronizadorAtelieImpl.ATELIE_ID_PADRAO, ColecaoRemota.PRODUTOS)
            .single() as ProdutoRemoto
        val fornRemoto = fonteRemota.buscarColecao(SincronizadorAtelieImpl.ATELIE_ID_PADRAO, ColecaoRemota.FORNECEDORES)
            .single() as FornecedorRemoto
        val ofertaRemota = fonteRemota.buscarColecao(SincronizadorAtelieImpl.ATELIE_ID_PADRAO, ColecaoRemota.OFERTAS_FORNECEDOR)
            .single() as OfertaFornecedorRemota
        val faixaRemota = fonteRemota.buscarColecao(SincronizadorAtelieImpl.ATELIE_ID_PADRAO, ColecaoRemota.FAIXAS_PRECO)
            .single() as FaixaPrecoRemota

        // Chegada fora de ordem no Celular B: filhos antes dos pais
        celularB.sincronizador.aplicarRegistrosRemotos(listOf(ofertaRemota, faixaRemota))
        assertEquals(0, celularB.ofertaFornecedorDao.observarTodas().first().size)
        assertEquals(0, celularB.faixaPrecoDao.observarTodas().first().size)

        // Agora chegam os pais
        celularB.sincronizador.aplicarRegistrosRemotos(listOf(prodRemoto, fornRemoto))

        val prodB = celularB.produtoDao.buscarPorUuid("prod-uuid-1")
        val fornB = celularB.fornecedorDao.buscarPorUuid("forn-uuid-1")
        val ofertaB = celularB.ofertaFornecedorDao.buscarPorUuid("oferta-uuid-1")
        val faixaB = celularB.faixaPrecoDao.buscarPorUuid("faixa-uuid-1")

        assertNotNull(prodB)
        assertNotNull(fornB)
        assertNotNull(ofertaB)
        assertNotNull(faixaB)
        assertEquals(prodB.id, ofertaB.produtoId)
        assertEquals(fornB.id, ofertaB.fornecedorId)
        assertEquals(prodB.id, faixaB.produtoId)
        assertEquals(ofertaB.id, faixaB.ofertaFornecedorId)
    }

    @Test
    fun lwwEAntiEchoSemLoopInfinito() = runBlocking {
        val fonteRemota = FonteRemotaSyncFake()
        val celularA = DispositivoTeste("celular-a", fonteRemota)
        val celularB = DispositivoTeste("celular-b", fonteRemota)

        val pedidoIdA = celularA.pedidoDao.inserir(
            PedidoEntidade(
                uuid = "ped-lww-1",
                nomeCliente = "Maria",
                nomeProduto = "Flyer",
                especificacaoMaterial = "Couchê",
                especificacaoGramatura = "115g",
                especificacaoFormato = "10x15cm",
                especificacaoAcabamento = "Sem acabamento",
                especificacaoFaces = "4x4",
                modalidadeProducao = ModalidadeProducao.PROPRIA,
                quantidade = 500,
                precoUnitarioAplicado = 0.2,
                subtotalItens = 100.0,
                diasPrazoProducao = 2,
                valorTotalTaxas = 0.0,
                valorTotalFinal = 100.0,
                metodoEntrega = MetodoEntrega.RETIRADA,
                etapaPipeline = EtapaPipeline.ORCAMENTO,
                statusPagamento = StatusPagamento.A_COBRAR,
                criadoEm = 100L,
                atualizadoEm = 100L,
                pendenteSync = true
            )
        )
        assertTrue(celularA.sincronizador.sincronizarAgora().isSuccess)
        assertTrue(celularB.sincronizador.sincronizarAgora().isSuccess)

        fonteRemota.resetarContadoresEnvio()

        celularA.pedidoDao.atualizarEtapa(pedidoIdA, EtapaPipeline.PRODUCAO, atualizadoEm = 200L)
        assertTrue(celularA.sincronizador.sincronizarAgora().isSuccess)

        assertTrue(celularB.sincronizador.sincronizarAgora().isSuccess)
        val pedidoB = celularB.pedidoDao.buscarPorUuid("ped-lww-1")
        assertNotNull(pedidoB)
        assertEquals(EtapaPipeline.PRODUCAO, pedidoB.etapaPipeline)
        assertFalse(pedidoB.pendenteSync)
        assertEquals(0, fonteRemota.enviosPorDispositivo["celular-b"] ?: 0)
    }

    @Test
    fun softDeleteEmCascataEntreCelulares() = runBlocking {
        val fonteRemota = FonteRemotaSyncFake()
        val celularA = DispositivoTeste("celular-a", fonteRemota)
        val celularB = DispositivoTeste("celular-b", fonteRemota)

        val prodIdA = celularA.produtoDao.inserir(
            ProdutoEntidade(
                uuid = "prod-del-1",
                nome = "Pasta",
                materialOuPapel = "Couchê",
                gramatura = "300g",
                formatoOuTamanho = "A4",
                acabamentoPadrao = "Bolsa",
                opcoesFaces = "4x0",
                atualizadoEm = 100L,
                pendenteSync = true
            )
        )
        val fornIdA = celularA.fornecedorDao.inserir(
            FornecedorEntidade(
                uuid = "forn-del-1",
                nome = "Fornecedor X",
                atualizadoEm = 100L,
                pendenteSync = true
            )
        )
        val ofertaIdA = celularA.ofertaFornecedorDao.inserir(
            OfertaFornecedorEntidade(
                uuid = "oferta-del-1",
                produtoId = prodIdA,
                fornecedorId = fornIdA,
                nomeFornecedor = "Fornecedor X",
                precoBase = 50.0,
                quantidadeBase = 50,
                quantidadeMinima = 10,
                diasProducao = 2,
                atualizadoEm = 100L,
                pendenteSync = true
            )
        )
        celularA.faixaPrecoDao.inserir(
            FaixaPrecoEntidade(
                uuid = "faixa-del-1",
                produtoId = prodIdA,
                ofertaFornecedorId = ofertaIdA,
                quantidadeMinima = 10,
                quantidadeMaxima = 100,
                precoUnitarioOuFaixa = 1.0,
                atualizadoEm = 100L,
                pendenteSync = true
            )
        )

        assertTrue(celularA.sincronizador.sincronizarAgora().isSuccess)
        assertTrue(celularB.sincronizador.sincronizarAgora().isSuccess)

        assertEquals(1, celularB.produtoDao.observarTodos().first().size)
        assertEquals(1, celularB.ofertaFornecedorDao.observarTodas().first().size)
        assertEquals(1, celularB.faixaPrecoDao.observarTodas().first().size)

        val produtoDominio = celularA.produtoRepositorio.observarTodosProdutos().first().single()
        celularA.produtoRepositorio.excluirProduto(produtoDominio)
        assertTrue(celularA.sincronizador.sincronizarAgora().isSuccess)
        assertTrue(celularB.sincronizador.sincronizarAgora().isSuccess)

        assertEquals(0, celularB.produtoDao.observarTodos().first().size)
        assertEquals(0, celularB.ofertaFornecedorDao.observarTodas().first().size)
        assertEquals(0, celularB.faixaPrecoDao.observarTodas().first().size)
    }

    @Test
    fun taxasIniciaisSemDuplicacao() = runBlocking {
        val fonteRemota = FonteRemotaSyncFake()
        val celularA = DispositivoTeste("celular-a", fonteRemota)
        val celularB = DispositivoTeste("celular-b", fonteRemota)

        celularA.taxaRepositorio.garantirDadosIniciais()
        celularB.taxaRepositorio.garantirDadosIniciais()

        assertTrue(celularA.sincronizador.sincronizarAgora().isSuccess)
        assertTrue(celularB.sincronizador.sincronizarAgora().isSuccess)
        assertTrue(celularA.sincronizador.sincronizarAgora().isSuccess)

        assertEquals(4, celularA.taxaAdicionalDao.observarTodas().first().size)
        assertEquals(4, celularB.taxaAdicionalDao.observarTodas().first().size)
    }
}
