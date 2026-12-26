package br.com.grafica.calculadora.dados.firebase

import android.content.Context
import br.com.grafica.calculadora.dados.remoto.AgendadorSincronizacao
import br.com.grafica.calculadora.dados.remoto.FonteRemotaOfflineNoOp
import br.com.grafica.calculadora.dados.remoto.FonteRemotaSync
import br.com.grafica.calculadora.dados.remoto.IdentificadorDispositivo
import br.com.grafica.calculadora.dados.remoto.ProvedorAutenticacaoOfflineNoOp
import br.com.grafica.calculadora.dados.remoto.ProvedorAutenticacaoRemota
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

val moduloFirebaseAndroid: Module = module {
    single<IdentificadorDispositivo> {
        IdentificadorDispositivoAndroid(androidContext())
    }

    single<AgendadorSincronizacao> {
        AgendadorSincronizacaoWorkManager(androidContext())
    }

    single<FonteRemotaSync> {
        if (firebaseDisponivel(androidContext())) {
            FonteRemotaFirestoreImpl(FirebaseFirestore.getInstance())
        } else {
            FonteRemotaOfflineNoOp()
        }
    }

    single<ProvedorAutenticacaoRemota> {
        if (firebaseDisponivel(androidContext())) {
            ProvedorAutenticacaoFirebaseImpl(FirebaseAuth.getInstance())
        } else {
            ProvedorAutenticacaoOfflineNoOp()
        }
    }
}

private fun firebaseDisponivel(context: Context): Boolean = runCatching {
    FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
}.getOrDefault(false)
