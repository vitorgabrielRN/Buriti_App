package br.com.grafica.calculadora.nucleo.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.nucleo.tema.CorDouradoTerciaria
import br.com.grafica.calculadora.nucleo.tema.CorVinhoPrimaria
import calculadora.sharedui.generated.resources.Res
import calculadora.sharedui.generated.resources.logo_colorida
import org.jetbrains.compose.resources.painterResource

/**
 * Logo oficial BuritiPrints padronizado em proporção 1:1 com safe area interna,
 * evitando cortes ou distorções em qualquer densidade de tela.
 */
@Composable
fun LogoBuritiPrints(
    tamanho: Dp = 96.dp,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    exibirBordaDourada: Boolean = true,
    paddingInterno: Dp = 8.dp,
    descricaoConteudo: String? = "Logo BuritiPrints"
) {
    Box(
        modifier = modifier
            .size(tamanho)
            .aspectRatio(1f)
            .clip(shape)
            .background(CorVinhoPrimaria)
            .then(
                if (exibirBordaDourada) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = CorDouradoTerciaria.copy(alpha = 0.72f),
                        shape = shape
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(Res.drawable.logo_colorida),
            contentDescription = descricaoConteudo,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
        )
    }
}

/**
 * Cabeçalho responsivo padronizado com logo opcional e título adaptável para diferentes tamanhos de tela.
 */
@Composable
fun CabecalhoTelaMarca(
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    exibirLogo: Boolean = true,
    acaoDireita: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (exibirLogo) {
            LogoBuritiPrints(
                tamanho = 44.dp,
                shape = RoundedCornerShape(12.dp),
                paddingInterno = 4.dp,
                descricaoConteudo = null
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (!subtitulo.isNullOrBlank()) {
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        acaoDireita?.invoke()
    }
}
