package br.com.grafica.calculadora.dados.remoto

import kotlinx.coroutines.flow.Flow

data class UsuarioAuthRemoto(
    val uid: String,
    val email: String,
    val nome: String = ""
)

interface FonteRemotaSync {
    fun estaDisponivel(): Boolean
    suspend fun enviarLote(atelieId: String, registros: List<RegistroRemoto>)
    suspend fun buscarColecao(atelieId: String, colecao: ColecaoRemota): List<RegistroRemoto>
    fun observarColecao(atelieId: String, colecao: ColecaoRemota): Flow<List<RegistroRemoto>>
}

interface ProvedorAutenticacaoRemota {
    fun estaDisponivel(): Boolean
    suspend fun entrar(email: String, senha: String): Result<UsuarioAuthRemoto>
    suspend fun cadastrar(nome: String, email: String, senha: String): Result<UsuarioAuthRemoto>
    fun sair()
    fun obterUsuarioAtual(): UsuarioAuthRemoto?
}

interface IdentificadorDispositivo {
    fun obterId(): String
}

interface AgendadorSincronizacao {
    fun agendarSincronizacaoBackground()
}
