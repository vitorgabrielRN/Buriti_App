package br.com.grafica.calculadora.dados.local

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

private val TABELAS_SINCRONIZAVEIS = listOf(
    "clientes",
    "produtos",
    "fornecedores",
    "ofertas_fornecedor",
    "faixas_preco",
    "taxas_adicionais",
    "pedidos",
    "usuarios"
)

private fun migrarTabelaParaSincronizacao(connection: SQLiteConnection, tabela: String) {
    connection.execSQL("ALTER TABLE $tabela ADD COLUMN uuid TEXT NOT NULL DEFAULT ''")
    connection.execSQL("ALTER TABLE $tabela ADD COLUMN atualizado_em INTEGER NOT NULL DEFAULT 0")
    connection.execSQL("ALTER TABLE $tabela ADD COLUMN deletado INTEGER NOT NULL DEFAULT 0")
    connection.execSQL("ALTER TABLE $tabela ADD COLUMN pendente_sync INTEGER NOT NULL DEFAULT 1")
    connection.execSQL(
        "UPDATE $tabela SET uuid = lower(hex(randomblob(4)) || '-' || hex(randomblob(2)) || '-4' || substr(hex(randomblob(2)),2) || '-' || hex(randomblob(2)) || '-' || hex(randomblob(6))), atualizado_em = 1 WHERE uuid = ''"
    )
    connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_${tabela}_uuid ON $tabela (uuid)")
}

val MIGRACAO_6_PARA_7 = object : Migration(6, 7) {
    override fun migrate(connection: SQLiteConnection) {
        TABELAS_SINCRONIZAVEIS.forEach { tabela ->
            migrarTabelaParaSincronizacao(connection, tabela)
        }
    }
}
