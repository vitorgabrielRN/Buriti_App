package br.com.grafica.calculadora.apresentacao.telas.cadastros

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.apresentacao.telas.cadastros.componentes.SecaoCadastroFaixasPreco
import br.com.grafica.calculadora.apresentacao.telas.cadastros.componentes.SecaoCadastroFornecedores
import br.com.grafica.calculadora.apresentacao.telas.cadastros.componentes.SecaoCadastroMateriais
import br.com.grafica.calculadora.apresentacao.telas.cadastros.componentes.SecaoTaxasEMeta
import br.com.grafica.calculadora.nucleo.tema.CorBrancoSecundaria
import br.com.grafica.calculadora.nucleo.tema.CorVinhoPrimaria
import br.com.grafica.calculadora.nucleo.tema.TemaAtelie

@Composable
fun TelaCadastros(
    estado: CadastrosEstadoUi,
    aoEnviarEvento: (CadastrosEventoUi) -> Unit,
    preenchimentoConteudo: PaddingValues = PaddingValues(0.dp)
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(preenchimentoConteudo)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text(
                text = "Autonomia Total da Administradora",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Painel Gerencial (CRUD)",
                style = MaterialTheme.typography.displaySmall,
                color = CorVinhoPrimaria,
                fontWeight = FontWeight.Bold
            )
        }

        if (estado.mensagemFeedback != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFDFF6E8),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "✓ ${estado.mensagemFeedback}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF116337),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        if (estado.mensagemErro != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFDE8E8),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "⚠ ${estado.mensagemErro}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB91C1C),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SubAbaCadastros.entries) { subAba ->
                val selecionada = estado.subAbaSelecionada == subAba
                FilterChip(
                    selected = selecionada,
                    onClick = { aoEnviarEvento(CadastrosEventoUi.SelecionarSubAba(subAba)) },
                    label = { Text(subAba.rotulo) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CorVinhoPrimaria,
                        selectedLabelColor = CorBrancoSecundaria
                    )
                )
            }
        }

        when (estado.subAbaSelecionada) {
            SubAbaCadastros.MATERIAIS -> SecaoCadastroMateriais(
                materiais = estado.materiais,
                formulario = estado.formularioMaterial,
                aoSelecionarTipo = { aoEnviarEvento(CadastrosEventoUi.SelecionarTipoMaterial(it)) },
                aoAtualizarFormulario = { aoEnviarEvento(CadastrosEventoUi.AtualizarFormularioMaterial(it)) },
                aoAplicarFormatoFolha = { f, l, a ->
                    aoEnviarEvento(CadastrosEventoUi.AplicarFormatoFolha(f, l, a))
                },
                aoAdicionarExtra = { aoEnviarEvento(CadastrosEventoUi.AdicionarExtraMaterial) },
                aoRemoverExtra = { aoEnviarEvento(CadastrosEventoUi.RemoverExtraMaterial(it)) },
                aoEditarMaterial = { aoEnviarEvento(CadastrosEventoUi.CarregarMaterialParaEdicao(it)) },
                aoDuplicarMaterial = { aoEnviarEvento(CadastrosEventoUi.DuplicarMaterial(it)) },
                aoAlternarAtivo = { aoEnviarEvento(CadastrosEventoUi.AlternarAtivoMaterial(it)) },
                aoCancelarEdicao = { aoEnviarEvento(CadastrosEventoUi.LimparFormularioMaterial) },
                aoSalvarMaterial = { aoEnviarEvento(CadastrosEventoUi.SubmeterMaterial) },
                aoExcluirMaterial = { aoEnviarEvento(CadastrosEventoUi.ExcluirMaterial(it)) }
            )

            SubAbaCadastros.FORNECEDORES -> SecaoCadastroFornecedores(
                materiais = estado.materiais,
                fornecedores = estado.fornecedores,
                ofertas = estado.ofertasFornecedores,
                formulario = estado.formularioFornecedor,
                aoAtualizarFormulario = { aoEnviarEvento(CadastrosEventoUi.AtualizarFormularioFornecedor(it)) },
                aoSalvarFornecedor = { aoEnviarEvento(CadastrosEventoUi.SubmeterFornecedor) },
                aoExcluirFornecedor = { aoEnviarEvento(CadastrosEventoUi.ExcluirFornecedor(it)) },
                aoEditarOferta = { aoEnviarEvento(CadastrosEventoUi.CarregarOfertaParaEdicao(it)) },
                aoSalvarOferta = { aoEnviarEvento(CadastrosEventoUi.SubmeterOfertaFornecedor) },
                aoExcluirOferta = { aoEnviarEvento(CadastrosEventoUi.ExcluirOfertaFornecedor(it)) }
            )

            SubAbaCadastros.FAIXAS -> SecaoCadastroFaixasPreco(
                materiais = estado.materiais,
                materialSelecionado = estado.materialSelecionadoFaixa,
                faixas = estado.faixasDoMaterialSelecionado,
                formulario = estado.formularioFaixa,
                aoAtualizarFormulario = { aoEnviarEvento(CadastrosEventoUi.AtualizarFormularioFaixa(it)) },
                aoSalvarFaixa = { aoEnviarEvento(CadastrosEventoUi.SubmeterFaixaPreco) },
                aoExcluirFaixa = { aoEnviarEvento(CadastrosEventoUi.ExcluirFaixaPreco(it)) }
            )

            SubAbaCadastros.TAXAS_E_META -> SecaoTaxasEMeta(
                taxasAdicionais = estado.taxasAdicionais,
                formulario = estado.formularioTaxaMeta,
                aoAtualizarFormulario = { aoEnviarEvento(CadastrosEventoUi.AtualizarFormularioTaxaMeta(it)) },
                aoSelecionarTipoTaxa = { aoEnviarEvento(CadastrosEventoUi.SelecionarTipoTaxa(it)) },
                aoEditarTaxa = { aoEnviarEvento(CadastrosEventoUi.CarregarTaxaParaEdicao(it)) },
                aoSalvarTaxa = { aoEnviarEvento(CadastrosEventoUi.SubmeterTaxaAdicional) },
                aoExcluirTaxa = { aoEnviarEvento(CadastrosEventoUi.ExcluirTaxaAdicional(it)) },
                aoAtualizarMeta = { aoEnviarEvento(CadastrosEventoUi.SubmeterMetaEstudio) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TelaCadastrosPreview() {
    TemaAtelie {
        TelaCadastros(
            estado = CadastrosEstadoUi(
                nomeProprietaria = "Ateliê",
                mesVigente = "Novembro",
                metaMensal = 4000.0
            ),
            aoEnviarEvento = {}
        )
    }
}
