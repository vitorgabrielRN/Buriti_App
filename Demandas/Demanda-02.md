Atue como um engenheiro de software sênior especializado em Kotlin, Jetpack Compose e arquitetura limpa e pragmática. Preciso que você refatore e reorganize o projeto para separar responsabilidades (UI vs. lógica de negócio/estado) e corrija a regra de entrada de medidas para banners.

### Problemas atuais
1. **Lógica misturada com UI:** Várias telas e componentes estão acumulando regras de negócio, cálculos, validações e manipulação de estado diretamente nos Composables. O ponto principal com esse problema é `SecaoCadastroProduto`, mas existem outras telas/seções na mesma situação.
2. **Unidade incorreta no input de Banners:** Atualmente, os campos de dimensões de banner consideram a entrada em metros (ex: para um banner de 90x120 cm, preciso digitar `0.90` e `1.20`). O correto é receber as medidas em **centímetros (cm)** e fazer a conversão para $m^2$ apenas na regra de cálculo.

### O que você deve fazer

#### 1. Auditoria e Separação de Responsabilidades
- Analise `SecaoCadastroProduto` e faça uma varredura nas demais telas e componentes do projeto para mapear onde há lógica de negócio, cálculos ou validações misturadas com a UI.
- Extraia cálculos, conversões e regras de negócio para classes ou funções puras (camada de domínio/calculadoras), desacopladas do Compose.
- Mova o gerenciamento de estado e tratamento de eventos para ViewModels ou StateHolders (usando State Hoisting / UDF), deixando os Composables focados apenas em renderizar o estado e disparar callbacks.
- **Diretriz de arquitetura:** Mantenha a solução enxuta, direta e fácil de manter. Evite *over-engineering* (não crie camadas desnecessárias, abstrações excessivas ou interfaces sem necessidade real). Mantenha a nomenclatura em português (pt-BR) consistente com o projeto.

#### 2. Correção das Medidas de Banner (cm → m²)
- Altere os campos de largura e altura de banner para trabalhar em **centímetros**: digitar `90` e `120` deve ser interpretado como 90 cm × 120 cm (0,90 m × 1,20 m = 1,08 m²).
- Atualize os labels, placeholders ou sufixos na UI para deixar claro que o input é em `cm`.
- Faça a conversão de centímetros para metros (`cm / 100.0`) exclusivamente na lógica de cálculo de área/preço, nunca espalhada na UI.
- Trate entradas inválidas, campos vazios e separadores decimais (vírgula/ponto) com segurança.
- Verifique se essa mesma unidade em metros aparece em outros lugares (edição de produto/pedido, exibição no resumo, histórico ou orçamentos) e padronize tudo para evitar inconsistências.

### Forma de execução
1. **Primeiro, apresente um diagnóstico rápido e o plano de refatoração:** liste os arquivos afetados (começando por `SecaoCadastroProduto` e incluindo as outras telas encontradas) e explique brevemente como pretende separar os arquivos/responsabilidades.
2. **Aguarde minha aprovação ou execute de forma organizada**, garantindo que nenhum fluxo existente quebre e que o projeto continue compilando.
3. **Crie testes unitários** para as regras de cálculo extraídas, cobrindo especialmente o cálculo de banners em centímetros (ex: `90` x `120` → `1.08 m²`, valores quebrados e entradas vazias/zero).