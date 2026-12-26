package br.com.grafica.calculadora.dados.firebase

import br.com.grafica.calculadora.dados.remoto.ProvedorAutenticacaoRemota
import br.com.grafica.calculadora.dados.remoto.UsuarioAuthRemoto
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

class ProvedorAutenticacaoFirebaseImpl(
    private val firebaseAuth: FirebaseAuth
) : ProvedorAutenticacaoRemota {

    override fun estaDisponivel(): Boolean = true

    override suspend fun entrar(email: String, senha: String): Result<UsuarioAuthRemoto> {
        return try {
            val resultado = firebaseAuth.signInWithEmailAndPassword(email.trim(), senha).await()
            val usuario = resultado.user
                ?: return Result.failure(IllegalStateException("Não foi possível obter os dados do usuário após o login."))
            Result.success(usuario.paraUsuarioAuthRemoto())
        } catch (erro: Exception) {
            Result.failure(IllegalStateException(traduzirErroAuth(erro), erro))
        }
    }

    override suspend fun cadastrar(nome: String, email: String, senha: String): Result<UsuarioAuthRemoto> {
        return try {
            val resultado = firebaseAuth.createUserWithEmailAndPassword(email.trim(), senha).await()
            val usuario = resultado.user
                ?: return Result.failure(IllegalStateException("Não foi possível concluir o cadastro do usuário."))
            if (nome.isNotBlank()) {
                runCatching {
                    val perfil = UserProfileChangeRequest.Builder()
                        .setDisplayName(nome.trim())
                        .build()
                    usuario.updateProfile(perfil).await()
                }
            }
            Result.success(usuario.paraUsuarioAuthRemoto(nomeFallback = nome.trim()))
        } catch (erro: Exception) {
            Result.failure(IllegalStateException(traduzirErroAuth(erro), erro))
        }
    }

    override fun sair() {
        firebaseAuth.signOut()
    }

    override fun obterUsuarioAtual(): UsuarioAuthRemoto? =
        firebaseAuth.currentUser?.paraUsuarioAuthRemoto()

    private fun FirebaseUser.paraUsuarioAuthRemoto(nomeFallback: String = ""): UsuarioAuthRemoto =
        UsuarioAuthRemoto(
            uid = uid,
            email = email.orEmpty(),
            nome = displayName?.takeIf { it.isNotBlank() } ?: nomeFallback
        )

    private fun traduzirErroAuth(erro: Throwable): String = when (erro) {
        is FirebaseNetworkException ->
            "Sem conexão com a internet. Verifique sua rede e tente novamente."
        is FirebaseAuthWeakPasswordException ->
            "A senha é muito fraca. Utilize pelo menos 6 caracteres."
        is FirebaseAuthInvalidCredentialsException ->
            "E-mail ou senha inválidos."
        is FirebaseAuthInvalidUserException ->
            "Conta não encontrada ou desativada."
        is FirebaseAuthUserCollisionException ->
            "Já existe uma conta cadastrada com este e-mail."
        else ->
            erro.localizedMessage ?: "Erro ao autenticar no Firebase."
    }
}
