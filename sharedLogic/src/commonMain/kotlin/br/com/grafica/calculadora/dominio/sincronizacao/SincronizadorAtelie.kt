package br.com.grafica.calculadora.dominio.sincronizacao

import kotlinx.coroutines.flow.StateFlow

interface SincronizadorAtelie {
    val estadoSincronizacao: StateFlow<EstadoSincronizacao>
    fun iniciarObservacaoTempoReal()
    fun pararObservacaoTempoReal()
    suspend fun sincronizarAgora(): Result<Unit>
    fun notificarAlteracaoLocal()
}
