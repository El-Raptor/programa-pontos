# Botão de Ação: Resgatar Prêmio

Um programa Java que implementa um botão de ação personalizado via `ActionButton` do SankhyaAPI para o **ERP Sankhya**. Feito com **Java 8** e **SankhyaAPI**.
O programa realiza o resgate do prêmio (desconto) de acordo com a regra de negócios da rotina personalizada **Programa de Pontos**.

## Visão Geral

O progama será executado ao acionar o botão de ação na Portal/Central de Vendas. Ele valida se a nota é válida, isto é,
existe itens na nota, o cliente possui a quantidade mínima de pontos e o tipo de operação é válido. 
Em seguida, o programa obtém os pontos e os converte para o valor em moeda e aplica o desconto na nota.

![Java](https://img.shields.io/badge/Java-8-blue?logo=openjdk)
![JUnit](https://img.shields.io/badge/JUnit-Testing-25A162?logo=junit5)
![Mockito](https://img.shields.io/badge/Mockito-Unit%20Testing-FF9900?logo=java)
[![SankhyaAPI](https://img.shields.io/badge/SankhyaAPI-orange)](README.md)

## Configurações Necessárias

Para o funcionamento correto do programa, devem ser **criados** e **configurados** os seguintes **parâmetros do sistema, tabelas adicionais
e campos adicionais**: 

### Parâmetros de Sistema (Preferências)

| Parâmetro | Descrição | Exemplo                     |
| :--- | :--- |:----------------------------|
| **VALPONTOS** | Validade dos pontos, em dias. | `365` (1 ano)               |
| **CONVREALPTS** | Taxa de conversão de **Reais para Pontos**. | `10` (R$ 1,00 = 0.1 ponto)  |
| **PTSTAXACONV** | Taxa de conversão de **Pontos para Reais** (no resgate). | `0.1` (10 pontos = R$ 1,00) |

### Tabela Adicional

#### AD_TGFPTS (Tabela de Pontos)
| Campos        | Tipo    | Descrição                                                   |
|:--------------|:--------|:------------------------------------------------------------|
| `NUNOTA`        | Inteiro | Nro. Único da Nota de Venda                                 |
| `CODPARC`       | Inteiro | Parceiro (Cliente) da venda                                 |
| `PONTOS`        | Inteiro | Pontos gerado pela venda                                    |
| `DTVAL`         | Data    | Data de validade dos pontos                                 |
| `PTSCONSUMIDOS` | Inteiro | Indica o quanto desses pontos foram consumidos (resgatados) |

Para cada venda elegível é gerado uma quantidade de pontos por parceiro que é gravado nessa tabela.
Assim, a tabela serve como registro de geração, uso e validade dos pontos.

### Campos Adicionais nas Tabelas Nativas

| Tabela | Campo AD | Tipo | Descrição                                              |
| :--- | :--- | :--- |:-------------------------------------------------------|
| `TGFPAR` | **AD\_PARTPTS** | Lógico/Sim/Não | Indica se o Parceiro (Cliente) participa do programa.  |
| `TGFPRO` | **AD\_PARTPTS** | Lógico/Sim/Não | Indica se o Produto é elegível para acumular pontos.   |

## Bibliotecas

As principais dependências incluem:

- `jape`
- `sanws`
- `mge-modelcore`

## 👤 Author

**Felipe Salles Lopes**  
- 🌐 [GitHub](https://github.com/El-Raptor)  
- 💼 [LinkedIn](https://linkedin.com/in/felipe-salles-lopes)
