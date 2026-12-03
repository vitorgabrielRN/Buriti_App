package br.com.grafica.calculadora.apresentacao.telas.calculadora

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.apresentacao.telas.calculadora.componentes.CartaoComprovanteOrcamento
import br.com.grafica.calculadora.apresentacao.telas.calculadora.componentes.DialogoConfirmacaoOrcamento
import br.com.grafica.calculadora.apresentacao.telas.calculadora.componentes.SecaoCatalogoProduto
import br.com.grafica.calculadora.apresentacao.telas.calculadora.componentes.SecaoComparativoFornecedores
import br.com.grafica.calculadora.apresentacao.telas.calculadora.componentes.SecaoDadosCliente
import br.com.grafica.calculadora.apresentacao.telas.calculadora.componentes.SecaoMedidasEFaixas
import br.com.grafica.calculadora.apresentacao.telas.calculadora.componentes.SecaoPrazosETaxas
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.Orcamento
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.nucleo.tema.TemaAtelie
import br.com.grafica.calculadora.nucleo.tema.TemaAtelieTokens

@Composable
fun TelaCalculadoraOrcamento(
    estado: CalculadoraEstadoUi,
    aoEnviarEvento: (CalculadoraEventoUi) -> Unit,
    preenchimentoConteudo: PaddingValues = PaddingValues(0.dp)
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(preenchimentoConteudo)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (estado.pedidoIdEmEdicao != null)
                            "Editando Pedido #${estado.pedidoIdEmEdicao.toString().padStart(4, '0')}"
                        else
                            "Novo Orçamento",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Cliente → Material → Quantidade → Prazo → Confirmar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(onClick = { aoEnviarEvento(CalculadoraEventoUi.LimparFormulario) }) {
                    Text(if (estado.pedidoIdEmEdicao != null) "Novo" else "Limpar")
                }
            }
        }

        if (estado.mensagemSucesso != null) {
            item {
                val coresSemanticas = TemaAtelieTokens.coresSemanticas
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = coresSemanticas.sucessoContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✓ ${estado.mensagemSucesso}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = coresSemanticas.sobreSucessoContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (estado.mensagemErro != null) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⚠️ ${estado.mensagemErro}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item { SecaoDadosCliente(estado = estado, aoEnviarEvento = aoEnviarEvento) }
        item { SecaoCatalogoProduto(estado = estado, aoEnviarEvento = aoEnviarEvento) }
        item { SecaoMedidasEFaixas(estado = estado, aoEnviarEvento = aoEnviarEvento) }
        item { SecaoPrazosETaxas(estado = estado, aoEnviarEvento = aoEnviarEvento) }
        item { SecaoComparativoFornecedores(estado = estado, aoEnviarEvento = aoEnviarEvento) }

        item {
            estado.orcamentoCalculado?.let { orcamento ->
                CartaoComprovanteOrcamento(
                    orcamento = orcamento,
                    metodoEntrega = estado.metodoEntrega,
                    editandoPedidoExistente = estado.pedidoIdEmEdicao != null,
                    aoSalvar = { aoEnviarEvento(CalculadoraEventoUi.SolicitarConfirmacao) }
                )
            }
        }
    }

    if (estado.exibirConfirmacao) {
        DialogoConfirmacaoOrcamento(
            estado = estado,
            aoConfirmar = { aoEnviarEvento(CalculadoraEventoUi.ConfirmarOrcamento) },
            aoVoltarParaEdicao = { aoEnviarEvento(CalculadoraEventoUi.VoltarParaEdicao) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TelaCalculadoraOrcamentoPreview() {
    TemaAtelie {
        val material = Material(
            id = 1,
            nome = "Sulfite A4 75g",
            tipo = TipoMaterial.FOLHA_IMPRESSAO,
            papel = "Sulfite",
            gramatura = "75g",
            formato = "A4",
            precoBase = 1.00
        )
        TelaCalculadoraOrcamento(
            estado = CalculadoraEstadoUi(
                nomeCliente = "Mariana Costa",
                consultaMaterial = material.nome,
                materialSelecionado = material,
                materiais = listOf(material),
                quantidadeTexto = "50",
                dataEntregaPrevista = "20/11",
                orcamentoCalculado = Orcamento(
                    nomeProduto = material.nome,
                    tipoMaterial = material.tipo,
                    materialEspecificacao = material.papel,
                    gramaturaEspecificacao = material.gramatura,
                    formatoEspecificacao = material.formato,
                    corEspecificacao = "Colorido",
                    acabamentoEspecificacao = "",
                    facesEspecificacao = "Somente frente",
                    modalidadeProducao = ModalidadeProducao.PROPRIA,
                    nomeFornecedor = null,
                    observacaoDivergenciaMaterial = "",
                    quantidadeSolicitada = 50,
                    quantidadeEfetiva = 50,
                    quantidadeMinimaExigida = 1,
                    atendeQuantidadeMinima = true,
                    precoUnitarioAplicado = 1.00,
                    descricaoFaixaAplicada = "Unitário",
                    valorBaseItens = 50.0,
                    valorAcabamentos = 0.0,
                    subtotalItens = 50.0,
                    diasProducaoNormal = 1,
                    diasProducaoEfetivo = 1,
                    dataEntregaPrevista = "20/11",
                    rotuloTaxaUrgencia = null,
                    valorTaxaUrgencia = 0.0,
                    valorTaxaEntrega = 0.0,
                    valorAdicionalNoturno = 0.0,
                    totalTaxasAdicionais = 0.0,
                    valorTotalFinal = 50.0
                )
            ),
            aoEnviarEvento = {}
        )
    }
}
