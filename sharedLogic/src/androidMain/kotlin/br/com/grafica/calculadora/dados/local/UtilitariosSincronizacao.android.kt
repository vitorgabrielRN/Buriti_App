package br.com.grafica.calculadora.dados.local

import java.util.UUID

actual fun gerarUuid(): String = UUID.randomUUID().toString()
actual fun tempoAtualMillis(): Long = System.currentTimeMillis()
