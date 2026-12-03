package br.com.grafica.calculadora.apresentacao.telas.calculadora.componentes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.apresentacao.telas.calculadora.CalculadoraEstadoUi
import br.com.grafica.calculadora.apresentacao.telas.calculadora.CalculadoraEventoUi
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.nucleo.componentes.CartaoSecaoFormulario
import br.com.grafica.calculadora.nucleo.tema.CorBrancoSecundaria
import br.com.grafica.calculadora.nucleo.tema.CorDouradoTerciaria
import br.com.grafica.calculadora.nucleo.tema.CorVinhoContainer
import br.com.grafica.calculadora.nucleo.tema.CorVinhoPrimaria
import br.com.grafica.calculadora.nucleo.utilitarios.formatarMoedaBr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecaoCatalogoProduto(
    estado: CalculadoraEstadoUi,
    aoEnviarEvento: (CalculadoraEventoUi) -> Unit
) {
    val ativosFiltrados = estado.materiaisAtivosFiltrados
    val sugestoes = remember(ativosFiltrados, estado.consultaMaterial) {
        filtrarMateriaisPorIniciais(ativosFiltrados, estado.consultaMaterial)
    }

    CartaoSecaoFormulario(
        titulo = "2. Tipo e Material",
        subtitulo = "Escolha o tipo e busque o material cadastrado"
    ) {
        if (estado.materiais.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CorVinhoContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Nenhum material cadastrado ainda. Cadastre na aba “Painel” para começar a orçar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CorVinhoPrimaria,
                    modifier = Modifier.padding(12.dp)
                )
            }
            return@CartaoSecaoFormulario
        }

        // Chips de filtro por Tipo de Material
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilterChip(
                selected = estado.tipoSelecionado == null,
                onClick = { aoEnviarEvento(CalculadoraEventoUi.SelecionarTipoMaterial(null)) },
                label = { Text("Todos") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CorVinhoPrimaria,
                    selectedLabelColor = CorBrancoSecundaria
                )
            )
            TipoMaterial.entries.forEach { tipo ->
                FilterChip(
                    selected = estado.tipoSelecionado == tipo,
                    onClick = { aoEnviarEvento(CalculadoraEventoUi.SelecionarTipoMaterial(tipo)) },
                    label = { Text(tipo.rotulo) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CorDouradoTerciaria,
                        selectedLabelColor = CorVinhoPrimaria
                    )
                )
            }
        }

        OutlinedTextField(
            value = estado.consultaMaterial,
            onValueChange = { aoEnviarEvento(CalculadoraEventoUi.AlterarBuscaMaterial(it)) },
            label = { Text("Material *") },
            placeholder = { Text("Ex: sulfite, adesivo, fotográfico…") },
            trailingIcon = {
                TextButton(onClick = { aoEnviarEvento(CalculadoraEventoUi.AlternarListaMateriais) }) {
                    Text(if (estado.exibirSugestoesMateriais) "▲" else "▼", color = CorVinhoPrimaria)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (estado.exibirSugestoesMateriais) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = CorBrancoSecundaria,
                shadowElevation = 4.dp,
                tonalElevation = 2.dp
            ) {
                if (sugestoes.isEmpty()) {
                    Text(
                        text = "Nenhum material encontrado para “${estado.consultaMaterial}”.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 280.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        sugestoes.forEachIndexed { indice, material ->
                            ItemSugestaoMaterial(
                                material = material,
                                selecionado = estado.materialSelecionado?.id == material.id,
                                aoSelecionar = { aoEnviarEvento(CalculadoraEventoUi.SelecionarMaterial(material)) }
                            )
                            if (indice < sugestoes.lastIndex) {
                                HorizontalDivider(color = Color(0x14000000))
                            }
                        }
                    }
                }
            }
        }

        estado.materialSelecionado?.let { mat ->
            if (!estado.exibirSugestoesMateriais) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CorVinhoContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "✓ ${mat.nome} (${mat.tipo.rotulo})",
                            style = MaterialTheme.typography.titleSmall,
                            color = CorVinhoPrimaria,
                            fontWeight = FontWeight.Bold
                        )
                        val info = listOf(mat.papel, mat.gramatura, mat.formato)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                        if (info.isNotBlank()) {
                            Text(
                                text = info,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemSugestaoMaterial(
    material: Material,
    selecionado: Boolean,
    aoSelecionar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { aoSelecionar() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = if (selecionado) "✓ ${material.nome}" else material.nome,
            style = MaterialTheme.typography.bodyLarge,
            color = CorVinhoPrimaria,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${material.tipo.rotulo} • ${material.formato.ifBlank { material.papel }} • base ${formatarMoedaBr(material.precoBase)} ${material.tipo.rotuloUnidadePreco}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun filtrarMateriaisPorIniciais(materiais: List<Material>, consulta: String): List<Material> {
    val termo = consulta.trim().lowercase()
    if (termo.isEmpty()) return materiais.sortedBy { it.nome.lowercase() }

    return materiais.mapNotNull { mat ->
        val nome = mat.nome.lowercase()
        val palavras = nome.split(' ', '-', '/').filter { it.isNotBlank() }
        val iniciais = palavras.joinToString("") { it.first().toString() }
        val rank = when {
            nome.startsWith(termo) -> 0
            palavras.any { it.startsWith(termo) } -> 1
            nome.contains(termo) || mat.papel.lowercase().contains(termo) || mat.gramatura.lowercase().contains(termo) -> 2
            ehSubsequencia(termo, iniciais) -> 3
            else -> null
        }
        rank?.let { it to mat }
    }.sortedWith(compareBy({ it.first }, { it.second.nome.lowercase() }))
        .map { it.second }
}

private fun ehSubsequencia(termo: String, alvo: String): Boolean {
    var i = 0
    for (c in alvo) {
        if (i < termo.length && termo[i] == c) i++
    }
    return i == termo.length && termo.isNotEmpty()
}
