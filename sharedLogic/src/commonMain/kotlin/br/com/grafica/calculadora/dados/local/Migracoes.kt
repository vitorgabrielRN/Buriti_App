package br.com.grafica.calculadora.dados.local

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Migração 6 -> 7:
 * - Substitui a tabela `produtos` por `materiais`, preservando IDs e inferindo `tipo`.
 * - Atualiza `faixas_preco` e `ofertas_fornecedor` para referenciar `materiais(id)`.
 * - Atualiza `pedidos` adicionando os novos campos de snapshot (tipo_material, largura_cm, etc.)
 *   e convertendo largura/altura de metros para centímetros.
 * - Preserva 100% de clientes, fornecedores, taxas, usuários e pedidos existentes.
 */
val MIGRACAO_6_7: Migration = object : Migration(6, 7) {
    override fun migrate(connection: SQLiteConnection) {
        // 1. Criar tabela materiais
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `materiais` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `nome` TEXT NOT NULL,
                `tipo` TEXT NOT NULL,
                `origem` TEXT NOT NULL,
                `fornecedor_id` INTEGER,
                `papel` TEXT NOT NULL,
                `gramatura` TEXT NOT NULL,
                `formato` TEXT NOT NULL,
                `largura_folha_cm` REAL NOT NULL,
                `altura_folha_cm` REAL NOT NULL,
                `margem_folha_cm` REAL NOT NULL,
                `espaco_entre_itens_cm` REAL NOT NULL,
                `preco_base` REAL NOT NULL,
                `quantidade_base` INTEGER NOT NULL,
                `quantidade_minima` INTEGER NOT NULL,
                `dias_producao` INTEGER NOT NULL,
                `ativo` INTEGER NOT NULL,
                `acabamentos` TEXT NOT NULL,
                `recortes` TEXT NOT NULL,
                `observacoes` TEXT NOT NULL
            )
            """.trimIndent()
        )
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_materiais_nome` ON `materiais` (`nome`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_materiais_tipo` ON `materiais` (`tipo`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_materiais_fornecedor_id` ON `materiais` (`fornecedor_id`)")

        // 2. Migrar registros de produtos -> materiais preservando os IDs
        connection.execSQL(
            """
            INSERT INTO `materiais` (
                `id`, `nome`, `tipo`, `origem`, `fornecedor_id`,
                `papel`, `gramatura`, `formato`,
                `largura_folha_cm`, `altura_folha_cm`, `margem_folha_cm`, `espaco_entre_itens_cm`,
                `preco_base`, `quantidade_base`, `quantidade_minima`, `dias_producao`,
                `ativo`, `acabamentos`, `recortes`, `observacoes`
            )
            SELECT
                `id`,
                `nome`,
                CASE
                    WHEN `modo_precificacao` = 'AREA_M2' THEN 'METRAGEM'
                    WHEN `modo_precificacao` = 'FAIXA_QUANTIDADE' OR `quantidade_base_propria` > 1 THEN 'LOTE_GRAFICO'
                    ELSE 'FOLHA_IMPRESSAO'
                END,
                CASE WHEN `aceita_producao_propria` = 1 THEN 'PROPRIA' ELSE 'TERCEIRIZADA' END,
                NULL,
                `material_ou_papel`,
                `gramatura`,
                `formato_ou_tamanho`,
                21.0,
                29.7,
                0.5,
                0.2,
                `preco_base_propria`,
                `quantidade_base_propria`,
                `quantidade_minima_propria`,
                `dias_producao_propria`,
                1,
                '[]',
                '[]',
                `observacoes_propria`
            FROM `produtos`
            """.trimIndent()
        )

        // 3. Recriar faixas_preco com FK para materiais + colunas cor/faces
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `faixas_preco_nova` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `material_id` INTEGER NOT NULL,
                `oferta_fornecedor_id` INTEGER,
                `quantidade_minima` INTEGER NOT NULL,
                `quantidade_maxima` INTEGER,
                `cor` TEXT,
                `faces` TEXT,
                `preco_unitario_ou_faixa` REAL NOT NULL,
                `preco_por_lote_fechado` INTEGER NOT NULL,
                FOREIGN KEY(`material_id`) REFERENCES `materiais`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            INSERT INTO `faixas_preco_nova` (
                `id`, `material_id`, `oferta_fornecedor_id`,
                `quantidade_minima`, `quantidade_maxima`,
                `cor`, `faces`,
                `preco_unitario_ou_faixa`, `preco_por_lote_fechado`
            )
            SELECT
                `id`, `produto_id`, `oferta_fornecedor_id`,
                `quantidade_minima`, `quantidade_maxima`,
                NULL, NULL,
                `preco_unitario_ou_faixa`, `preco_por_lote_fechado`
            FROM `faixas_preco`
            """.trimIndent()
        )
        connection.execSQL("DROP TABLE `faixas_preco`")
        connection.execSQL("ALTER TABLE `faixas_preco_nova` RENAME TO `faixas_preco`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_faixas_preco_material_id` ON `faixas_preco` (`material_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_faixas_preco_oferta_fornecedor_id` ON `faixas_preco` (`oferta_fornecedor_id`)")

        // 4. Recriar ofertas_fornecedor com FK para materiais
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `ofertas_fornecedor_nova` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `material_id` INTEGER NOT NULL,
                `fornecedor_id` INTEGER NOT NULL,
                `nome_fornecedor` TEXT NOT NULL,
                `preco_base` REAL NOT NULL,
                `quantidade_base` INTEGER NOT NULL,
                `quantidade_minima` INTEGER NOT NULL,
                `dias_producao` INTEGER NOT NULL,
                `acabamento` TEXT NOT NULL,
                `observacao_divergencia_material` TEXT NOT NULL,
                FOREIGN KEY(`material_id`) REFERENCES `materiais`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`fornecedor_id`) REFERENCES `fornecedores`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            INSERT INTO `ofertas_fornecedor_nova` (
                `id`, `material_id`, `fornecedor_id`, `nome_fornecedor`,
                `preco_base`, `quantidade_base`, `quantidade_minima`,
                `dias_producao`, `acabamento`, `observacao_divergencia_material`
            )
            SELECT
                `id`, `produto_id`, `fornecedor_id`, `nome_fornecedor`,
                `preco_base`, `quantidade_base`, `quantidade_minima`,
                `dias_producao`, `acabamento`, `observacao_divergencia_material`
            FROM `ofertas_fornecedor`
            """.trimIndent()
        )
        connection.execSQL("DROP TABLE `ofertas_fornecedor`")
        connection.execSQL("ALTER TABLE `ofertas_fornecedor_nova` RENAME TO `ofertas_fornecedor`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_ofertas_fornecedor_material_id` ON `ofertas_fornecedor` (`material_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_ofertas_fornecedor_fornecedor_id` ON `ofertas_fornecedor` (`fornecedor_id`)")

        // 5. Recriar pedidos com os novos campos de snapshot (cm + tipo_material)
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `pedidos_nova` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `cliente_id` INTEGER,
                `nome_cliente` TEXT NOT NULL,
                `documento_cliente` TEXT NOT NULL,
                `telefone_cliente` TEXT NOT NULL,
                `produto_id` INTEGER,
                `nome_produto` TEXT NOT NULL,
                `tipo_material` TEXT NOT NULL,
                `especificacao_material` TEXT NOT NULL,
                `especificacao_gramatura` TEXT NOT NULL,
                `especificacao_formato` TEXT NOT NULL,
                `especificacao_cor` TEXT NOT NULL,
                `especificacao_acabamento` TEXT NOT NULL,
                `especificacao_faces` TEXT NOT NULL,
                `modalidade_producao` TEXT NOT NULL,
                `fornecedor_id` INTEGER,
                `nome_fornecedor` TEXT,
                `observacao_divergencia_material` TEXT NOT NULL,
                `quantidade` INTEGER NOT NULL,
                `paginas` INTEGER NOT NULL,
                `largura_cm` REAL NOT NULL,
                `altura_cm` REAL NOT NULL,
                `itens_por_folha` INTEGER NOT NULL,
                `folhas_necessarias` INTEGER NOT NULL,
                `quantidade_base_aplicada` INTEGER NOT NULL,
                `preco_por_lote_fechado` INTEGER NOT NULL,
                `descricao_faixa_aplicada` TEXT NOT NULL,
                `preco_unitario_aplicado` REAL NOT NULL,
                `valor_acabamentos` REAL NOT NULL,
                `subtotal_itens` REAL NOT NULL,
                `dias_prazo_producao` INTEGER NOT NULL,
                `data_prazo_entrega` TEXT NOT NULL,
                `metodo_entrega` TEXT NOT NULL,
                `nome_taxa_urgencia_aplicada` TEXT,
                `valor_taxa_urgencia_aplicada` REAL NOT NULL,
                `valor_taxa_entrega_aplicada` REAL NOT NULL,
                `valor_adicional_noturno_aplicado` REAL NOT NULL,
                `valor_total_taxas` REAL NOT NULL,
                `valor_total_final` REAL NOT NULL,
                `etapa_pipeline` TEXT NOT NULL,
                `status_pagamento` TEXT NOT NULL,
                `criado_em` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            INSERT INTO `pedidos_nova` (
                `id`, `cliente_id`, `nome_cliente`, `documento_cliente`, `telefone_cliente`,
                `produto_id`, `nome_produto`, `tipo_material`,
                `especificacao_material`, `especificacao_gramatura`, `especificacao_formato`,
                `especificacao_cor`, `especificacao_acabamento`, `especificacao_faces`,
                `modalidade_producao`, `fornecedor_id`, `nome_fornecedor`, `observacao_divergencia_material`,
                `quantidade`, `paginas`, `largura_cm`, `altura_cm`,
                `itens_por_folha`, `folhas_necessarias`, `quantidade_base_aplicada`, `preco_por_lote_fechado`,
                `descricao_faixa_aplicada`, `preco_unitario_aplicado`, `valor_acabamentos`, `subtotal_itens`,
                `dias_prazo_producao`, `data_prazo_entrega`, `metodo_entrega`,
                `nome_taxa_urgencia_aplicada`, `valor_taxa_urgencia_aplicada`,
                `valor_taxa_entrega_aplicada`, `valor_adicional_noturno_aplicado`,
                `valor_total_taxas`, `valor_total_final`,
                `etapa_pipeline`, `status_pagamento`, `criado_em`
            )
            SELECT
                `id`, `cliente_id`, `nome_cliente`, `documento_cliente`, `telefone_cliente`,
                `produto_id`, `nome_produto`,
                CASE
                    WHEN `modo_precificacao` = 'AREA_M2' THEN 'METRAGEM'
                    WHEN `modo_precificacao` = 'FAIXA_QUANTIDADE' THEN 'LOTE_GRAFICO'
                    ELSE 'FOLHA_IMPRESSAO'
                END,
                `especificacao_material`, `especificacao_gramatura`, `especificacao_formato`,
                '', `especificacao_acabamento`, `especificacao_faces`,
                `modalidade_producao`, `fornecedor_id`, `nome_fornecedor`, `observacao_divergencia_material`,
                `quantidade`, 0, `largura_metros` * 100.0, `altura_metros` * 100.0,
                0, 0, 1, 0,
                `descricao_faixa_aplicada`, `preco_unitario_aplicado`, 0.0, `subtotal_itens`,
                `dias_prazo_producao`, `data_prazo_entrega`, `metodo_entrega`,
                `nome_taxa_urgencia_aplicada`, `valor_taxa_urgencia_aplicada`,
                `valor_taxa_entrega_aplicada`, `valor_adicional_noturno_aplicado`,
                `valor_total_taxas`, `valor_total_final`,
                `etapa_pipeline`, `status_pagamento`, `criado_em`
            FROM `pedidos`
            """.trimIndent()
        )
        connection.execSQL("DROP TABLE `pedidos`")
        connection.execSQL("ALTER TABLE `pedidos_nova` RENAME TO `pedidos`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_pedidos_etapa_pipeline` ON `pedidos` (`etapa_pipeline`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_pedidos_status_pagamento` ON `pedidos` (`status_pagamento`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_pedidos_nome_cliente` ON `pedidos` (`nome_cliente`)")

        // 6. Remover tabela antiga produtos
        connection.execSQL("DROP TABLE IF EXISTS `produtos`")
    }
}
