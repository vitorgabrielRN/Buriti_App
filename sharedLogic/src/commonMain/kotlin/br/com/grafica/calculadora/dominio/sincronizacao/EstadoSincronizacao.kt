package br.com.grafica.calculadora.dominio.sincronizacao

sealed interface EstadoSincronizacao {
    data object Ocioso : EstadoSincronizacao
    data object Sincronizando : EstadoSincronizacao
    data class Sincronizado(val ultimoSyncEm: Long) : EstadoSincronizacao
    data class Offline(val pendencias: Int) : EstadoSincronizacao
    data class Erro(val mensagem: String, val pendencias: Int) : EstadoSincronizacao
}
