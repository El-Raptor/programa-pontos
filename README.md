# 💎 Módulo de Fidelidade e Pontos - Integração Sankhya ERP

[![Status](https://img.shields.io/badge/Status-Estável-brightgreen)](README.md)
[![Linguagem](https://img.shields.io/badge/Linguagem-Java-blue)](README.md)
[![Tecnologias](https://img.shields.io/badge/Tecnologia-JAPE%2FSQL-orange)](README.md)

## ✨ Visão Geral do Projeto

Este projeto implementa o **Programa de Fidelidade** completo no ERP Sankhya, abrangendo o **Acúmulo**, **Resgate**, **Consumo** e **Expiração** de pontos. A lógica principal de resgate é executada através de um **Botão de Ação personalizado** (`BotaoResgataItem`), que aplica descontos na nota de venda com base nos pontos acumulados do cliente.

### Principais Funcionalidades

* **Acúmulo Automático:** Pontos gerados e creditados ao cliente na confirmação da venda.
* **Resgate Integrado:** Desconto aplicado na nota de venda via botão de ação.
* **Controle de Validade:** Pontos possuem validade (em dias) e são removidos ao expirar.
* **Alertas ao Usuário:** Mensagem de aviso exibida se o cliente tiver pontos suficientes para resgate.

---

## ⚙️ Pré-requisitos de Configuração e Implantação

Para o correto funcionamento do módulo, os seguintes **parâmetros de sistema** e **campos adicionais (AD)** devem ser configurados no ambiente Sankhya:

### Parâmetros de Sistema (Preferências)

| Parâmetro | Descrição | Exemplo |
| :--- | :--- | :--- |
| **VALPONTOS** | Validade dos pontos, em dias. | `365` (1 ano) |
| **CONVREALPTS** | Taxa de conversão de **Reais para Pontos**. | `0.1` (R$ 1,00 = 0.1 ponto) |
| **PTSTAXACONV** | Taxa de conversão de **Pontos para Reais** (no resgate). | `10.0` (10 pontos = R$ 1,00) |

### Campos de Controle (Participação)

| Tabela | Campo AD | Tipo | Descrição |
| :--- | :--- | :--- | :--- |
| `TGFPAR` | **AD\_PARTPTS** | Lógico/Sim/Não | Indica se o Parceiro (Cliente) participa do programa. **Obrigatório.** |
| `TGFPRO` | **AD\_PARTPTS** | Lógico/Sim/Não | Indica se o Produto é elegível para acumular pontos. |

---

## 📌 Estrutura do Projeto (Foco no Resgate)

A rotina de Resgate é o ponto de contato do usuário e segue o padrão de **Camadas/Service-Repository**.

```bash
src/main/java/main/sankhya/com/br/
│
├── BotaoResgataItem.java          # ⬅️ Ponto de Entrada / Botão de Ação
│
├── service/
│   └── NotaService.java           # Regras de Resgate, Validação e Orquestração
│
├── repository/
│   └── ...QueryRepository.java    # Consultas para Pontos (AD_TGFPTS) e Nota (TGFCAB/TGFITE)
│
└── exception/
    └── ...Exception.java          # Exceções personalizadas para o fluxo de negócio
```

O `BotaoResgataItem.java` deve ser configurado na tela de Nota de Venda para executar: `br.com.sankhya.BotaoResgataItem`

---

## 🚀 Fluxo Completo da Rotina

O sistema gerencia o ciclo de vida dos pontos através de quatro etapas principais, envolvendo o código Java (`BotaoResgataItem`) e as Stored Procedures (SP) de *backend*.

### 1. Acúmulo de Pontos (Backend/SP)

O acúmulo ocorre automaticamente após a **confirmação de vendas** com **TOPs 36 ou 37**, desde que o cliente e o produto sejam elegíveis.

| Procedimento (Regra de Negócio) | Ação | Campos Atualizados |
| :--- | :--- | :--- |
| **STP\_OBTEM\_PONTOS\_SKMS** | Calcula e insere os pontos totais na `AD_TGFPTS` com a data de validade (`DTVAL` = `Data Negociação` + `VALPONTOS`). | `AD_TGFPTS.PONTOS`, `AD_TGFPTS.DTVAL` |
| **STP\_PTS\_POR\_ITEM\_SKMS** | Calcula e registra os pontos gerados individualmente por item (apenas produtos participantes). | `TGFITE.AD_PTSGERADO` |

### 2. Resgate de Pontos (Frontend/Java)

Iniciado pelo **`BotaoResgataItem`**, segue as seguintes validações e cálculos:

| Validação/Cálculo | Regra de Negócio | Exceção/Resultado |
| :--- | :--- | :--- |
| **Pré-Condição** | Nota deve ser do tipo **Pedido de Venda (TOP = 2)** e ter **pelo menos um item**. | Bloqueio e mensagem ao usuário. |
| **Pontos Mínimos** | Cliente deve ter saldo de pontos que represente pelo menos **R$ 5,00** (após conversão). | `MGEModelException` |
| **Cálculo Desconto** | Pontos disponíveis são convertidos para Reais (`PTSTAXACONV`). O desconto aplicado é limitado ao **menor** valor entre o `Valor dos Itens` e o `Valor em Pontos`. | `TGFCAB.AD_DESCPTS` e `TGFCAB.AD_PTSRESGAT` |

### 3. Consumo de Pontos (Backend/SP)

Após a **confirmação da venda com resgate**, a SP é acionada para dar baixa nos pontos resgatados:

| Procedimento | Ação | Tabela Impactada |
| :--- | :--- | :--- |
| **STP\_CONSOME\_PTS\_SKMS** | Consome a quantidade de pontos (`AD\_PTSRESGAT`) da nota, abatendo dos registros mais antigos na tabela `AD_TGFPTS`. | `AD_TGFPTS` (registros de pontos são reduzidos ou removidos). |

### 4. Remoção e Devolução de Pontos (Backend/SP)

| Procedimento | Cenário | Ação |
| :--- | :--- | :--- |
| **STP\_RETIRA\_PTS\_SKMS** | Cancelamento ou Devolução da Venda que **gerou** pontos. | Os pontos são removidos da tabela `AD_TGFPTS`. |
| **STP\_RETIRA\_PTS\_SKMS** | Cancelamento ou Devolução da Venda que **consumiu** pontos. | Os pontos resgatados são **revertidos/reinseridos** na tabela `AD_TGFPTS`. |

---

## 💾 Tabelas e Campos de Controle

O programa de fidelidade utiliza uma tabela e campos adicionais para rastreamento:

### Tabela Principal de Pontos

| Tabela | Descrição |
| :--- | :--- |
| **AD\_TGFPTS** | Tabela que armazena todas as **entradas ativas** de pontos, incluindo seu **vínculo com a nota** (`NUNOTA`), `CODPARC`, `PONTOS` e a **data de validade** (`DTVAL`). |

### Campos de Controle de Nota (`TGFCAB`)

| Campo AD | Descrição |
| :--- | :--- |
| **AD\_VLRDESC** | Valor do Desconto Manual (aplicado pelo usuário). |
| **AD\_DESCPTS** | Valor do Desconto aplicado pelo sistema devido ao **resgate de pontos**. |
| **AD\_PTSRESGAT** | **Quantidade de Pontos Resgatados** na nota de venda atual. |

---

## 👨‍💻 Autor

**Felipe S. Lopes**
Analista de Implantação @ Sankhya Gestão de Negócios