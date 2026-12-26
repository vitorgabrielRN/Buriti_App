package br.com.grafica.calculadora.dados.remoto

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class FonteRemotaOfflineNoOp : FonteRemotaSync {
    override fun estaDisponivel(): Boolean = false
    override suspend fun enviarLote(atelieId: String, registros: List<RegistroRemoto>) = Unit
    override suspend fun buscarColecao(atelieId: String, colecao: ColecaoRemota): List<RegistroRemoto> = emptyList()
    override fun observarColecao(atelieId: String, colecao: ColecaoRemota): Flow<List<RegistroRemoto>> = emptyFlow()
}

class ProvedorAutenticacaoOfflineNoOp : ProvedorAutenticacaoRemota {
    override fun estaDisponivel(): Boolean = false
    override suspend fun entrar(email: String, senha: String): Result<UsuarioAuthRemoto> =
        Result.failure(IllegalStateException("Autenticação remota indisponível."))
    override suspend fun cadastrar(nome: String, email: String, senha: String): Result<UsuarioAuthRemoto> =
        Result.failure(IllegalStateException("Autenticação remota indisponível."))
    override fun sair() = Unit
    override fun obterUsuarioAtual(): UsuarioAuthRemoto? = null
}

class IdentificadorDispositivoPadrao : IdentificadorDispositivo {
    override fun obterId(): String = "dispositivo-local"
}

class AgendadorSincronizacaoNoOp : AgendadorSincronizacao {
    override fun agendarSincronizacaoBackground() = Unit
}
