package br.com.grafica.calculadora.apresentacao.telas.calculadora.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.apresentacao.telas.calculadora.CalculadoraEstadoUi
import br.com.grafica.calculadora.apresentacao.telas.calculadora.CalculadoraEventoUi
import br.com.grafica.calculadora.dominio.modelo.CampoMaterial
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.nucleo.componentes.CartaoSecaoFormulario
import br.com.grafica.calculadora.nucleo.tema.CorBrancoSecundaria
import br.com.grafica.calculadora.nucleo.tema.CorDouradoContainer
import br.com.grafica.calculadora.nucleo.tema.CorDouradoTerciaria
import br.com.grafica.calculadora.nucleo.tema.CorVinhoContainer
import br.com.grafica.calculadora.nucleo.tema.CorVinhoPrimaria
import br.com.grafica.calculadora.nucleo.utilitarios.formatarMoedaBr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecaoMedidasEFaixas(
    estado: CalculadoraEstadoUi,
    aoEnviarEvento: (CalculadoraEventoUi) -> Unit
) {
    val material = estado.materialSelecionado ?: return
    val tipo = material.tipo
    val orcamento = estado.orcamentoCalculado

    val faixasMaterial = remember(estado.faixasPreco, material, estado.corImpressao, estado.faces) {
        estado.faixasPreco.filter { faixa ->
            faixa.materialId == material.id &&
                faixa.ofertaFornecedorId == null &&
                (faixa.cor == null || !tipo.exibe(CampoMaterial.COR) || faixa.cor == estado.corImpressao) &&
                (faixa.faces == null || !tipo.exibe(CampoMaterial.FACES) || faixa.faces == estado.faces)
        }
    }

    val qtdMinima = material.quantidadeMinima.coerceAtLeast(1)
    val atalhos = remember(tipo, qtdMinima) {
        val base = when (tipo) {
            TipoMaterial.FOLHA_IMPRESSAO -> listOf(1, 5, 10, 20, 50, 100)
            TipoMaterial.ADESIVO -> listOf(20, 50, 100, 200, 500)
            TipoMaterial.METRAGEM -> listOf(1, 2, 5, 10)
            TipoMaterial.LOTE_GRAFICO -> listOf(100, 250, 500, 1000)
            TipoMaterial.ENCADERNACAO -> listOf(1, 2, 5, 10, 20)
        }
        base.filter { it >= qtdMinima }.ifEmpty { listOf(qtdMinima) }
    }
    val passo = if (tipo == TipoMaterial.LOTE_GRAFICO && material.quantidadeBase > 1) material.quantidadeBase else 1

    CartaoSecaoFormulario(
        titulo = "3. Configuração (${tipo.rotulo})",
        subtitulo = "Preço ${tipo.rotuloUnidadePreco}"
    ) {
        // ---------- Toggle opcional de aproveitamento para FOLHA_IMPRESSAO ----------
        if (tipo == TipoMaterial.FOLHA_IMPRESSAO) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Item menor que a folha (ex: tags, etiquetas)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CorVinhoPrimaria,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Calcula quantos cabem por folha ${material.formato.ifBlank { "A4" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = estado.usarAproveitamentoFolha,
                    onCheckedChange = { aoEnviarEvento(CalculadoraEventoUi.AlternarAproveitamentoFolha(it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = CorDouradoTerciaria, checkedTrackColor = CorVinhoPrimaria)
                )
            }
        }

        // ---------- Dimensões em cm (METRAGEM, ADESIVO ou FOLHA com aproveitamento) ----------
        val exibirDimensoesCm = tipo.exibe(CampoMaterial.DIMENSOES_CM) ||
            tipo.exibe(CampoMaterial.DIMENSOES_ITEM_CM) ||
            (tipo == TipoMaterial.FOLHA_IMPRESSAO && estado.usarAproveitamentoFolha)

        if (exibirDimensoesCm) {
            val tituloMedidas = when {
                tipo == TipoMaterial.METRAGEM -> "📐 Medidas da Peça (cm → m²)"
                tipo == TipoMaterial.ADESIVO -> "📐 Tamanho do Adesivo (cm) · Folha ${material.formato.ifBlank { "A4" }}"
                else -> "📐 Tamanho do Item na Folha (cm)"
            }
            Surface(shape = RoundedCornerShape(12.dp), color = CorDouradoContainer, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tituloMedidas,
                        style = MaterialTheme.typography.labelLarge,
                        color = CorVinhoPrimaria,
                        fontWeight = FontWeight.Bold
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = estado.larguraCmTexto,
                            onValueChange = { aoEnviarEvento(CalculadoraEventoUi.AlterarLarguraCm(it)) },
                            label = { Text("Largura") },
                            placeholder = { Text(if (tipo == TipoMaterial.METRAGEM) "90" else "3") },
                            suffix = { Text("cm") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = estado.alturaCmTexto,
                            onValueChange = { aoEnviarEvento(CalculadoraEventoUi.AlterarAlturaCm(it)) },
                            label = { Text("Altura") },
                            placeholder = { Text(if (tipo == TipoMaterial.METRAGEM) "120" else "3") },
                            suffix = { Text("cm") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    if (orcamento != null && (tipo == TipoMaterial.ADESIVO || estado.usarAproveitamentoFolha)) {
                        if (!orcamento.itemCabeNaFolha) {
                            Text(
                                text = "⚠️ Este tamanho não cabe na área útil da folha (${material.larguraFolhaCm}×${material.alturaFolhaCm} cm).",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = "✓ Cabem ${orcamento.itensPorFolha} por folha → ${orcamento.folhasNecessarias} folha(s) necessária(s)",
                                style = MaterialTheme.typography.labelMedium,
                                color = CorVinhoPrimaria,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // ---------- Páginas (ENCADERNACAO) ----------
        if (tipo.exibe(CampoMaterial.PAGINAS)) {
            OutlinedTextField(
                value = estado.paginasTexto,
                onValueChange = { aoEnviarEvento(CalculadoraEventoUi.AlterarPaginas(it)) },
                label = { Text("Quantidade de páginas por exemplar") },
                suffix = { Text("págs") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        // ---------- Quantidade com stepper ----------
        val rotuloQtd = when {
            tipo == TipoMaterial.ADESIVO -> "Quantidade de adesivos"
            tipo == TipoMaterial.ENCADERNACAO -> "Quantidade de apostilas"
            tipo == TipoMaterial.FOLHA_IMPRESSAO && !estado.usarAproveitamentoFolha -> "Quantidade de folhas"
            else -> "Quantidade (unidades)"
        }
        Text(rotuloQtd, style = MaterialTheme.typography.labelLarge, color = CorVinhoPrimaria)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BotaoStepper("−") { aoEnviarEvento(CalculadoraEventoUi.IncrementarQuantidade(-passo)) }
            OutlinedTextField(
                value = estado.quantidadeTexto,
                onValueChange = { aoEnviarEvento(CalculadoraEventoUi.AlterarQuantidade(it)) },
                suffix = { Text(if (tipo == TipoMaterial.FOLHA_IMPRESSAO && !estado.usarAproveitamentoFolha) "fls" else "un") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            BotaoStepper("+") { aoEnviarEvento(CalculadoraEventoUi.IncrementarQuantidade(passo)) }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            atalhos.forEach { q ->
                FilterChip(
                    selected = estado.quantidadeTexto == q.toString(),
                    onClick = { aoEnviarEvento(CalculadoraEventoUi.SelecionarQuantidadeRapida(q)) },
                    label = { Text("$q") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CorDouradoTerciaria,
                        selectedLabelColor = CorVinhoPrimaria
                    )
                )
            }
        }

        // ---------- Cor & Faces (apenas se o tipo exibir) ----------
        if (tipo.exibe(CampoMaterial.COR) || tipo.exibe(CampoMaterial.FACES)) {
            Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFAF6F9), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (tipo.exibe(CampoMaterial.COR)) {
                        Text("Cor de impressão", style = MaterialTheme.typography.labelMedium, color = CorVinhoPrimaria, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CorImpressao.entries.forEach { cor ->
                                FilterChip(
                                    selected = estado.corImpressao == cor,
                                    onClick = { aoEnviarEvento(CalculadoraEventoUi.SelecionarCor(cor)) },
                                    label = { Text(cor.rotulo) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CorVinhoPrimaria,
                                        selectedLabelColor = CorBrancoSecundaria
                                    )
                                )
                            }
                        }
                    }
                    if (tipo.exibe(CampoMaterial.FACES)) {
                        Text("Faces", style = MaterialTheme.typography.labelMedium, color = CorVinhoPrimaria, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Faces.entries.forEach { face ->
                                FilterChip(
                                    selected = estado.faces == face,
                                    onClick = { aoEnviarEvento(CalculadoraEventoUi.SelecionarFaces(face)) },
                                    label = { Text(face.rotulo) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CorVinhoPrimaria,
                                        selectedLabelColor = CorBrancoSecundaria
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // ---------- Recorte (ADESIVO) ----------
        if (tipo.exibe(CampoMaterial.RECORTE) && material.recortes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tipo de recorte", style = MaterialTheme.typography.labelLarge, color = CorVinhoPrimaria)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    material.recortes.forEach { recorte ->
                        val label = if (recorte.valor > 0.0) {
                            "${recorte.nome} (+${formatarMoedaBr(recorte.valor)})"
                        } else recorte.nome
                        FilterChip(
                            selected = estado.recorteSelecionado?.nome == recorte.nome,
                            onClick = { aoEnviarEvento(CalculadoraEventoUi.SelecionarRecorte(recorte)) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CorDouradoTerciaria,
                                selectedLabelColor = CorVinhoPrimaria
                            )
                        )
                    }
                }
            }
        }

        // ---------- Acabamentos opcionais (multi-seleção) ----------
        if (tipo.exibe(CampoMaterial.ACABAMENTO) && material.acabamentos.isNotEmpty()) {
            Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFAF6F9), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Acabamentos opcionais", style = MaterialTheme.typography.labelLarge, color = CorVinhoPrimaria, fontWeight = FontWeight.Bold)
                    material.acabamentos.forEach { acab ->
                        val marcado = estado.acabamentosSelecionados.any { it.nome == acab.nome }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { aoEnviarEvento(CalculadoraEventoUi.AlternarAcabamento(acab)) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = marcado,
                                onCheckedChange = { aoEnviarEvento(CalculadoraEventoUi.AlternarAcabamento(acab)) },
                                colors = CheckboxDefaults.colors(checkedColor = CorVinhoPrimaria)
                            )
                            Text(
                                text = "${acab.nome} (+${formatarMoedaBr(acab.valor)} · ${acab.cobranca.rotulo})",
                                style = MaterialTheme.typography.bodySmall,
                                color = CorVinhoPrimaria
                            )
                        }
                    }
                }
            }
        }

        // ---------- Subtotal ----------
        if (orcamento != null) {
            Surface(shape = RoundedCornerShape(14.dp), color = CorVinhoPrimaria, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val resumoCalculo = when {
                            tipo == TipoMaterial.ADESIVO || (tipo == TipoMaterial.FOLHA_IMPRESSAO && estado.usarAproveitamentoFolha) ->
                                "${orcamento.folhasNecessarias} fls × ${formatarMoedaBr(orcamento.precoUnitarioAplicado)}"
                            tipo == TipoMaterial.ENCADERNACAO ->
                                "${orcamento.paginas} págs × ${orcamento.quantidadeEfetiva} un × ${formatarMoedaBr(orcamento.precoUnitarioAplicado)}"
                            else ->
                                "${orcamento.quantidadeEfetiva} × ${formatarMoedaBr(orcamento.precoUnitarioAplicado)}"
                        }
                        Text(
                            text = resumoCalculo,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = orcamento.descricaoFaixaAplicada,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Text(
                        text = "= ${formatarMoedaBr(orcamento.subtotalItens)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = CorDouradoTerciaria,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            if (!orcamento.atendeQuantidadeMinima) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⚠️ Quantidade abaixo do mínimo (${orcamento.quantidadeMinimaExigida}).",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // ---------- Tabela de faixas aplicáveis ----------
        if (faixasMaterial.isNotEmpty()) {
            val qtdRef = when {
                tipo == TipoMaterial.ADESIVO || (tipo == TipoMaterial.FOLHA_IMPRESSAO && estado.usarAproveitamentoFolha) ->
                    orcamento?.folhasNecessarias ?: 1
                tipo == TipoMaterial.ENCADERNACAO ->
                    (estado.paginasTexto.toIntOrNull() ?: 1) * (estado.quantidadeTexto.toIntOrNull() ?: 1)
                else -> estado.quantidadeTexto.toIntOrNull() ?: 1
            }
            Surface(shape = RoundedCornerShape(12.dp), color = CorVinhoContainer, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Tabela de faixas (${tipo.rotuloUnidadePreco})", style = MaterialTheme.typography.labelLarge, color = CorVinhoPrimaria, fontWeight = FontWeight.Bold)
                    faixasMaterial.forEach { faixa ->
                        val maxQtd = faixa.quantidadeMaxima
                        val ativa = qtdRef >= faixa.quantidadeMinima && (maxQtd == null || qtdRef <= maxQtd)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (ativa) CorDouradoTerciaria else Color.Transparent)
                                .clickable {
                                    if (tipo != TipoMaterial.ADESIVO && tipo != TipoMaterial.ENCADERNACAO) {
                                        aoEnviarEvento(CalculadoraEventoUi.SelecionarQuantidadeRapida(faixa.quantidadeMinima))
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (maxQtd != null) "${faixa.quantidadeMinima}–$maxQtd" else "> ${faixa.quantidadeMinima - 1}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (ativa) FontWeight.Bold else FontWeight.Normal,
                                color = CorVinhoPrimaria
                            )
                            Text(
                                text = formatarMoedaBr(faixa.precoUnitarioOuFaixa) + if (faixa.precoPorLoteFechado) " (lote)" else " ${tipo.rotuloUnidadePreco}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = CorVinhoPrimaria
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = estado.precoPersonalizadoTexto,
            onValueChange = { aoEnviarEvento(CalculadoraEventoUi.AlterarPrecoPersonalizado(it)) },
            label = { Text("Valor manual ${tipo.rotuloUnidadePreco} (opcional)") },
            placeholder = { Text("Automático: ${formatarMoedaBr(orcamento?.precoUnitarioAplicado ?: 0.0)}") },
            prefix = { Text("R$ ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}

@Composable
private fun BotaoStepper(rotulo: String, aoClicar: () -> Unit) {
    FilledTonalButton(
        onClick = aoClicar,
        modifier = Modifier.size(56.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(rotulo, style = MaterialTheme.typography.titleLarge, color = CorVinhoPrimaria, fontWeight = FontWeight.Bold)
        }
    }
}
