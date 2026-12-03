package br.com.grafica.calculadora.apresentacao.telas.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.apresentacao.telas.inicio.componentes.GavetaDemandas
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.Pedido
import br.com.grafica.calculadora.nucleo.componentes.CartaoMetaMensal
import br.com.grafica.calculadora.nucleo.componentes.LogoBuritiPrints
import br.com.grafica.calculadora.nucleo.tema.TemaAtelie
import br.com.grafica.calculadora.nucleo.tema.TemaAtelieTokens
import br.com.grafica.calculadora.nucleo.utilitarios.formatarMoedaBr

@Composable
fun TelaInicio(
    estado: InicioEstadoUi,
    aoEnviarEvento: (InicioEventoUi) -> Unit,
    aoIrParaCalculadora: () -> Unit,
    aoIrParaQuadro: () -> Unit,
    aoIrParaPedidos: () -> Unit,
    aoIrParaCadastros: () -> Unit,
    aoSelecionarPedido: (Pedido) -> Unit,
    preenchimentoConteudo: PaddingValues = PaddingValues(0.dp)
) {
    val coresSemanticas = TemaAtelieTokens.coresSemanticas

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(preenchimentoConteudo)
    ) {
        GavetaDemandas(
            demandas = estado.demandasPrioritarias,
            aoVerQuadro = aoIrParaQuadro,
            aoClicarDemanda = aoSelecionarPedido,
            aoAvancarEtapa = { pedido -> aoEnviarEvento(InicioEventoUi.AvancarEtapaPedido(pedido)) },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item {
                    CabecalhoInicio(
                        mesVigente = estado.mesVigente,
                        saudacao = estado.saudacao,
                        aoSair = { aoEnviarEvento(InicioEventoUi.SairSessao) }
                    )
                }

                item {
                    CartaoMetaMensal(
                        faturamentoAcumulado = estado.faturamentoMensal,
                        metaMensal = estado.metaMensal
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CartaoIndicadorHome(
                            titulo = "Pedidos finalizados",
                            valor = estado.pedidosConcluidos.toString(),
                            apoio = "de ${estado.totalPedidosRegistrados} no total",
                            icone = Icons.Rounded.CheckCircle,
                            corIconeFundo = coresSemanticas.sucessoContainer,
                            corIcone = coresSemanticas.sobreSucessoContainer,
                            aoClicar = aoIrParaPedidos,
                            modifier = Modifier.weight(1f)
                        )

                        CartaoIndicadorHome(
                            titulo = "A receber",
                            valor = formatarMoedaBr(estado.valorAReceber),
                            apoio = "pendentes",
                            icone = Icons.Rounded.Payments,
                            corIconeFundo = MaterialTheme.colorScheme.tertiaryContainer,
                            corIcone = MaterialTheme.colorScheme.onTertiaryContainer,
                            aoClicar = aoIrParaPedidos,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CabecalhoInicio(
    mesVigente: String,
    saudacao: String,
    aoSair: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LogoBuritiPrints(
            tamanho = 48.dp,
            shape = RoundedCornerShape(14.dp),
            paddingInterno = 4.dp,
            descricaoConteudo = null
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = mesVigente.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }

            Text(
                text = saudacao,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        FilledTonalButton(
            onClick = aoSair,
            shape = MaterialTheme.shapes.medium,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = "Sair da conta",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Sair",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CartaoIndicadorHome(
    titulo: String,
    valor: String,
    apoio: String,
    icone: ImageVector,
    corIconeFundo: Color,
    corIcone: Color,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = aoClicar,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(corIconeFundo),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icone,
                    contentDescription = null,
                    tint = corIcone,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = valor,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = apoio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TelaInicioPreview() {
    TemaAtelie {
        TelaInicio(
            estado = InicioEstadoUi(
                nomeProprietaria = "BuritiPrints",
                mesVigente = "Novembro",
                saudacao = "Olá, BuritiPrints",
                metaMensal = 5000.0,
                faturamentoMensal = 2450.0,
                pedidosConcluidos = 8,
                totalPedidosRegistrados = 12,
                valorAReceber = 1200.0,
                demandasPrioritarias = listOf(
                    Pedido(
                        id = 1,
                        nomeCliente = "Maria Silva",
                        nomeProduto = "Convite de Casamento",
                        especificacaoMaterial = "Papel Opalina",
                        especificacaoGramatura = "240g",
                        especificacaoFormato = "15x21cm",
                        especificacaoAcabamento = "Hot Stamping",
                        especificacaoFaces = "Frente",
                        valorTotalFinal = 450.0,
                        etapaPipeline = EtapaPipeline.ORCAMENTO
                    )
                )
            ),
            aoEnviarEvento = {},
            aoIrParaCalculadora = {},
            aoIrParaQuadro = {},
            aoIrParaPedidos = {},
            aoIrParaCadastros = {},
            aoSelecionarPedido = {}
        )
    }
}
