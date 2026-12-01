# Mini tutorial: usando `Samples` nos @Preview

A classe [`Samples`](../sharedLogic/src/commonMain/kotlin/br/com/grafica/calculadora/sampleData/SampleData.kt) guarda dados falsos prontos para testar telas e componentes sem banco de dados.

## O que tem lá

| Item | Para que serve |
| :--- | :--- |
| `Samples.pedidoOrcamento` | Pedido em orçamento, a cobrar |
| `Samples.pedidoProducao` | Em produção, pagamento 50/50 |
| `Samples.pedidoPronto` | Pronto, 100% pago |
| `Samples.pedidoUrgenteTerceirizado` | Textos longos, taxas, terceirizado, valor alto |
| `Samples.pedidoMinimo` | Só campos obrigatórios (campos vazios) |
| `Samples.listaVazia` | Testa o estado vazio |
| `Samples.listaUmPedido` | Testa singular ("1 demanda") |
| `Samples.listaPedidos` | 4 pedidos variados |
| `Samples.listaGrande` | 30 pedidos, testa rolagem |
| `Samples.porEtapa(etapa)` | Filtra a lista grande por etapa |

## Passo a passo: preview da `GavetaDemandas`

1. No final do arquivo do componente, crie uma função `private` com `@Preview` e `@Composable`.
2. Envolva tudo em `TemaAtelie { ... }` para ter cores e fontes do app.
3. Passe um sample no parâmetro de dados. Callbacks podem ser `{}`.

```kotlin
import androidx.compose.ui.tooling.preview.Preview
import br.com.grafica.calculadora.sampleData.Samples

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun GavetaDemandasPreview() {
    TemaAtelie {
        GavetaDemandas(
            demandas = Samples.listaPedidos,
            aoVerQuadro = {},
            aoClicarDemanda = {},
            aoAvancarEtapa = {},
        ) { /* conteúdo principal */ }
    }
}
```

## Vários previews do mesmo componente

Crie um preview por situação, trocando só o sample:

```kotlin
@Preview(showBackground = true, name = "Vazia")
@Composable
private fun GavetaVaziaPreview() = TemaAtelie {
    GavetaDemandas(Samples.listaVazia, {}, {}, {}) { }
}

@Preview(showBackground = true, name = "Muitos itens")
@Composable
private fun GavetaGrandePreview() = TemaAtelie {
    GavetaDemandas(Samples.listaGrande, {}, {}, {}) { }
}
```

## Para um cartão único

```kotlin
@Preview(showBackground = true)
@Composable
private fun CartaoPreview() = TemaAtelie {
    CartaoDemandaAtiva(
        pedido = Samples.pedidoUrgenteTerceirizado,
        aoClicar = {},
        aoAvancarEtapa = {},
    )
}
```

## Dicas

- **Gaveta aparece só o "puxador"?** Ela abre parcialmente por padrão; arraste no preview interativo ou aumente `heightDp`.
- **Precisa de uma variação?** Use `.copy(...)`: `Samples.pedidoPronto.copy(valorTotalFinal = 9999.0)`.
- **Novo cenário?** Adicione um `val` em `Samples` e uma linha na tabela acima.
- Os samples são só para preview/teste; não use no fluxo real do app.
