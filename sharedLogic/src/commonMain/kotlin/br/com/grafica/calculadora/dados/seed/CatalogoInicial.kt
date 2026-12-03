package br.com.grafica.calculadora.dados.seed

import br.com.grafica.calculadora.dados.local.entidade.FaixaPrecoEntidade
import br.com.grafica.calculadora.dados.local.entidade.MaterialEntidade
import br.com.grafica.calculadora.dominio.modelo.CobrancaAcabamento
import br.com.grafica.calculadora.dominio.modelo.CorImpressao
import br.com.grafica.calculadora.dominio.modelo.Faces
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.OpcaoAcabamento
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial

data class MaterialInicialSeed(
    val material: MaterialEntidade,
    val faixas: (materialId: Long) -> List<FaixaPrecoEntidade>
)

/**
 * Catálogo inicial de Produção Própria pré-cadastrado na primeira execução.
 * Todos os valores são de referência e 100% editáveis pela usuária no app.
 */
object CatalogoInicial {

    private val acabamentosFolha = listOf(
        OpcaoAcabamento("Plastificação A4", 3.50, CobrancaAcabamento.POR_UNIDADE),
        OpcaoAcabamento("Dobra", 0.50, CobrancaAcabamento.POR_UNIDADE)
    )

    private val recortesAdesivo = listOf(
        OpcaoAcabamento("Recorte reto", 0.0, CobrancaAcabamento.POR_UNIDADE),
        OpcaoAcabamento("Recorte especial", 2.00, CobrancaAcabamento.POR_UNIDADE)
    )

    fun materiaisProducaoPropria(): List<MaterialInicialSeed> = listOf(
        // 1. Sulfite A4 75g
        MaterialInicialSeed(
            material = MaterialEntidade(
                nome = "Sulfite A4 75g",
                tipo = TipoMaterial.FOLHA_IMPRESSAO,
                origem = ModalidadeProducao.PROPRIA,
                papel = "Sulfite",
                gramatura = "75g",
                formato = "A4",
                larguraFolhaCm = 21.0,
                alturaFolhaCm = 29.7,
                precoBase = 1.00,
                diasProducao = 1,
                acabamentos = acabamentosFolha
            ),
            faixas = { id ->
                listOf(
                    // P&B Frente
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.PB, faces = Faces.FRENTE, precoUnitarioOuFaixa = 0.70),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.PB, faces = Faces.FRENTE, precoUnitarioOuFaixa = 0.50),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.PB, faces = Faces.FRENTE, precoUnitarioOuFaixa = 0.35),
                    // P&B Frente e Verso
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.PB, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 1.20),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.PB, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 0.90),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.PB, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 0.65),
                    // Colorido Frente
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 2.00),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 1.60),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 1.25),
                    // Colorido Frente e Verso
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 3.50),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 2.80),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 2.20)
                )
            }
        ),

        // 2. Offset / Certificado A4 180g
        MaterialInicialSeed(
            material = MaterialEntidade(
                nome = "Offset / Certificado A4 180g",
                tipo = TipoMaterial.FOLHA_IMPRESSAO,
                origem = ModalidadeProducao.PROPRIA,
                papel = "Offset",
                gramatura = "180g",
                formato = "A4",
                larguraFolhaCm = 21.0,
                alturaFolhaCm = 29.7,
                precoBase = 3.50,
                diasProducao = 1,
                acabamentos = listOf(OpcaoAcabamento("Plastificação A4", 3.50, CobrancaAcabamento.POR_UNIDADE))
            ),
            faixas = { id ->
                listOf(
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 4.00),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 3.50),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 2.90),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 6.00),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 5.20),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE_VERSO, precoUnitarioOuFaixa = 4.50)
                )
            }
        ),

        // 3. Fotográfico A4 115g
        MaterialInicialSeed(
            material = MaterialEntidade(
                nome = "Fotográfico A4 115g",
                tipo = TipoMaterial.FOLHA_IMPRESSAO,
                origem = ModalidadeProducao.PROPRIA,
                papel = "Fotográfico",
                gramatura = "115g",
                formato = "A4",
                larguraFolhaCm = 21.0,
                alturaFolhaCm = 29.7,
                precoBase = 4.50,
                diasProducao = 1,
                acabamentos = listOf(OpcaoAcabamento("Plastificação A4", 3.50, CobrancaAcabamento.POR_UNIDADE))
            ),
            faixas = { id ->
                listOf(
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 5.00),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 4.50),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 3.80)
                )
            }
        ),

        // 4. Fotográfico A4 180g
        MaterialInicialSeed(
            material = MaterialEntidade(
                nome = "Fotográfico A4 180g",
                tipo = TipoMaterial.FOLHA_IMPRESSAO,
                origem = ModalidadeProducao.PROPRIA,
                papel = "Fotográfico",
                gramatura = "180g",
                formato = "A4",
                larguraFolhaCm = 21.0,
                alturaFolhaCm = 29.7,
                precoBase = 5.50,
                diasProducao = 1,
                acabamentos = listOf(OpcaoAcabamento("Plastificação A4", 3.50, CobrancaAcabamento.POR_UNIDADE))
            ),
            faixas = { id ->
                listOf(
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 6.00),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 5.20),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 4.50)
                )
            }
        ),

        // 5. Couchê A4 150g
        MaterialInicialSeed(
            material = MaterialEntidade(
                nome = "Couchê A4 150g",
                tipo = TipoMaterial.FOLHA_IMPRESSAO,
                origem = ModalidadeProducao.PROPRIA,
                papel = "Couchê",
                gramatura = "150g",
                formato = "A4",
                larguraFolhaCm = 21.0,
                alturaFolhaCm = 29.7,
                precoBase = 4.00,
                diasProducao = 1,
                acabamentos = acabamentosFolha
            ),
            faixas = { id ->
                listOf(
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 4.50),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 3.90),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, faces = Faces.FRENTE, precoUnitarioOuFaixa = 3.20)
                )
            }
        ),

        // 6. Adesivo A4 Glossy
        MaterialInicialSeed(
            material = MaterialEntidade(
                nome = "Adesivo A4 Glossy",
                tipo = TipoMaterial.ADESIVO,
                origem = ModalidadeProducao.PROPRIA,
                papel = "Adesivo Glossy",
                gramatura = "135g",
                formato = "A4",
                larguraFolhaCm = 21.0,
                alturaFolhaCm = 29.7,
                margemFolhaCm = 0.5,
                espacoEntreItensCm = 0.2,
                precoBase = 6.50,
                diasProducao = 1,
                recortes = recortesAdesivo
            ),
            faixas = { id ->
                listOf(
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 7.00),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 6.00),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 5.00)
                )
            }
        ),

        // 7. Adesivo A4 Fosco
        MaterialInicialSeed(
            material = MaterialEntidade(
                nome = "Adesivo A4 Fosco",
                tipo = TipoMaterial.ADESIVO,
                origem = ModalidadeProducao.PROPRIA,
                papel = "Adesivo Fosco",
                gramatura = "135g",
                formato = "A4",
                larguraFolhaCm = 21.0,
                alturaFolhaCm = 29.7,
                margemFolhaCm = 0.5,
                espacoEntreItensCm = 0.2,
                precoBase = 6.50,
                diasProducao = 1,
                recortes = recortesAdesivo
            ),
            faixas = { id ->
                listOf(
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 5, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 7.00),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 6, quantidadeMaxima = 10, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 6.00),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 11, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 5.00)
                )
            }
        ),

        // 8. Apostila (Sulfite 75g)
        MaterialInicialSeed(
            material = MaterialEntidade(
                nome = "Apostila (Sulfite 75g)",
                tipo = TipoMaterial.ENCADERNACAO,
                origem = ModalidadeProducao.PROPRIA,
                papel = "Sulfite",
                gramatura = "75g",
                formato = "A4",
                precoBase = 0.35,
                diasProducao = 2,
                acabamentos = listOf(
                    OpcaoAcabamento("Espiral + capa transparente", 8.00, CobrancaAcabamento.POR_UNIDADE),
                    OpcaoAcabamento("Wire-o", 14.00, CobrancaAcabamento.POR_UNIDADE)
                )
            ),
            faixas = { id ->
                listOf(
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 100, cor = CorImpressao.PB, precoUnitarioOuFaixa = 0.35),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 101, quantidadeMaxima = null, cor = CorImpressao.PB, precoUnitarioOuFaixa = 0.25),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 1, quantidadeMaxima = 100, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 0.90),
                    FaixaPrecoEntidade(materialId = id, quantidadeMinima = 101, quantidadeMaxima = null, cor = CorImpressao.COLORIDO, precoUnitarioOuFaixa = 0.70)
                )
            }
        )
    )
}
