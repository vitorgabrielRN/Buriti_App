package br.com.grafica.calculadora.dados.firebase

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import br.com.grafica.calculadora.dados.remoto.AgendadorSincronizacao

class AgendadorSincronizacaoWorkManager(
    private val context: Context
) : AgendadorSincronizacao {

    override fun agendarSincronizacaoBackground() {
        runCatching {
            val restricoes = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val requisicao = OneTimeWorkRequestBuilder<SincronizacaoWorker>()
                .setConstraints(restricoes)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                NOME_TRABALHO_UNICO,
                ExistingWorkPolicy.REPLACE,
                requisicao
            )
        }
    }

    private companion object {
        const val NOME_TRABALHO_UNICO = "sincronizacao_atelie"
    }
}
