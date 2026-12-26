package br.com.grafica.calculadora.dados.repositorio

import br.com.grafica.calculadora.dados.local.dao.UsuarioDao
import br.com.grafica.calculadora.dados.local.entidade.UsuarioEntidade
import br.com.grafica.calculadora.dados.local.gerarUuid
import br.com.grafica.calculadora.dados.local.mapeador.paraDominio
import br.com.grafica.calculadora.dados.local.tempoAtualMillis
import br.com.grafica.calculadora.dados.remoto.ProvedorAutenticacaoRemota
import br.com.grafica.calculadora.dominio.modelo.Usuario
import br.com.grafica.calculadora.dominio.repositorio.UsuarioRepositorio
import br.com.grafica.calculadora.dominio.sincronizacao.SincronizadorAtelie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UsuarioRepositorioImpl(
    private val usuarioDao: UsuarioDao,
    private val provedorAutenticacaoRemota: ProvedorAutenticacaoRemota,
    private val sincronizador: SincronizadorAtelie
) : UsuarioRepositorio {

    override fun observarUsuarioLogado(): Flow<Usuario?> =
        usuarioDao.observarUsuarioLogado().map { it?.paraDominio() }

    override suspend fun obterUsuarioLogado(): Usuario? =
        usuarioDao.obterUsuarioLogado()?.paraDominio()

    override suspend fun entrar(email: String, senha: String): Result<Usuario> = runCatching {
        val emailLimpo = email.trim()
        require(emailLimpo.isNotBlank()) { "Informe o e-mail ou login." }
        require(senha.isNotBlank()) { "Informe a senha." }

        if (provedorAutenticacaoRemota.estaDisponivel()) {
            val resultadoRemoto = provedorAutenticacaoRemota.entrar(emailLimpo, senha)
            if (resultadoRemoto.isSuccess) {
                val authRemoto = resultadoRemoto.getOrThrow()
                val existente = usuarioDao.buscarPorEmail(emailLimpo) ?: usuarioDao.buscarPrimeiroAtivo()
                usuarioDao.deslogarTodos()
                val usuarioFinal = if (existente != null) {
                    val atualizado = existente.copy(
                        uuid = existente.uuid.takeIf { it.isNotBlank() } ?: gerarUuid(),
                        email = emailLimpo,
                        senha = senha,
                        nome = existente.nome.ifBlank { authRemoto.nome.ifBlank { "Ateliê" } },
                        logado = true,
                        pendenteSync = false
                    )
                    usuarioDao.atualizar(atualizado)
                    atualizado
                } else {
                    val novo = UsuarioEntidade(
                        uuid = gerarUuid(),
                        nome = authRemoto.nome.ifBlank { "Ateliê" },
                        email = emailLimpo,
                        senha = senha,
                        mesVigente = "Mês Atual",
                        metaMensal = 0.0,
                        modoEstudioAtivo = true,
                        logado = true,
                        atualizadoEm = tempoAtualMillis(),
                        deletado = false,
                        pendenteSync = false
                    )
                    val id = usuarioDao.inserir(novo)
                    novo.copy(id = id)
                }
                sincronizador.iniciarObservacaoTempoReal()
                sincronizador.sincronizarAgora()
                return@runCatching usuarioFinal.paraDominio()
            } else {
                val erro = resultadoRemoto.exceptionOrNull()
                val msg = erro?.message.orEmpty()
                val erroDeRede = listOf("internet", "rede", "network", "conexão", "offline", "unavailable")
                    .any { termo -> msg.contains(termo, ignoreCase = true) }
                val local = usuarioDao.buscarPorEmail(emailLimpo)
                if (erroDeRede && local != null && local.senha == senha) {
                    usuarioDao.deslogarTodos()
                    usuarioDao.definirLogado(local.id)
                    return@runCatching local.copy(logado = true).paraDominio()
                }
                throw erro ?: IllegalStateException("Não foi possível autenticar.")
            }
        }

        val encontrado = usuarioDao.buscarPorEmail(emailLimpo)
            ?: throw IllegalArgumentException("Usuário não encontrado. Crie sua conta abaixo.")

        if (encontrado.senha != senha) {
            throw IllegalArgumentException("Senha incorreta.")
        }

        usuarioDao.deslogarTodos()
        usuarioDao.definirLogado(encontrado.id)
        encontrado.copy(logado = true).paraDominio()
    }

    override suspend fun cadastrar(
        nome: String,
        email: String,
        senha: String,
        metaMensal: Double,
        mesVigente: String
    ): Result<Usuario> = runCatching {
        val nomeLimpo = nome.trim()
        val emailLimpo = email.trim()
        require(nomeLimpo.isNotBlank()) { "Informe o nome do responsável ou ateliê." }
        require(emailLimpo.isNotBlank()) { "Informe um e-mail ou login." }
        require(senha.length >= 6) { "A senha deve ter pelo menos 6 caracteres." }

        if (provedorAutenticacaoRemota.estaDisponivel()) {
            provedorAutenticacaoRemota.cadastrar(nomeLimpo, emailLimpo, senha).getOrThrow()
            usuarioDao.deslogarTodos()
            val existente = usuarioDao.buscarPorEmail(emailLimpo)
            val agora = tempoAtualMillis()
            val entidadeFinal = if (existente != null) {
                val atualizado = existente.copy(
                    uuid = existente.uuid.takeIf { it.isNotBlank() } ?: gerarUuid(),
                    nome = nomeLimpo,
                    email = emailLimpo,
                    senha = senha,
                    mesVigente = mesVigente.ifBlank { "Mês Atual" },
                    metaMensal = metaMensal.coerceAtLeast(0.0),
                    modoEstudioAtivo = true,
                    logado = true,
                    atualizadoEm = agora,
                    deletado = false,
                    pendenteSync = true
                )
                usuarioDao.atualizar(atualizado)
                atualizado
            } else {
                val novo = UsuarioEntidade(
                    uuid = gerarUuid(),
                    nome = nomeLimpo,
                    email = emailLimpo,
                    senha = senha,
                    mesVigente = mesVigente.ifBlank { "Mês Atual" },
                    metaMensal = metaMensal.coerceAtLeast(0.0),
                    modoEstudioAtivo = true,
                    logado = true,
                    atualizadoEm = agora,
                    deletado = false,
                    pendenteSync = true
                )
                val novoId = usuarioDao.inserir(novo)
                novo.copy(id = novoId)
            }
            sincronizador.iniciarObservacaoTempoReal()
            sincronizador.notificarAlteracaoLocal()
            return@runCatching entidadeFinal.paraDominio()
        }

        val existente = usuarioDao.buscarPorEmail(emailLimpo)
        if (existente != null) {
            throw IllegalArgumentException("Já existe uma conta cadastrada com este e-mail/login.")
        }

        usuarioDao.deslogarTodos()
        val agora = tempoAtualMillis()
        val entidade = UsuarioEntidade(
            uuid = gerarUuid(),
            nome = nomeLimpo,
            email = emailLimpo,
            senha = senha,
            mesVigente = mesVigente.ifBlank { "Mês Atual" },
            metaMensal = metaMensal.coerceAtLeast(0.0),
            modoEstudioAtivo = true,
            logado = true,
            atualizadoEm = agora,
            deletado = false,
            pendenteSync = true
        )
        val novoId = usuarioDao.inserir(entidade)
        entidade.copy(id = novoId).paraDominio()
    }

    override suspend fun atualizarMetaEPerfil(
        nome: String,
        metaMensal: Double,
        mesVigente: String,
        modoEstudioAtivo: Boolean
    ) {
        val atual = usuarioDao.obterUsuarioLogado() ?: return
        usuarioDao.atualizar(
            atual.copy(
                uuid = atual.uuid.takeIf { it.isNotBlank() } ?: gerarUuid(),
                nome = nome.ifBlank { atual.nome },
                metaMensal = metaMensal.coerceAtLeast(0.0),
                mesVigente = mesVigente.ifBlank { atual.mesVigente },
                modoEstudioAtivo = modoEstudioAtivo,
                atualizadoEm = tempoAtualMillis(),
                pendenteSync = true
            )
        )
        sincronizador.notificarAlteracaoLocal()
    }

    override suspend fun sair() {
        sincronizador.pararObservacaoTempoReal()
        provedorAutenticacaoRemota.sair()
        usuarioDao.deslogarTodos()
    }
}
