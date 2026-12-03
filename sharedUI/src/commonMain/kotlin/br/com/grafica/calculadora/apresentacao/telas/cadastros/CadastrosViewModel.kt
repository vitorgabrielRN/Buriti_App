package br.com.grafica.calculadora.apresentacao.telas.cadastros

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.grafica.calculadora.dominio.calculo.CalculadoraPedido
import br.com.grafica.calculadora.dominio.calculo.motores.SeletorFaixa
import br.com.grafica.calculadora.dominio.modelo.CampoMaterial
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.Fornecedor
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.OfertaFornecedor
import br.com.grafica.calculadora.dominio.modelo.OpcaoAcabamento
import br.com.grafica.calculadora.dominio.modelo.TaxaAdicional
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.dominio.modelo.TipoTaxa
import br.com.grafica.calculadora.dominio.repositorio.FornecedorRepositorio
import br.com.grafica.calculadora.dominio.repositorio.MaterialRepositorio
import br.com.grafica.calculadora.dominio.repositorio.TaxaRepositorio
import br.com.grafica.calculadora.dominio.repositorio.UsuarioRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CadastrosViewModel(
    private val usuarioRepositorio: UsuarioRepositorio,
    private val materialRepositorio: MaterialRepositorio,
    private val fornecedorRepositorio: FornecedorRepositorio,
    private val taxaRepositorio: TaxaRepositorio
) : ViewModel() {

    private val _estado = MutableStateFlow(CadastrosEstadoUi())
    val estado: StateFlow<CadastrosEstadoUi> = _estado.asStateFlow()

    init {
        observarCadastros()
    }

    private fun observarCadastros() {
        viewModelScope.launch {
            materialRepositorio.observarTodosMateriais().collect { materiais ->
                _estado.update { atual ->
                    val padraoId = materiais.firstOrNull()?.id
                    atual.copy(
                        materiais = materiais,
                        formularioFornecedor = atual.formularioFornecedor.copy(
                            materialSelecionadoId = atual.formularioFornecedor.materialSelecionadoId
                                ?.takeIf { id -> materiais.any { it.id == id } }
                                ?: padraoId
                        ),
                        formularioFaixa = atual.formularioFaixa.copy(
                            materialSelecionadoId = atual.formularioFaixa.materialSelecionadoId
                                ?.takeIf { id -> materiais.any { it.id == id } }
                                ?: padraoId
                        )
                    )
                }
            }
        }
        viewModelScope.launch {
            fornecedorRepositorio.observarTodosFornecedores().collect { fornecedores ->
                _estado.update { atual ->
                    atual.copy(
                        fornecedores = fornecedores,
                        formularioFornecedor = atual.formularioFornecedor.copy(
                            fornecedorSelecionadoId = atual.formularioFornecedor.fornecedorSelecionadoId
                                ?.takeIf { id -> fornecedores.any { it.id == id } }
                                ?: fornecedores.firstOrNull()?.id
                        )
                    )
                }
            }
        }
        viewModelScope.launch {
            fornecedorRepositorio.observarTodasOfertas().collect { ofertas ->
                _estado.update { it.copy(ofertasFornecedores = ofertas) }
            }
        }
        viewModelScope.launch {
            materialRepositorio.observarTodasFaixasPreco().collect { faixas ->
                _estado.update { it.copy(faixasPreco = faixas) }
            }
        }
        viewModelScope.launch {
            taxaRepositorio.observarTodasTaxas().collect { taxas ->
                _estado.update { it.copy(taxasAdicionais = taxas) }
            }
        }
        viewModelScope.launch {
            usuarioRepositorio.observarUsuarioLogado().collect { usuario ->
                val nome = usuario?.nome ?: ""
                val mes = usuario?.mesVigente ?: "Mês Atual"
                val meta = usuario?.metaMensal ?: 0.0
                _estado.update { atual ->
                    atual.copy(
                        nomeProprietaria = nome,
                        mesVigente = mes,
                        metaMensal = meta,
                        modoEstudioAtivo = usuario?.modoEstudioAtivo ?: true,
                        formularioTaxaMeta = atual.formularioTaxaMeta.copy(
                            nomeProprietaria = nome,
                            mesVigente = mes,
                            metaMensalTexto = meta.toString()
                        )
                    )
                }
            }
        }
    }

    fun aoReceberEvento(evento: CadastrosEventoUi) {
        when (evento) {
            is CadastrosEventoUi.SelecionarSubAba -> {
                _estado.update { it.copy(subAbaSelecionada = evento.subAba, mensagemErro = null) }
            }

            // ---- Materiais ----
            is CadastrosEventoUi.SelecionarTipoMaterial -> {
                _estado.update { atual ->
                    atual.copy(
                        formularioMaterial = atual.formularioMaterial.copy(
                            tipo = evento.tipo,
                            formato = when (evento.tipo) {
                                TipoMaterial.FOLHA_IMPRESSAO, TipoMaterial.ADESIVO ->
                                    atual.formularioMaterial.formato.ifBlank { "A4" }
                                TipoMaterial.LOTE_GRAFICO ->
                                    atual.formularioMaterial.formato.ifBlank { "9x5cm" }
                                else -> atual.formularioMaterial.formato
                            },
                            qtdBaseTexto = if (evento.tipo == TipoMaterial.LOTE_GRAFICO) {
                                atual.formularioMaterial.qtdBaseTexto.takeIf { (it.toIntOrNull() ?: 1) > 1 } ?: "100"
                            } else "1"
                        ),
                        mensagemErro = null
                    )
                }
            }

            is CadastrosEventoUi.AtualizarFormularioMaterial -> {
                val form = evento.formulario.copy(
                    precoBaseTexto = evento.formulario.precoBaseTexto.replace(',', '.'),
                    larguraFolhaCmTexto = evento.formulario.larguraFolhaCmTexto.replace(',', '.'),
                    alturaFolhaCmTexto = evento.formulario.alturaFolhaCmTexto.replace(',', '.'),
                    margemFolhaCmTexto = evento.formulario.margemFolhaCmTexto.replace(',', '.'),
                    espacoEntreItensCmTexto = evento.formulario.espacoEntreItensCmTexto.replace(',', '.'),
                    qtdBaseTexto = evento.formulario.qtdBaseTexto.filter { it.isDigit() },
                    qtdMinTexto = evento.formulario.qtdMinTexto.filter { it.isDigit() },
                    diasProducaoTexto = evento.formulario.diasProducaoTexto.filter { it.isDigit() },
                    novoExtraValorTexto = evento.formulario.novoExtraValorTexto.replace(',', '.')
                )
                _estado.update { it.copy(formularioMaterial = form, mensagemErro = null) }
            }

            is CadastrosEventoUi.AplicarFormatoFolha -> {
                _estado.update { atual ->
                    atual.copy(
                        formularioMaterial = atual.formularioMaterial.copy(
                            formato = evento.formato,
                            larguraFolhaCmTexto = evento.larguraCm,
                            alturaFolhaCmTexto = evento.alturaCm
                        )
                    )
                }
            }

            CadastrosEventoUi.AdicionarExtraMaterial -> adicionarExtraMaterial()

            is CadastrosEventoUi.RemoverExtraMaterial -> {
                _estado.update { atual ->
                    val form = atual.formularioMaterial
                    val novoForm = if (form.tipo == TipoMaterial.ADESIVO) {
                        form.copy(recortes = form.recortes.filterIndexed { i, _ -> i != evento.indice })
                    } else {
                        form.copy(acabamentos = form.acabamentos.filterIndexed { i, _ -> i != evento.indice })
                    }
                    atual.copy(formularioMaterial = novoForm)
                }
            }

            is CadastrosEventoUi.CarregarMaterialParaEdicao -> {
                _estado.update {
                    it.copy(
                        formularioMaterial = materialParaFormulario(evento.material, duplicar = false),
                        mensagemErro = null
                    )
                }
            }

            is CadastrosEventoUi.DuplicarMaterial -> {
                _estado.update {
                    it.copy(
                        formularioMaterial = materialParaFormulario(evento.material, duplicar = true),
                        mensagemFeedback = "Editando cópia de '${evento.material.nome}'. Ajuste e salve.",
                        mensagemErro = null
                    )
                }
            }

            is CadastrosEventoUi.AlternarAtivoMaterial -> viewModelScope.launch {
                val atualizado = evento.material.copy(ativo = !evento.material.ativo)
                materialRepositorio.salvarMaterial(atualizado)
                val status = if (atualizado.ativo) "ativado" else "desativado"
                emitirFeedback("Material '${atualizado.nome}' $status.")
            }

            CadastrosEventoUi.LimparFormularioMaterial -> {
                _estado.update { it.copy(formularioMaterial = FormularioMaterialUi(), mensagemErro = null) }
            }

            CadastrosEventoUi.SubmeterMaterial -> submeterMaterial()

            is CadastrosEventoUi.ExcluirMaterial -> viewModelScope.launch {
                materialRepositorio.excluirMaterial(evento.material)
                emitirFeedback("Material '${evento.material.nome}' removido.")
            }

            // ---- Fornecedores e Ofertas ----
            is CadastrosEventoUi.AtualizarFormularioFornecedor -> {
                val form = evento.formulario.copy(
                    precoOfertaTexto = evento.formulario.precoOfertaTexto.replace(',', '.'),
                    qtdBaseOfertaTexto = evento.formulario.qtdBaseOfertaTexto.filter { it.isDigit() },
                    qtdMinOfertaTexto = evento.formulario.qtdMinOfertaTexto.filter { it.isDigit() },
                    diasOfertaTexto = evento.formulario.diasOfertaTexto.filter { it.isDigit() }
                )
                _estado.update { it.copy(formularioFornecedor = form, mensagemErro = null) }
            }

            CadastrosEventoUi.SubmeterFornecedor -> submeterFornecedor()

            is CadastrosEventoUi.ExcluirFornecedor -> viewModelScope.launch {
                fornecedorRepositorio.excluirFornecedor(evento.fornecedor)
                emitirFeedback("Fornecedor '${evento.fornecedor.nome}' excluído.")
            }

            is CadastrosEventoUi.CarregarOfertaParaEdicao -> {
                val o = evento.oferta
                _estado.update { atual ->
                    atual.copy(
                        formularioFornecedor = atual.formularioFornecedor.copy(
                            idOfertaEmEdicao = o.id,
                            materialSelecionadoId = o.materialId,
                            fornecedorSelecionadoId = o.fornecedorId,
                            precoOfertaTexto = o.precoBase.toString(),
                            qtdBaseOfertaTexto = o.quantidadeBase.toString(),
                            qtdMinOfertaTexto = o.quantidadeMinima.toString(),
                            diasOfertaTexto = o.diasProducao.toString(),
                            acabamentoOferta = o.acabamento,
                            divergenciaOferta = o.observacaoDivergenciaMaterial
                        )
                    )
                }
            }

            CadastrosEventoUi.SubmeterOfertaFornecedor -> submeterOfertaFornecedor()

            is CadastrosEventoUi.ExcluirOfertaFornecedor -> viewModelScope.launch {
                fornecedorRepositorio.excluirOfertaFornecedor(evento.oferta)
                emitirFeedback("Vínculo de fornecedor removido.")
            }

            // ---- Faixas de Preço ----
            is CadastrosEventoUi.AtualizarFormularioFaixa -> {
                val trocouMaterial = evento.formulario.materialSelecionadoId != _estado.value.formularioFaixa.materialSelecionadoId
                val form = evento.formulario.copy(
                    qtdMinTexto = evento.formulario.qtdMinTexto.filter { it.isDigit() },
                    qtdMaxTexto = evento.formulario.qtdMaxTexto.filter { it.isDigit() },
                    precoFaixaTexto = evento.formulario.precoFaixaTexto.replace(',', '.'),
                    cor = if (trocouMaterial) null else evento.formulario.cor,
                    faces = if (trocouMaterial) null else evento.formulario.faces,
                    precoPorLoteFechado = if (trocouMaterial) false else evento.formulario.precoPorLoteFechado
                )
                _estado.update { it.copy(formularioFaixa = form, mensagemErro = null) }
            }

            CadastrosEventoUi.SubmeterFaixaPreco -> submeterFaixaPreco()

            is CadastrosEventoUi.ExcluirFaixaPreco -> viewModelScope.launch {
                materialRepositorio.excluirFaixaPreco(evento.faixa)
                emitirFeedback("Faixa de preço removida.")
            }

            // ---- Taxas e Meta ----
            is CadastrosEventoUi.AtualizarFormularioTaxaMeta -> {
                val form = evento.formulario.copy(
                    metaMensalTexto = evento.formulario.metaMensalTexto.replace(',', '.'),
                    valorTaxaTexto = evento.formulario.valorTaxaTexto.replace(',', '.'),
                    prazoLimiteTexto = evento.formulario.prazoLimiteTexto.filter { it.isDigit() }
                )
                _estado.update { it.copy(formularioTaxaMeta = form, mensagemErro = null) }
            }

            is CadastrosEventoUi.SelecionarTipoTaxa -> {
                _estado.update { atual ->
                    atual.copy(
                        formularioTaxaMeta = atual.formularioTaxaMeta.copy(
                            tipoTaxa = evento.tipo,
                            nomeTaxa = evento.tipo.rotulo
                        )
                    )
                }
            }

            is CadastrosEventoUi.CarregarTaxaParaEdicao -> {
                val t = evento.taxa
                _estado.update { atual ->
                    atual.copy(
                        formularioTaxaMeta = atual.formularioTaxaMeta.copy(
                            idTaxaEmEdicao = t.id,
                            tipoTaxa = t.tipoTaxa,
                            nomeTaxa = t.nome,
                            valorTaxaTexto = t.valor.toString(),
                            emPercentual = t.emPercentual,
                            prazoLimiteTexto = t.prazoLimiteDias?.toString().orEmpty()
                        )
                    )
                }
            }

            CadastrosEventoUi.SubmeterMetaEstudio -> submeterMetaEstudio()

            CadastrosEventoUi.SubmeterTaxaAdicional -> submeterTaxaAdicional()

            is CadastrosEventoUi.ExcluirTaxaAdicional -> viewModelScope.launch {
                taxaRepositorio.excluirTaxa(evento.taxa)
                emitirFeedback("Taxa '${evento.taxa.nome}' removida.")
            }

            CadastrosEventoUi.LimparFeedback -> {
                _estado.update { it.copy(mensagemFeedback = null, mensagemErro = null) }
            }
        }
    }

    private fun materialParaFormulario(m: Material, duplicar: Boolean): FormularioMaterialUi =
        FormularioMaterialUi(
            idEmEdicao = if (duplicar) 0L else m.id,
            tipo = m.tipo,
            nome = if (duplicar) "${m.nome} (cópia)" else m.nome,
            papel = m.papel,
            gramatura = m.gramatura,
            formato = m.formato,
            larguraFolhaCmTexto = m.larguraFolhaCm.toString(),
            alturaFolhaCmTexto = m.alturaFolhaCm.toString(),
            margemFolhaCmTexto = m.margemFolhaCm.toString(),
            espacoEntreItensCmTexto = m.espacoEntreItensCm.toString(),
            precoBaseTexto = m.precoBase.toString(),
            qtdBaseTexto = m.quantidadeBase.toString(),
            qtdMinTexto = m.quantidadeMinima.toString(),
            diasProducaoTexto = m.diasProducao.toString(),
            ativo = m.ativo,
            acabamentos = m.acabamentos,
            recortes = m.recortes,
            observacoes = m.observacoes
        )

    private fun adicionarExtraMaterial() {
        val form = _estado.value.formularioMaterial
        val nomeLimpo = form.novoExtraNome.trim()
        if (nomeLimpo.isBlank()) {
            emitirErro("Informe o nome do acabamento ou recorte.")
            return
        }
        val opcao = OpcaoAcabamento(
            nome = nomeLimpo,
            valor = CalculadoraPedido.parsearDecimalSeguro(form.novoExtraValorTexto),
            cobranca = form.novoExtraCobranca
        )
        _estado.update { atual ->
            val f = atual.formularioMaterial
            val atualizado = if (f.tipo == TipoMaterial.ADESIVO) {
                f.copy(recortes = f.recortes + opcao, novoExtraNome = "", novoExtraValorTexto = "0")
            } else {
                f.copy(acabamentos = f.acabamentos + opcao, novoExtraNome = "", novoExtraValorTexto = "0")
            }
            atual.copy(formularioMaterial = atualizado, mensagemErro = null)
        }
    }

    private fun submeterMaterial() {
        val form = _estado.value.formularioMaterial
        if (form.nome.isBlank()) {
            emitirErro("Informe o nome do material.")
            return
        }

        val material = Material(
            id = form.idEmEdicao,
            nome = form.nome.trim(),
            tipo = form.tipo,
            origem = ModalidadeProducao.PROPRIA,
            fornecedorId = null,
            papel = form.papel.trim(),
            gramatura = form.gramatura.trim(),
            formato = form.formato.trim(),
            larguraFolhaCm = CalculadoraPedido.parsearDecimalSeguro(form.larguraFolhaCmTexto).takeIf { it > 0.0 } ?: 21.0,
            alturaFolhaCm = CalculadoraPedido.parsearDecimalSeguro(form.alturaFolhaCmTexto).takeIf { it > 0.0 } ?: 29.7,
            margemFolhaCm = CalculadoraPedido.parsearDecimalSeguro(form.margemFolhaCmTexto),
            espacoEntreItensCm = CalculadoraPedido.parsearDecimalSeguro(form.espacoEntreItensCmTexto),
            precoBase = CalculadoraPedido.parsearDecimalSeguro(form.precoBaseTexto),
            quantidadeBase = form.qtdBaseTexto.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            quantidadeMinima = form.qtdMinTexto.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            diasProducao = form.diasProducaoTexto.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            ativo = form.ativo,
            acabamentos = form.acabamentos,
            recortes = form.recortes,
            observacoes = form.observacoes.trim()
        )

        viewModelScope.launch {
            materialRepositorio.salvarMaterial(material)
            _estado.update {
                it.copy(
                    formularioMaterial = FormularioMaterialUi(tipo = material.tipo),
                    mensagemFeedback = "Material '${material.nome}' salvo!",
                    mensagemErro = null
                )
            }
        }
    }

    private fun submeterFornecedor() {
        val form = _estado.value.formularioFornecedor
        if (form.nomeFornecedor.isBlank()) {
            emitirErro("Informe o nome do fornecedor.")
            return
        }

        val fornecedor = Fornecedor(
            nome = form.nomeFornecedor.trim().uppercase(),
            contatoOuObservacoes = form.contatoFornecedor.trim()
        )

        viewModelScope.launch {
            fornecedorRepositorio.salvarFornecedor(fornecedor)
            _estado.update {
                it.copy(
                    formularioFornecedor = it.formularioFornecedor.copy(
                        nomeFornecedor = "",
                        contatoFornecedor = ""
                    ),
                    mensagemFeedback = "Fornecedor '${fornecedor.nome}' salvo!",
                    mensagemErro = null
                )
            }
        }
    }

    private fun submeterOfertaFornecedor() {
        val atual = _estado.value
        val form = atual.formularioFornecedor
        val mat = atual.materiais.find { it.id == form.materialSelecionadoId } ?: return
        val forn = atual.fornecedores.find { it.id == form.fornecedorSelecionadoId } ?: return

        val oferta = OfertaFornecedor(
            id = form.idOfertaEmEdicao,
            materialId = mat.id,
            fornecedorId = forn.id,
            nomeFornecedor = forn.nome,
            precoBase = CalculadoraPedido.parsearDecimalSeguro(form.precoOfertaTexto),
            quantidadeBase = form.qtdBaseOfertaTexto.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            quantidadeMinima = form.qtdMinOfertaTexto.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            diasProducao = form.diasOfertaTexto.toIntOrNull()?.coerceAtLeast(1) ?: 2,
            acabamento = form.acabamentoOferta.trim(),
            observacaoDivergenciaMaterial = form.divergenciaOferta.trim()
        )

        viewModelScope.launch {
            fornecedorRepositorio.salvarOfertaFornecedor(oferta)
            _estado.update {
                it.copy(
                    formularioFornecedor = it.formularioFornecedor.copy(
                        idOfertaEmEdicao = 0L,
                        divergenciaOferta = ""
                    ),
                    mensagemFeedback = "Vínculo com '${oferta.nomeFornecedor}' salvo!",
                    mensagemErro = null
                )
            }
        }
    }

    private fun submeterFaixaPreco() {
        val atual = _estado.value
        val form = atual.formularioFaixa
        val mat = atual.materiais.find { it.id == form.materialSelecionadoId } ?: return

        val qtdMin = form.qtdMinTexto.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val qtdMax = form.qtdMaxTexto.toIntOrNull()
        if (qtdMax != null && qtdMax < qtdMin) {
            emitirErro("A quantidade final não pode ser menor que a inicial.")
            return
        }
        val preco = CalculadoraPedido.parsearDecimalSeguro(form.precoFaixaTexto)
        if (preco <= 0.0) {
            emitirErro("Informe um valor maior que zero para a faixa.")
            return
        }

        val cor = if (mat.tipo.exibe(CampoMaterial.COR)) form.cor else null
        val faces = if (mat.tipo.exibe(CampoMaterial.FACES)) form.faces else null

        val faixa = FaixaPreco(
            materialId = mat.id,
            quantidadeMinima = qtdMin,
            quantidadeMaxima = qtdMax,
            cor = cor,
            faces = faces,
            precoUnitarioOuFaixa = preco,
            precoPorLoteFechado = form.precoPorLoteFechado
        )

        if (SeletorFaixa.existeSobreposicao(faixa, atual.faixasDoMaterialSelecionado)) {
            emitirErro("Já existe uma faixa sobreposta para esta combinação de cor/faces.")
            return
        }

        viewModelScope.launch {
            materialRepositorio.salvarFaixaPreco(faixa)
            _estado.update {
                it.copy(
                    formularioFaixa = it.formularioFaixa.copy(
                        qtdMinTexto = ((qtdMax ?: qtdMin) + 1).toString(),
                        qtdMaxTexto = "",
                        precoFaixaTexto = ""
                    ),
                    mensagemFeedback = "Faixa de preço salva!",
                    mensagemErro = null
                )
            }
        }
    }

    private fun submeterMetaEstudio() {
        val atual = _estado.value
        val form = atual.formularioTaxaMeta
        val meta = form.metaMensalTexto.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 4000.0

        viewModelScope.launch {
            usuarioRepositorio.atualizarMetaEPerfil(
                nome = form.nomeProprietaria.trim(),
                metaMensal = meta,
                mesVigente = form.mesVigente.trim().ifBlank { "Mês Atual" },
                modoEstudioAtivo = atual.modoEstudioAtivo
            )
            emitirFeedback("Configurações do estúdio salvas!")
        }
    }

    private fun submeterTaxaAdicional() {
        val form = _estado.value.formularioTaxaMeta
        val taxa = TaxaAdicional(
            id = form.idTaxaEmEdicao,
            tipoTaxa = form.tipoTaxa,
            nome = form.nomeTaxa.trim(),
            valor = form.valorTaxaTexto.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 15.0,
            emPercentual = form.emPercentual,
            prazoLimiteDias = form.prazoLimiteTexto.toIntOrNull(),
            aplicarAposHora = if (form.tipoTaxa == TipoTaxa.ADICIONAL_NOTURNO) 18 else null
        )

        viewModelScope.launch {
            taxaRepositorio.salvarTaxa(taxa)
            _estado.update {
                it.copy(
                    formularioTaxaMeta = it.formularioTaxaMeta.copy(idTaxaEmEdicao = 0L),
                    mensagemFeedback = "Taxa '${taxa.nome}' atualizada!",
                    mensagemErro = null
                )
            }
        }
    }

    private fun emitirFeedback(mensagem: String) {
        _estado.update { it.copy(mensagemFeedback = mensagem, mensagemErro = null) }
    }

    private fun emitirErro(mensagem: String) {
        _estado.update { it.copy(mensagemErro = mensagem, mensagemFeedback = null) }
    }
}
