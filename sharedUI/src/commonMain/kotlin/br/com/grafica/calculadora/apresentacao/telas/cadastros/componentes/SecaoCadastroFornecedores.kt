package br.com.grafica.calculadora.apresentacao.telas.cadastros.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.apresentacao.telas.cadastros.FormularioFornecedorUi
import br.com.grafica.calculadora.dominio.modelo.Fornecedor
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.OfertaFornecedor
import br.com.grafica.calculadora.nucleo.tema.TemaAtelie
import br.com.grafica.calculadora.nucleo.tema.TemaAtelieTokens
import br.com.grafica.calculadora.nucleo.utilitarios.formatarMoedaBr

@Composable
fun SecaoCadastroFornecedores(
    materiais: List<Material>,
    fornecedores: List<Fornecedor>,
    ofertas: List<OfertaFornecedor>,
    formulario: FormularioFornecedorUi,
    aoAtualizarFormulario: (FormularioFornecedorUi) -> Unit,
    aoSalvarFornecedor: () -> Unit,
    aoExcluirFornecedor: (Fornecedor) -> Unit,
    aoEditarOferta: (OfertaFornecedor) -> Unit,
    aoSalvarOferta: () -> Unit,
    aoExcluirOferta: (OfertaFornecedor) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Gráficas Parceiras (Terceirização)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formulario.nomeFornecedor,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(nomeFornecedor = it)) },
                            label = { Text("Nome da Gráfica (ex: GM PRINT)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formulario.contatoFornecedor,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(contatoFornecedor = it)) },
                            label = { Text("Contato / Obs") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Button(
                        onClick = aoSalvarFornecedor,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Adicionar Fornecedor")
                    }

                    HorizontalDivider()

                    fornecedores.forEach { forn ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(forn.nome, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                if (forn.contatoOuObservacoes.isNotBlank()) {
                                    Text(forn.contatoOuObservacoes, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            TextButton(onClick = { aoExcluirFornecedor(forn) }) {
                                Text("Remover", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (formulario.ofertaEmEdicao) "Editar Vínculo #${formulario.idOfertaEmEdicao}"
                        else "Vincular Preço de Fornecedor ao Produto",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Text("1. Selecione o Fornecedor:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(fornecedores, key = { it.id }) { forn ->
                            FilterChip(
                                selected = formulario.fornecedorSelecionadoId == forn.id,
                                onClick = { aoAtualizarFormulario(formulario.copy(fornecedorSelecionadoId = forn.id)) },
                                label = { Text(forn.nome) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            )
                        }
                    }

                    Text("2. Selecione o Material do Catálogo:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(materiais, key = { it.id }) { mat ->
                            FilterChip(
                                selected = formulario.materialSelecionadoId == mat.id,
                                onClick = { aoAtualizarFormulario(formulario.copy(materialSelecionadoId = mat.id)) },
                                label = { Text(mat.nome) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formulario.precoOfertaTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(precoOfertaTexto = it)) },
                            label = { Text("Valor (R$)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formulario.qtdBaseOfertaTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(qtdBaseOfertaTexto = it)) },
                            label = { Text("Qtd Base") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.8f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formulario.qtdMinOfertaTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(qtdMinOfertaTexto = it)) },
                            label = { Text("Qtd Mín") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.8f),
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formulario.acabamentoOferta,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(acabamentoOferta = it)) },
                            label = { Text("Acabamento no Fornecedor") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formulario.diasOfertaTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(diasOfertaTexto = it)) },
                            label = { Text("Prazo (d)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.6f),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = formulario.divergenciaOferta,
                        onValueChange = { aoAtualizarFormulario(formulario.copy(divergenciaOferta = it)) },
                        label = { Text("Divergência de Material / Observação (ex: Valor 1 folha / 7x5cm)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = aoSalvarOferta,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(if (formulario.ofertaEmEdicao) "Atualizar Oferta" else "Salvar Vínculo de Fornecedor")
                    }
                }
            }
        }

        items(ofertas, key = { it.id }) { oferta ->
            val nomeMat = materiais.find { it.id == oferta.materialId }?.nome ?: "Material #${oferta.materialId}"
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${oferta.nomeFornecedor} -> $nomeMat",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Valor: ${formatarMoedaBr(oferta.precoBase)} (Qtd base ${oferta.quantidadeBase} | Mín ${oferta.quantidadeMinima}) • Prazo: ${oferta.diasProducao}d",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (oferta.observacaoDivergenciaMaterial.isNotBlank()) {
                            Text(
                                text = "Obs: ${oferta.observacaoDivergenciaMaterial}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TemaAtelieTokens.coresSemanticas.sobreAlertaContainer
                            )
                        }
                    }
                    Row {
                        TextButton(onClick = { aoEditarOferta(oferta) }) {
                            Text("Editar", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { aoExcluirOferta(oferta) }) {
                            Text("Excluir", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SecaoCadastroFornecedoresPreview() {
    TemaAtelie {
        SecaoCadastroFornecedores(
            materiais = emptyList(),
            fornecedores = listOf(
                Fornecedor(id = 1, nome = "Gráfica Parceira", contatoOuObservacoes = "WhatsApp (11) 99999-0000", diasProducaoPadrao = 2)
            ),
            ofertas = emptyList(),
            formulario = FormularioFornecedorUi(fornecedorSelecionadoId = 1),
            aoAtualizarFormulario = {},
            aoSalvarFornecedor = {},
            aoExcluirFornecedor = {},
            aoEditarOferta = {},
            aoSalvarOferta = {},
            aoExcluirOferta = {}
        )
    }
}
