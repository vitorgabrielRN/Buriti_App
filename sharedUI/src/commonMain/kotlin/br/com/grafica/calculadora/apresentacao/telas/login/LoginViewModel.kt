package br.com.grafica.calculadora.apresentacao.telas.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.grafica.calculadora.dominio.repositorio.MaterialRepositorio
import br.com.grafica.calculadora.dominio.repositorio.TaxaRepositorio
import br.com.grafica.calculadora.dominio.repositorio.UsuarioRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val usuarioRepositorio: UsuarioRepositorio,
    private val taxaRepositorio: TaxaRepositorio,
    private val materialRepositorio: MaterialRepositorio
) : ViewModel() {

    private val _state = MutableStateFlow(LoginEstadoUi())
    val state: StateFlow<LoginEstadoUi> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            taxaRepositorio.garantirDadosIniciais()
            materialRepositorio.garantirDadosIniciais()
        }
        observarSessao()
    }

    private fun observarSessao() {
        viewModelScope.launch {
            usuarioRepositorio.observarUsuarioLogado().collect { usuario ->
                _state.update { it.copy(usuarioAutenticado = usuario != null) }
            }
        }
    }

    fun aoReceberEvento(evento: LoginEventoUi) {
        when (evento) {
            is LoginEventoUi.AlterarNome ->
                _state.update { it.copy(nome = evento.nome, mensagemErro = null) }

            is LoginEventoUi.AlterarEmail ->
                _state.update { it.copy(email = evento.email, mensagemErro = null) }

            is LoginEventoUi.AlterarSenha ->
                _state.update { it.copy(senha = evento.senha, mensagemErro = null) }

            LoginEventoUi.AlternarModoCadastro ->
                _state.update {
                    it.copy(
                        modoCadastro = !it.modoCadastro,
                        mensagemErro = null
                    )
                }

            LoginEventoUi.LimparErro ->
                _state.update { it.copy(mensagemErro = null) }

            LoginEventoUi.Submeter -> submeter()
        }
    }

    private fun submeter() {
        val atual = _state.value
        if (atual.carregando) return

        viewModelScope.launch {
            _state.update { it.copy(carregando = true, mensagemErro = null) }

            val resultado = if (atual.modoCadastro) {

                usuarioRepositorio.cadastrar(
                    nome = atual.nome,
                    email = atual.email,
                    senha = atual.senha,
                )
            } else {
                usuarioRepositorio.entrar(
                    email = atual.email,
                    senha = atual.senha
                )
            }

            resultado.fold(
                onSuccess = {
                    _state.update {
                        it.copy(
                            carregando = false,
                            usuarioAutenticado = true,
                            senha = "",
                            mensagemErro = null
                        )
                    }
                },
                onFailure = { erro ->
                    _state.update {
                        it.copy(
                            carregando = false,
                            mensagemErro = erro.message ?: "Não foi possível autenticar."
                        )
                    }
                }
            )
        }
    }
}
