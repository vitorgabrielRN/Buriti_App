package br.com.grafica.calculadora.dados.firebase

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import br.com.grafica.calculadora.dominio.sincronizacao.SincronizadorAtelie
import org.koin.mp.KoinPlatform

class SincronizacaoWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val sincronizador = runCatching {
            KoinPlatform.getKoin().getOrNull<SincronizadorAtelie>()
        }.getOrNull() ?: return Result.failure()

        val resultado = runCatching {
            sincronizador.sincronizarAgora()
        }

        return if (resultado.isSuccess) {
            Result.success()
        } else if (runAttemptCount < 5) {
            Result.retry()
        } else {
            Result.failure()
        }
    }
}
