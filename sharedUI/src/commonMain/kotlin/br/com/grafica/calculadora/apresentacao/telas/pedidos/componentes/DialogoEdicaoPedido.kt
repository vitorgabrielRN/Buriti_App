package br.com.grafica.calculadora.apresentacao.telas.pedidos.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import br.com.grafica.calculadora.apresentacao.telas.pedidos.FormularioEdicaoPedidoUi
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.Fornecedor
import br.com.grafica.calculadora.dominio.modelo.Material
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.Pedido
import br.com.grafica.calculadora.dominio.modelo.StatusPagamento
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial
import br.com.grafica.calculadora.nucleo.componentes.CartaoGlass
import br.com.grafica.calculadora.nucleo.tema.CorBrancoSecundaria
import br.com.grafica.calculadora.nucleo.tema.CorDouradoTerciaria
import br.com.grafica.calculadora.nucleo.tema.CorVinhoPrimaria
import br.com.grafica.calculadora.nucleo.tema.TemaAtelie
import br.com.grafica.calculadora.nucleo.utilitarios.formatarMoedaBr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogoEdicaoPedido(
    formulario: FormularioEdicaoPedidoUi,
    produtos: List<Material>,
    fornecedores: List<Fornecedor>,
    aoAtualizarFormulario: (FormularioEdicaoPedidoUi) -> Unit,
    aoSelecionarProduto: (Material) -> Unit,
    aoAlterarModalidade: (ModalidadeProducao) -> Unit,
    aoFechar: () -> Unit,
    aoSalvar: () -> Unit,
    aoExcluir: (Pedido) -> Unit,
    aoAbrirNaCalculadora: (Pedido) -> Unit
) {
    val pedido = formulario.pedidoOriginal

    Dialog(
        onDismissRequest = aoFechar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = CorBrancoSecundaria,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Editar Pedido ${pedido.codigoFormatado}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = CorVinhoPrimaria,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Alterações recalculam o total automaticamente",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { aoAbrirNaCalculadora(pedido) }) {
                        Text("Calculadora ->", color = CorVinhoPrimaria, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider()

                OutlinedTextField(
                    value = formulario.nomeCliente,
                    onValueChange = { aoAtualizarFormulario(formulario.copy(nomeCliente = it)) },
                    label = { Text("Cliente") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = formulario.telefoneCliente,
                        onValueChange = { aoAtualizarFormulario(formulario.copy(telefoneCliente = it)) },
                        label = { Text("Telefone / WhatsApp") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = formulario.dataPrazo,
                        onValueChange = { aoAtualizarFormulario(formulario.copy(dataPrazo = it)) },
                        label = { Text("Prazo (dd/MM)") },
                        modifier = Modifier.weight(0.8f),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = formulario.nomeProduto,
                    onValueChange = { aoAtualizarFormulario(formulario.copy(nomeProduto = it)) },
                    label = { Text("Produto / Item do Pedido") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (produtos.isNotEmpty()) {
                    Text(
                        text = "Trocar por item do catálogo:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        produtos.take(6).forEach { prod ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (formulario.nomeProduto == prod.nome) CorDouradoTerciaria else Color(0xFFF1EBF0)
                                    )
                                    .clickable { aoSelecionarProduto(prod) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = prod.nome,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CorVinhoPrimaria
                                )
                            }
                        }
                    }
                }

                if (formulario.tipoMaterial == TipoMaterial.METRAGEM || formulario.tipoMaterial == TipoMaterial.ADESIVO) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = formulario.larguraCmTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(larguraCmTexto = it)) },
                            label = { Text("Largura") },
                            suffix = { Text("cm") },
                            placeholder = { Text("90") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formulario.alturaCmTexto,
                            onValueChange = { aoAtualizarFormulario(formulario.copy(alturaCmTexto = it)) },
                            label = { Text("Altura") },
                            suffix = { Text("cm") },
                            placeholder = { Text("120") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = formulario.quantidadeTexto,
                        onValueChange = { aoAtualizarFormulario(formulario.copy(quantidadeTexto = it)) },
                        label = { Text("Qtd") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.9f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = formulario.precoUnitarioTexto,
                        onValueChange = { aoAtualizarFormulario(formulario.copy(precoUnitarioTexto = it)) },
                        label = { Text("Valor Unit./Base (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1.2f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = formulario.taxasTexto,
                        onValueChange = { aoAtualizarFormulario(formulario.copy(taxasTexto = it)) },
                        label = { Text("Taxas (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Text(
                    text = "Modalidade e Fornecedor",
                    style = MaterialTheme.typography.labelLarge,
                    color = CorVinhoPrimaria
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ModalidadeProducao.entries.forEach { modo ->
                        FilterChip(
                            selected = formulario.modalidade == modo,
                            onClick = { aoAlterarModalidade(modo) },
                            label = { Text(modo.rotulo) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CorVinhoPrimaria,
                                selectedLabelColor = CorBrancoSecundaria
                            )
                        )
                    }
                }

                if (formulario.modalidade == ModalidadeProducao.TERCEIRIZADA) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val nomesFornecedores = fornecedores.map { it.nome }.ifEmpty { listOf("GM PRINT", "BURITI PRINTS") }
                        nomesFornecedores.forEach { nomeForn ->
                            FilterChip(
                                selected = formulario.nomeFornecedor.equals(nomeForn, ignoreCase = true),
                                onClick = { aoAtualizarFormulario(formulario.copy(nomeFornecedor = nomeForn)) },
                                label = { Text(nomeForn) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CorDouradoTerciaria,
                                    selectedLabelColor = CorVinhoPrimaria
                                )
                            )
                        }
                    }
                }

                Text(
                    text = "Etapa do Pipeline (Quadro do Ateliê)",
                    style = MaterialTheme.typography.labelLarge,
                    color = CorVinhoPrimaria
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EtapaPipeline.entries.forEach { etapa ->
                        FilterChip(
                            selected = formulario.etapaPipeline == etapa,
                            onClick = { aoAtualizarFormulario(formulario.copy(etapaPipeline = etapa)) },
                            label = { Text("${etapa.numeroEtapa}. ${etapa.rotulo}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CorVinhoPrimaria,
                                selectedLabelColor = CorBrancoSecundaria
                            )
                        )
                    }
                }

                Text(
                    text = "Status Financeiro (Pagamento)",
                    style = MaterialTheme.typography.labelLarge,
                    color = CorVinhoPrimaria
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPagamento.entries.forEach { pgto ->
                        FilterChip(
                            selected = formulario.statusPagamento == pgto,
                            onClick = { aoAtualizarFormulario(formulario.copy(statusPagamento = pgto)) },
                            label = { Text(pgto.rotulo) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CorDouradoTerciaria,
                                selectedLabelColor = CorVinhoPrimaria
                            )
                        )
                    }
                }

                CartaoGlass(raioCanto = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total Recalculado",
                                style = MaterialTheme.typography.labelMedium,
                                color = CorBrancoSecundaria.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "Itens: ${formatarMoedaBr(formulario.subtotalRecalculado)} + Taxas: ${formatarMoedaBr(formulario.taxasRecalculadas)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CorBrancoSecundaria.copy(alpha = 0.7f)
                            )
                        }
                        Text(
                            text = formatarMoedaBr(formulario.totalRecalculado),
                            style = MaterialTheme.typography.headlineMedium,
                            color = CorDouradoTerciaria,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { aoExcluir(pedido) }) {
                        Text("Excluir", color = Color(0xFFB91C1C), fontWeight = FontWeight.SemiBold)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = aoFechar) {
                            Text("Cancelar")
                        }
                        Button(
                            onClick = aoSalvar,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CorVinhoPrimaria,
                                contentColor = CorBrancoSecundaria
                            )
                        ) {
                            Text("Salvar Alterações")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DialogoEdicaoPedidoPreview() {
    TemaAtelie {
        val pedido = Pedido(
            id = 10,
            nomeCliente = "Mariana Costa",
            nomeProduto = "Caderno A5",
            especificacaoMaterial = "Sulfite",
            especificacaoGramatura = "90g",
            especificacaoFormato = "A5",
            especificacaoAcabamento = "Colorido",
            especificacaoFaces = "Frente e verso",
            quantidade = 10,
            precoUnitarioAplicado = 25.0,
            subtotalItens = 250.0,
            valorTotalFinal = 250.0
        )
        DialogoEdicaoPedido(
            formulario = FormularioEdicaoPedidoUi.dePedido(pedido),
            produtos = emptyList(),
            fornecedores = emptyList(),
            aoAtualizarFormulario = {},
            aoSelecionarProduto = {},
            aoAlterarModalidade = {},
            aoFechar = {},
            aoSalvar = {},
            aoExcluir = {},
            aoAbrirNaCalculadora = {}
        )
    }
}
