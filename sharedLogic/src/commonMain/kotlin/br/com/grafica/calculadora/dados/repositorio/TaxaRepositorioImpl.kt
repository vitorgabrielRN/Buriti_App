package br.com.grafica.calculadora.dados.repositorio

import br.com.grafica.calculadora.dados.local.dao.TaxaAdicionalDao
import br.com.grafica.calculadora.dados.local.entidade.TaxaAdicionalEntidade
import br.com.grafica.calculadora.dados.local.gerarUuid
import br.com.grafica.calculadora.dados.local.mapeador.paraDominio
import br.com.grafica.calculadora.dados.local.mapeador.paraEntidade
import br.com.grafica.calculadora.dados.local.tempoAtualMillis
import br.com.grafica.calculadora.dominio.modelo.TaxaAdicional
import br.com.grafica.calculadora.dominio.modelo.TipoTaxa
import br.com.grafica.calculadora.dominio.repositorio.TaxaRepositorio
import br.com.grafica.calculadora.dominio.sincronizacao.SincronizadorAtelie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaxaRepositorioImpl(
    private val taxaAdicionalDao: TaxaAdicionalDao,
    private val sincronizador: SincronizadorAtelie
) : TaxaRepositorio {

    override fun observarTodasTaxas(): Flow<List<TaxaAdicional>> =
        taxaAdicionalDao.observarTodas().map { lista -> lista.map { it.paraDominio() } }

    override suspend fun salvarTaxa(taxa: TaxaAdicional): Long {
        val base = taxa.paraEntidade()
        val agora = tempoAtualMillis()
        val idSalvo = if (base.id > 0L) {
            val existente = taxaAdicionalDao.buscarPorId(base.id)
            val entidade = base.copy(
                uuid = existente?.uuid?.takeIf { it.isNotBlank() } ?: gerarUuid(),
                atualizadoEm = agora,
                deletado = false,
                pendenteSync = true
            )
            taxaAdicionalDao.atualizar(entidade)
            entidade.id
        } else {
            val entidade = base.copy(
                uuid = gerarUuid(),
                atualizadoEm = agora,
                deletado = false,
                pendenteSync = true
            )
            taxaAdicionalDao.inserir(entidade)
        }
        sincronizador.notificarAlteracaoLocal()
        return idSalvo
    }

    override suspend fun excluirTaxa(taxa: TaxaAdicional) {
        taxaAdicionalDao.marcarDeletado(taxa.id, tempoAtualMillis())
        sincronizador.notificarAlteracaoLocal()
    }

    override suspend fun garantirDadosIniciais() {
        val padroes = listOf(
            TaxaAdicionalEntidade(
                uuid = "taxa-padrao-urgencia",
                tipoTaxa = TipoTaxa.URGENCIA,
                nome = "Taxa de Urgência",
                valor = 20.0,
                emPercentual = true,
                prazoLimiteDias = 2,
                descricao = "Aplicada quando o prazo solicitado é menor que o prazo normal (até 2 dias úteis).",
                atualizadoEm = 1L,
                deletado = false,
                pendenteSync = true
            ),
            TaxaAdicionalEntidade(
                uuid = "taxa-padrao-emergencia",
                tipoTaxa = TipoTaxa.EMERGENCIA,
                nome = "Taxa de Emergência",
                valor = 40.0,
                emPercentual = true,
                prazoLimiteDias = 0,
                descricao = "Aplicada para produção expressa no mesmo dia / 24h.",
                atualizadoEm = 1L,
                deletado = false,
                pendenteSync = true
            ),
            TaxaAdicionalEntidade(
                uuid = "taxa-padrao-entrega",
                tipoTaxa = TipoTaxa.ENTREGA,
                nome = "Taxa de Entrega",
                valor = 15.0,
                emPercentual = false,
                descricao = "Aplicada quando o cliente solicita entrega realizada pela gráfica.",
                atualizadoEm = 1L,
                deletado = false,
                pendenteSync = true
            ),
            TaxaAdicionalEntidade(
                uuid = "taxa-padrao-noturno",
                tipoTaxa = TipoTaxa.ADICIONAL_NOTURNO,
                nome = "Adicional Noturno (após 18h)",
                valor = 15.0,
                emPercentual = false,
                aplicarAposHora = 18,
                descricao = "Aplicado quando o cliente solicita a demanda após as 18:00.",
                atualizadoEm = 1L,
                deletado = false,
                pendenteSync = true
            )
        )
        val faltantes = padroes.filter { taxaAdicionalDao.buscarPorUuid(it.uuid) == null }
        if (faltantes.isNotEmpty()) {
            taxaAdicionalDao.inserirVarias(faltantes)
        }
    }
}
