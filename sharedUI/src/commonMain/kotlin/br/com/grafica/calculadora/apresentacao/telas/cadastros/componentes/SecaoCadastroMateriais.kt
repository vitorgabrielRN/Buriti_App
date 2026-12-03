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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.apresentacao.telas.cadastros.FormularioMaterialUi
import br.com.grafica.calculadora.dominio.modelo.CampoMaterial
import br.com.grafica.calculadora.dominio.modelo.CobrancaAcabamento
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.nucleo.utilitarios.formatarMoedaBr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecaoCadastroMateriais(
    materiais: List<Material>,
    formulario: FormularioMaterialUi,
    aoSelecionarTipo: (TipoMaterial) -> Unit,
    aoAtualizarFormulario: (FormularioMaterialUi) -> Unit,
    aoAplicarFormatoFolha: (formato: String, larguraCm: String, alturaCm: String) -> Unit,
    aoAdicionarExtra: () -> Unit,
    aoRemoverExtra: (Int) -> Unit,
    aoEditarMaterial: (Material) -> Unit,
    aoDuplicarMaterial: (Material) -> Unit,
    aoAlternarAtivo: (Material) -> Unit,
    aoCancelarEdicao: () -> Unit,
    aoSalvarMaterial: () -> Unit,
    aoExcluirMaterial: (Material) -> Unit
) {
    val tipo = formulario.tipo
    val agrupados = materiais.groupBy { it.tipo }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (formulario.emEdicao) "Editar Material #${formulario.idEmEdicao}"
                        else "Cadastrar Material (Produção Própria)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "1. Tipo de material (define campos e cálculo):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TipoMaterial.entries.forEach { opcaoTipo ->
                            FilterChip(
                                selected = tipo == opcaoTipo,
                                onClick = { aoSelecionarTipo(opcaoTipo) },
                                label = { Text(opcaoTipo.rotulo) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = formulario.nome,
                        onValueChange = { aoAtualizarFormulario(formulario.copy(nome = it)) },
                        label = { Text("Nome do Material (ex: Sulfite A4 75g, Adesivo Glossy)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (tipo.exibe(CampoMaterial.PAPEL) || tipo.exibe(CampoMaterial.GRAMATURA)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (tipo.exibe(CampoMaterial.PAPEL)) {
                                OutlinedTextField(
                                    value = formulario.papel,
                                    onValueChange = { aoAtualizarFormulario(formulario.copy(papel = it)) },
                                    label = { Text("Papel / Substrato") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                            if (tipo.exibe(CampoMaterial.GRAMATURA)) {
                                OutlinedTextField(
                                    value = formulario.gramatura,
                                    onValueChange = { aoAtualizarFormulario(formulario.copy(gramatura = it)) },
                                    label = { Text("Gramatura (ex: 75g, 180g)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                        }
                    }

                    if (tipo.exibe(CampoMaterial.FORMATO)) {
                        OutlinedTextField(
                            value = formulario.formato,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(formato = it)) },
                            label = { Text("Formato (ex: A4, A3, 9x5cm)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    if (tipo == TipoMaterial.ADESIVO || tipo == TipoMaterial.FOLHA_IMPRESSAO) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Folha:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilterChip(
                                selected = formulario.formato.equals("A4", ignoreCase = true),
                                onClick = { aoAplicarFormatoFolha("A4", "21", "29.7") },
                                label = { Text("A4 (21×29,7)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            )
                            FilterChip(
                                selected = formulario.formato.equals("A3", ignoreCase = true),
                                onClick = { aoAplicarFormatoFolha("A3", "29.7", "42") },
                                label = { Text("A3 (29,7×42)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            )
                        }
                    }

                    if (tipo == TipoMaterial.ADESIVO) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = formulario.larguraFolhaCmTexto,
                                onValueChange = { aoAtualizarFormulario(formulario.copy(larguraFolhaCmTexto = it)) },
                                label = { Text("Larg. folha (cm)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = formulario.alturaFolhaCmTexto,
                                onValueChange = { aoAtualizarFormulario(formulario.copy(alturaFolhaCmTexto = it)) },
                                label = { Text("Alt. folha (cm)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = formulario.margemFolhaCmTexto,
                                onValueChange = { aoAtualizarFormulario(formulario.copy(margemFolhaCmTexto = it)) },
                                label = { Text("Margem (cm)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = formulario.espacoEntreItensCmTexto,
                                onValueChange = { aoAtualizarFormulario(formulario.copy(espacoEntreItensCmTexto = it)) },
                                label = { Text("Espaço entre itens (cm)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formulario.precoBaseTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(precoBaseTexto = it)) },
                            label = { Text("Preço ${tipo.rotuloUnidadePreco} (R$)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1.2f),
                            singleLine = true
                        )
                        if (tipo == TipoMaterial.LOTE_GRAFICO) {
                            OutlinedTextField(
                                value = formulario.qtdBaseTexto,
                                onValueChange = { aoAtualizarFormulario(formulario.copy(qtdBaseTexto = it)) },
                                label = { Text("Lote base") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.8f),
                                singleLine = true
                            )
                        }
                        OutlinedTextField(
                            value = formulario.diasProducaoTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(diasProducaoTexto = it)) },
                            label = { Text("Prazo (d)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.7f),
                            singleLine = true
                        )
                    }

                    // Editor de Acabamentos / Recortes
                    if (tipo.exibe(CampoMaterial.ACABAMENTO) || tipo.exibe(CampoMaterial.RECORTE)) {
                        HorizontalDivider()
                        val tituloExtras = if (tipo == TipoMaterial.ADESIVO) "Tipos de recorte" else "Acabamentos opcionais"
                        Text(
                            text = tituloExtras,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = formulario.novoExtraNome,
                                onValueChange = { aoAtualizarFormulario(formulario.copy(novoExtraNome = it)) },
                                label = { Text(if (tipo == TipoMaterial.ADESIVO) "Ex: Recorte especial" else "Ex: Plastificação") },
                                modifier = Modifier.weight(1.3f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = formulario.novoExtraValorTexto,
                                onValueChange = { aoAtualizarFormulario(formulario.copy(novoExtraValorTexto = it)) },
                                label = { Text("Valor (R$)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(0.8f),
                                singleLine = true
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CobrancaAcabamento.entries.forEach { cobr ->
                                    FilterChip(
                                        selected = formulario.novoExtraCobranca == cobr,
                                        onClick = { aoAtualizarFormulario(formulario.copy(novoExtraCobranca = cobr)) },
                                        label = { Text(cobr.rotulo, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    )
                                }
                            }
                            OutlinedButton(onClick = aoAdicionarExtra) {
                                Text("+ Add")
                            }
                        }

                        formulario.listaExtrasAtual.forEachIndexed { idx, extra ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "• ${extra.nome} (${formatarMoedaBr(extra.valor)} · ${extra.cobranca.rotulo})",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { aoRemoverExtra(idx) }) {
                                    Text("Remover", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (formulario.emEdicao) {
                            OutlinedButton(
                                onClick = aoCancelarEdicao,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("Cancelar")
                            }
                        }
                        Button(
                            onClick = aoSalvarMaterial,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(if (formulario.emEdicao) "Atualizar Material" else "Salvar Material")
                        }
                    }
                }
            }
        }

        // Lista agrupada por tipo
        TipoMaterial.entries.forEach { grupoTipo ->
            val listaDoTipo = agrupados[grupoTipo].orEmpty()
            if (listaDoTipo.isNotEmpty()) {
                item(key = "header_${grupoTipo.name}") {
                    Text(
                        text = "${grupoTipo.rotulo} (${listaDoTipo.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                    )
                }

                items(listaDoTipo, key = { it.id }) { mat ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = if (mat.ativo) {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = mat.nome,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (mat.ativo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!mat.ativo) {
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "Inativo",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            val detalhes = listOf(mat.papel, mat.gramatura, mat.formato)
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                            if (detalhes.isNotBlank()) {
                                Text(
                                    text = detalhes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = "Base: ${formatarMoedaBr(mat.precoBase)} ${mat.tipo.rotuloUnidadePreco} • Prazo ${mat.diasProducao}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { aoEditarMaterial(mat) }) {
                                    Text("Editar", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { aoDuplicarMaterial(mat) }) {
                                    Text("Duplicar", color = MaterialTheme.colorScheme.primary)
                                }
                                TextButton(onClick = { aoAlternarAtivo(mat) }) {
                                    Text(if (mat.ativo) "Desativar" else "Ativar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { aoExcluirMaterial(mat) }) {
                                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
