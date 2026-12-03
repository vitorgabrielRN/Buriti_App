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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.apresentacao.telas.cadastros.FormularioFaixaUi
import br.com.grafica.calculadora.dominio.modelo.CampoMaterial
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.FaixaPreco
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.nucleo.utilitarios.formatarMoedaBr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecaoCadastroFaixasPreco(
    materiais: List<Material>,
    materialSelecionado: Material?,
    faixas: List<FaixaPreco>,
    formulario: FormularioFaixaUi,
    aoAtualizarFormulario: (FormularioFaixaUi) -> Unit,
    aoSalvarFaixa: () -> Unit,
    aoExcluirFaixa: (FaixaPreco) -> Unit
) {
    val tipo = materialSelecionado?.tipo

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
                        text = "Faixas de Preço por Quantidade",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Configure descontos progressivos (ex: 1–5, 6–10, > 10) e diferencie por cor/faces quando aplicável.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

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

                    if (tipo?.exibe(CampoMaterial.COR) == true) {
                        Text("Cor (opcional):", style = MaterialTheme.typography.labelSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = formulario.cor == null,
                                onClick = { aoAtualizarFormulario(formulario.copy(cor = null)) },
                                label = { Text("Qualquer cor") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            )
                            CorImpressao.entries.forEach { cor ->
                                FilterChip(
                                    selected = formulario.cor == cor,
                                    onClick = { aoAtualizarFormulario(formulario.copy(cor = cor)) },
                                    label = { Text(cor.rotulo) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                )
                            }
                        }
                    }

                    if (tipo?.exibe(CampoMaterial.FACES) == true) {
                        Text("Faces (opcional):", style = MaterialTheme.typography.labelSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = formulario.faces == null,
                                onClick = { aoAtualizarFormulario(formulario.copy(faces = null)) },
                                label = { Text("Qualquer face") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            )
                            Faces.entries.forEach { face ->
                                FilterChip(
                                    selected = formulario.faces == face,
                                    onClick = { aoAtualizarFormulario(formulario.copy(faces = face)) },
                                    label = { Text(face.rotulo) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formulario.qtdMinTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(qtdMinTexto = it)) },
                            label = { Text("Qtd Inicial") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formulario.qtdMaxTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(qtdMaxTexto = it)) },
                            label = { Text("Qtd Final (vazio = >)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1.2f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formulario.precoFaixaTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(precoFaixaTexto = it)) },
                            label = { Text("Valor (R$)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    if (tipo == TipoMaterial.LOTE_GRAFICO) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = formulario.precoPorLoteFechado,
                                onCheckedChange = {
                                    aoAtualizarFormulario(formulario.copy(precoPorLoteFechado = it))
                                }
                            )
                            Text(
                                text = "Valor é para o lote fechado (não multiplica pela quantidade)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Button(
                        onClick = aoSalvarFaixa,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Adicionar Faixa")
                    }
                }
            }
        }

        items(faixas, key = { it.id }) { faixa ->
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
                    val maxQtd = faixa.quantidadeMaxima
                    val textoFaixa = if (maxQtd != null) {
                        "${faixa.quantidadeMinima}–$maxQtd"
                    } else {
                        "> ${faixa.quantidadeMinima - 1}"
                    }
                    val tags = buildList {
                        faixa.cor?.let { add(it.rotulo) }
                        faixa.faces?.let { add(it.rotulo) }
                        if (faixa.precoPorLoteFechado) add("Lote fechado")
                    }.joinToString(" · ")

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (tags.isNotBlank()) "Faixa $textoFaixa · $tags" else "Faixa $textoFaixa",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val unidade = if (faixa.precoPorLoteFechado) "lote" else (tipo?.rotuloUnidadePreco ?: "un")
                        Text(
                            text = "${formatarMoedaBr(faixa.precoUnitarioOuFaixa)} $unidade",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    TextButton(onClick = { aoExcluirFaixa(faixa) }) {
                        Text("Remover", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
