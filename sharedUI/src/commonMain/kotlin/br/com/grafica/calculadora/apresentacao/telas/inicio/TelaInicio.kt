package br.com.grafica.calculadora.apresentacao.telas.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.apresentacao.telas.inicio.componentes.GavetaDemandas
import androidx.compose.ui.tooling.preview.Preview
import br.com.grafica.calculadora.dominio.modelo.EtapaPipeline
import br.com.grafica.calculadora.dominio.modelo.Pedido
import br.com.grafica.calculadora.nucleo.tema.TemaAtelie
import br.com.grafica.calculadora.nucleo.componentes.CartaoFaturamentoEstudio
import br.com.grafica.calculadora.nucleo.componentes.CartaoMetaMensal
import br.com.grafica.calculadora.nucleo.tema.CorBrancoSecundaria
import br.com.grafica.calculadora.nucleo.tema.CorVinhoContainer
import br.com.grafica.calculadora.nucleo.tema.CorVinhoPrimaria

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
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CartaoMetaMensal(
                            faturamentoAcumulado = estado.faturamentoMensal,
                            metaMensal = estado.metaMensal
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
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(CorVinhoContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = mesVigente.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CorVinhoPrimaria,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(CorVinhoPrimaria)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                }
            }

            Text(
                text = saudacao,
                style = MaterialTheme.typography.displaySmall,
                color = CorVinhoPrimaria,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            shape = RoundedCornerShape(0.dp),
            color = CorBrancoSecundaria,
            shadowElevation = 50.dp,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable { aoSair() }.size(50.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Sair",
                    style = MaterialTheme.typography.labelLarge,
                    color = CorVinhoPrimaria,
                    fontWeight = FontWeight.Bold,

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
                nomeProprietaria = "Ateliê Criativo",
                mesVigente = "Novembro",
                saudacao = "Olá, Ateliê Criativo",
                metaMensal = 5000.0,
                faturamentoMensal = 2450.0,
                pedidosConcluidos = 8,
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
                        etapaPipeline = EtapaPipeline.ORCAMENTO,

                    )
                )
            ),
            aoEnviarEvento = {},
            aoIrParaCalculadora = {},
            aoIrParaQuadro = {},
            aoIrParaPedidos = {},
            aoIrParaCadastros = {},
            aoSelecionarPedido = {} ,

        )
    }
}
