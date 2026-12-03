package br.com.grafica.calculadora.dados.local.entidade

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import br.com.grafica.calculadora.dominio.modelo.ModalidadeProducao
import br.com.grafica.calculadora.dominio.modelo.OpcaoAcabamento
import br.com.grafica.calculadora.dominio.modelo.TipoMaterial

@Entity(
    tableName = "materiais",
    indices = [
        Index(value = ["nome"]),
        Index(value = ["tipo"]),
        Index(value = ["fornecedor_id"])
    ]
)
data class MaterialEntidade(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "nome")
    val nome: String,
    @ColumnInfo(name = "tipo")
    val tipo: TipoMaterial = TipoMaterial.FOLHA_IMPRESSAO,
    @ColumnInfo(name = "origem")
    val origem: ModalidadeProducao = ModalidadeProducao.PROPRIA,
    @ColumnInfo(name = "fornecedor_id")
    val fornecedorId: Long? = null,
    @ColumnInfo(name = "papel")
    val papel: String = "",
    @ColumnInfo(name = "gramatura")
    val gramatura: String = "",
    @ColumnInfo(name = "formato")
    val formato: String = "",
    @ColumnInfo(name = "largura_folha_cm")
    val larguraFolhaCm: Double = 21.0,
    @ColumnInfo(name = "altura_folha_cm")
    val alturaFolhaCm: Double = 29.7,
    @ColumnInfo(name = "margem_folha_cm")
    val margemFolhaCm: Double = 0.5,
    @ColumnInfo(name = "espaco_entre_itens_cm")
    val espacoEntreItensCm: Double = 0.2,
    @ColumnInfo(name = "preco_base")
    val precoBase: Double = 0.0,
    @ColumnInfo(name = "quantidade_base")
    val quantidadeBase: Int = 1,
    @ColumnInfo(name = "quantidade_minima")
    val quantidadeMinima: Int = 1,
    @ColumnInfo(name = "dias_producao")
    val diasProducao: Int = 2,
    @ColumnInfo(name = "ativo")
    val ativo: Boolean = true,
    @ColumnInfo(name = "acabamentos")
    val acabamentos: List<OpcaoAcabamento> = emptyList(),
    @ColumnInfo(name = "recortes")
    val recortes: List<OpcaoAcabamento> = emptyList(),
    @ColumnInfo(name = "observacoes")
    val observacoes: String = ""
)
