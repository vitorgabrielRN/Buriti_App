package br.com.grafica.calculadora.dados.firebase

import br.com.grafica.calculadora.dados.remoto.ColecaoRemota
import br.com.grafica.calculadora.dados.remoto.FonteRemotaSync
import br.com.grafica.calculadora.dados.remoto.RegistroRemoto
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FonteRemotaFirestoreImpl(
    private val firestore: FirebaseFirestore
) : FonteRemotaSync {

    init {
        runCatching {
            firestore.firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build()
        }
    }

    override fun estaDisponivel(): Boolean = true

    override suspend fun enviarLote(atelieId: String, registros: List<RegistroRemoto>) {
        if (registros.isEmpty()) return

        registros.chunked(400).forEach { bloco ->
            val batch = firestore.batch()
            bloco.forEach { registro ->
                val docRef = colecaoRef(atelieId, registro.colecao).document(registro.uuid)
                batch.set(docRef, registro.paraMapaFirestore(), SetOptions.merge())
            }
            batch.commit().await()
        }
    }

    override suspend fun buscarColecao(
        atelieId: String,
        colecao: ColecaoRemota
    ): List<RegistroRemoto> {
        val snapshot = colecaoRef(atelieId, colecao).get().await()
        return snapshot.documents.mapNotNull { doc ->
            doc.data?.let { paraRegistroRemoto(colecao, doc.id, it) }
        }
    }

    override fun observarColecao(
        atelieId: String,
        colecao: ColecaoRemota
    ): Flow<List<RegistroRemoto>> = callbackFlow {
        val listener = colecaoRef(atelieId, colecao).addSnapshotListener { snapshot, erro ->
            if (erro != null) {
                close(erro)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val registros = snapshot.documents.mapNotNull { doc ->
                    doc.data?.let { paraRegistroRemoto(colecao, doc.id, it) }
                }
                trySend(registros)
            }
        }
        awaitClose { listener.remove() }
    }

    private fun colecaoRef(atelieId: String, colecao: ColecaoRemota) =
        firestore.collection("atelies")
            .document(atelieId)
            .collection(colecao.nomeColecao)
}
