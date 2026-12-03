package br.com.grafica.calculadora.apresentacao.telas.cadastros.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import br.com.grafica.calculadora.apresentacao.telas.cadastros.FormularioTaxaMetaUi
import br.com.grafica.calculadora.dominio.modelo.TaxaAdicional
import br.com.grafica.calculadora.dominio.modelo.TipoTaxa
import br.com.grafica.calculadora.nucleo.tema.TemaAtelie
import br.com.grafica.calculadora.nucleo.utilitarios.formatarMoedaBr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecaoTaxasEMeta(
    taxasAdicionais: List<TaxaAdicional>,
    formulario: FormularioTaxaMetaUi,
    aoAtualizarFormulario: (FormularioTaxaMetaUi) -> Unit,
    aoSelecionarTipoTaxa: (TipoTaxa) -> Unit,
    aoEditarTaxa: (TaxaAdicional) -> Unit,
    aoSalvarTaxa: () -> Unit,
    aoExcluirTaxa: (TaxaAdicional) -> Unit,
    aoAtualizarMeta: () -> Unit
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
                        text = "Meta Mensal & Identidade do Dashboard",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formulario.nomeProprietaria,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(nomeProprietaria = it)) },
                            label = { Text("Nome na Saudação") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formulario.mesVigente,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(mesVigente = it)) },
                            label = { Text("Mês Vigente") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = formulario.metaMensalTexto,
                        onValueChange = { aoAtualizarFormulario(formulario.copy(metaMensalTexto = it)) },
                        label = { Text("Meta de Faturamento Mensal (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Button(
                        onClick = aoAtualizarMeta,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Salvar Meta Mensal")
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
                        text = if (formulario.taxaEmEdicao) "Editar Taxa #${formulario.idTaxaEmEdicao}"
                        else "Configurar Taxa Adicional (R$ ou %)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TipoTaxa.entries.forEach { tipo ->
                            FilterChip(
                                selected = formulario.tipoTaxa == tipo,
                                onClick = { aoSelecionarTipoTaxa(tipo) },
                                label = { Text(tipo.rotulo) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formulario.nomeTaxa,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(nomeTaxa = it)) },
                            label = { Text("Nome da Taxa") },
                            modifier = Modifier.weight(1.2f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formulario.valorTaxaTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(valorTaxaTexto = it)) },
                            label = { Text(if (formulario.emPercentual) "Percentual (%)" else "Valor Fixo (R$)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Cobrar em Percentual (%) sobre o subtotal?",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Switch(
                            checked = formulario.emPercentual,
                            onCheckedChange = { aoAtualizarFormulario(formulario.copy(emPercentual = it)) }
                        )
                    }

                    OutlinedTextField(
                        value = formulario.prazoLimiteTexto,
                        onValueChange = { aoAtualizarFormulario(formulario.copy(prazoLimiteTexto = it)) },
                        label = { Text("Prazo-limite em dias (para Urgência / Emergência)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = aoSalvarTaxa,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(if (formulario.taxaEmEdicao) "Atualizar Regra de Taxa" else "Salvar Regra de Taxa")
                    }
                }
            }
        }

        items(taxasAdicionais, key = { it.id }) { taxa ->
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
                            text = taxa.nome,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        val valorFormatado = if (taxa.emPercentual) {
                            "${taxa.valor}% sobre o subtotal"
                        } else {
                            formatarMoedaBr(taxa.valor)
                        }
                        Text(
                            text = "Cobrança: $valorFormatado${taxa.prazoLimiteDias?.let { " • Prazo <= ${it}d" }.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row {
                        TextButton(onClick = { aoEditarTaxa(taxa) }) {
                            Text("Editar", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { aoExcluirTaxa(taxa) }) {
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
private fun SecaoTaxasEMetaPreview() {
    TemaAtelie {
        SecaoTaxasEMeta(
            taxasAdicionais = listOf(
                TaxaAdicional(id = 1, tipoTaxa = TipoTaxa.ENTREGA, nome = "Taxa de Entrega", valor = 15.0)
            ),
            formulario = FormularioTaxaMetaUi(
                nomeProprietaria = "Ateliê",
                mesVigente = "Novembro",
                metaMensalTexto = "4000.0"
            ),
            aoAtualizarFormulario = {},
            aoSelecionarTipoTaxa = {},
            aoEditarTaxa = {},
            aoSalvarTaxa = {},
            aoExcluirTaxa = {},
            aoAtualizarMeta = {}
        )
    }
}
