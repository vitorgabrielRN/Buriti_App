package br.com.grafica.calculadora.apresentacao.telas.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.grafica.calculadora.nucleo.componentes.LogoBuritiPrints
import br.com.grafica.calculadora.nucleo.tema.CorBrancoSecundaria
import br.com.grafica.calculadora.nucleo.tema.CorDouradoTerciaria
import br.com.grafica.calculadora.nucleo.tema.CorVinhoPrimaria
import br.com.grafica.calculadora.nucleo.tema.CorVinhoProfundo
import br.com.grafica.calculadora.nucleo.tema.TemaAtelie

@Composable
fun TelaLogin(
    estado: LoginEstadoUi,
    aoEnviarEvento: (LoginEventoUi) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(CorVinhoProfundo, CorVinhoPrimaria)
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LogoBuritiPrints(
                tamanho = 112.dp,
                shape = RoundedCornerShape(28.dp),
                paddingInterno = 8.dp
            )

            Text(
                text = if (estado.modoCadastro) "Criar conta — BuritiPrints" else "BuritiPrints",
                style = MaterialTheme.typography.headlineMedium,
                color = CorBrancoSecundaria,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (estado.modoCadastro)
                    "Configure seu perfil local para personalizar metas, faturamento e orçamentos."
                else
                    "Acesse sua gráfica com e-mail/login e senha cadastrados.",
                style = MaterialTheme.typography.bodyMedium,
                color = CorBrancoSecundaria.copy(alpha = 0.82f),
                textAlign = TextAlign.Center
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (estado.mensagemErro != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = estado.mensagemErro,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (estado.modoCadastro) {
                        OutlinedTextField(
                            value = estado.nome,
                            onValueChange = { aoEnviarEvento(LoginEventoUi.AlterarNome(it)) },
                            label = { Text("Seu nome ou nome da gráfica") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = estado.email,
                        onValueChange = { aoEnviarEvento(LoginEventoUi.AlterarEmail(it)) },
                        label = { Text("E-mail ou Login") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = estado.senha,
                        onValueChange = { aoEnviarEvento(LoginEventoUi.AlterarSenha(it)) },
                        label = { Text("Senha") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { aoEnviarEvento(LoginEventoUi.Submeter) },
                        enabled = !estado.carregando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (estado.carregando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = CorDouradoTerciaria,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (estado.modoCadastro) "Cadastrar e Entrar" else "Entrar",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    TextButton(
                        onClick = { aoEnviarEvento(LoginEventoUi.AlternarModoCadastro) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = if (estado.modoCadastro)
                                "Já tem uma conta? Faça login"
                            else
                                "Primeiro acesso? Criar conta",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun TelaLoginPreview() {
    TemaAtelie {
        TelaLogin(
            estado = LoginEstadoUi(modoCadastro = false),
            aoEnviarEvento = {}
        )
    }
}
