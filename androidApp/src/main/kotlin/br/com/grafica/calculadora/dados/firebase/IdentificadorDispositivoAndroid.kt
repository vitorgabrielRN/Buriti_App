package br.com.grafica.calculadora.dados.firebase

import android.content.Context
import br.com.grafica.calculadora.dados.remoto.IdentificadorDispositivo
import java.util.UUID

class IdentificadorDispositivoAndroid(
    context: Context
) : IdentificadorDispositivo {

    private val preferencias = context.getSharedPreferences(
        "buriti_sync_prefs",
        Context.MODE_PRIVATE
    )

    override fun obterId(): String {
        val existente = preferencias.getString(CHAVE_DISPOSITIVO, null)
        if (!existente.isNullOrBlank()) {
            return existente
        }
        val novoId = UUID.randomUUID().toString()
        preferencias.edit().putString(CHAVE_DISPOSITIVO, novoId).apply()
        return novoId
    }

    private companion object {
        const val CHAVE_DISPOSITIVO = "dispositivo_origem_id"
    }
}
