# Guideline de Arquitetura — Camadas Híbridas com Domínio Isolado

Este documento define o padrão arquitetural do projeto (`br.com.xpto`) e o passo a passo para implementar novas
features. O objetivo é manter o núcleo de negócio (`domain`) isolado de frameworks, contratos HTTP (`presentation`) e
detalhes de banco de dados (`persistence`), garantindo código previsível, testável e fácil de evoluir.

---

## 1. Visão Geral e Regra de Dependência

O projeto é organizado por **módulo de negócio** (ex.: `stock`, `workorder`), dividido em quatro camadas internas:

```text
+-------------------------------------------------------------------+
|                   PRESENTATION (Entrada HTTP)                     |
|         Controller, Request/Response DTOs (Records), Mapper       |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                   APPLICATION (Orquestração)                      |
|         Service (@Transactional), Command DTOs (Records)          |
+----------------+---------------------------------+----------------+
                 |                                 |
                 v                                 v
+---------------------------------+ +-------------------------------+
|        DOMAIN (Núcleo)          | |   PERSISTENCE (Saída Banco)   |
| Records/Agregados, Enums,       | | JPA Entity, JpaRepository,    |
| Invariantes (Java puro)         | | PersistenceMapper             |
+---------------------------------+ +-------------------------------+
```

* **Regra de Ouro:** A camada `domain` é Java puro e não conhece Spring, JPA, HTTP ou JSON. As camadas `presentation`,
  `application` e `persistence` conhecem o `domain`, mas o `domain` nunca depende delas.

---

## 2. Estrutura de Pastas (Referência: Módulo `stock`)

```text
src/main/java/br/com/xpto/
└── stock/
    ├── presentation/                       # Camada REST (entrada/saída HTTP)
    │   ├── StockController.java            # Endpoints REST (/v1/stocks)
    │   ├── CreateStockItemRequest.java     # Record de entrada JSON + Bean Validation
    │   ├── StockItemResponse.java          # Record de saída JSON
    │   └── StockItemMapper.java            # Conversão Request/Domain <-> Command/Response
    │
    ├── application/                        # Orquestração transacional e casos de uso
    │   ├── CreateStockItemCommand.java     # Record tipado com dados da operação
    │   └── StockItemService.java           # Coordena @Transactional, domínio e persistência
    │
    ├── domain/                             # Núcleo de negócio (Java puro)
    │   ├── StockItem.java                  # Record de domínio com invariantes, factory e Builder
    │   ├── StockItemType.java              # Enum de domínio (PART, SUPPLY)
    │   └── StockItemMeasureUnit.java       # Enum de domínio (KG, G, ML, L, UNIT)
    │
    └── persistence/                        # Persistência relacional (JPA)
        ├── StockItemJpaEntity.java         # Entidade mapeada (@Entity, @Table)
        ├── StockItemJpaRepository.java     # Interface Spring Data JPA
        └── StockItemPersistenceMapper.java # Conversão StockItem <-> StockItemJpaEntity
```

---

## 3. Responsabilidades de Cada Camada

| Camada             | Papel Arquitetural                                                            | O que PODE conter                                                                                                                                                                 | O que NÃO PODE conter                                                                           |
|:-------------------|:------------------------------------------------------------------------------|:----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:------------------------------------------------------------------------------------------------|
| **`presentation`** | Expor endpoints REST (`/v1/...`), validar payloads e traduzir contratos JSON. | `@RestController`, `@Valid`, `Request`/`Response` (`record`) e `*Mapper` (conversão HTTP e parsing de strings para enums).                                                        | Regras de negócio, cálculos de saldo ou acesso direto a `JpaRepository` / `JpaEntity`.          |
| **`application`**  | Coordenar o caso de uso e delimitar transações.                               | `*Service` (`@Service`, `@Transactional`), `*Command` (`record`), chamadas ao `JpaRepository`, `*PersistenceMapper` e métodos do domínio.                                         | Regras de invariante espalhadas fora do domínio ou classes HTTP (`ResponseEntity`).             |
| **`domain`**       | Proteger invariantes e modelar conceitos e regras do negócio.                 | `record` ou classes Java puras, `BigDecimal`, `LocalDateTime`, construtor completo validado + `Builder`, factories (`createNew`), cálculos/comandos (`availableBalance`) e enums. | Anotações Spring/JPA (`@Entity`, `@Service`, `@Transactional`), DTOs HTTP ou chamadas ao banco. |
| **`persistence`**  | Persistir e consultar dados no banco via JPA.                                 | `@Entity`, `@Table`, `@PrePersist`/`@PreUpdate`, `JpaRepository` e `*PersistenceMapper`.                                                                                          | Regras de negócio que pertençam ao domínio.                                                     |

---

## 4. Passo a Passo para Criar uma Nova Feature

Sempre desenvolva **de dentro para fora**, seguindo esta ordem:

1. **`domain/` — Modele o núcleo primeiro:**
    * Crie os enums e o modelo de domínio (`record` ou classe imutável) em Java puro.
    * Centralize todas as validações de invariantes no construtor completo e exponha um `Builder` que delega para ele,
      além de factories expressivas (`createNew(...)`) e métodos de cálculo/transição de estado.

2. **`persistence/` — Mapeie a tabela e a conversão:**
    * Crie a migration da tabela e mapeie a `*JpaEntity` com `@Entity` e `@Table` (mantendo o construtor `protected` do
      Hibernate + construtor completo e `Builder`).
    * Crie a interface `*JpaRepository` estendendo `JpaRepository`.
    * Implemente o `*PersistenceMapper` com `toEntity(Domain)` e `toDomain(JpaEntity)`.

3. **`application/` — Orquestre o caso de uso:**
    * Crie um `*Command` (`record`) com os tipos já validados/parseados do domínio (ex.: enums, `BigDecimal`).
    * Implemente o método `@Transactional` no `*Service`:
        * **Criação:** instancia o domínio via `createNew(...)`, converte para `JpaEntity` com
          `persistenceMapper.toEntity(...)`, salva no `repository` e retorna `persistenceMapper.toDomain(savedEntity)`.
        * **Alteração:** busca a `JpaEntity` no `repository`, converte para domínio (`toDomain`), aplica a
          regra/transição no domínio, converte de volta (`toEntity`) e salva.

4. **`presentation/` — Exponha o endpoint REST:**
    * Crie os `record`s de `*Request` (usando `String` para enums de entrada quando quiser validação/parsing customizado
      e anotações `@NotBlank`, `@NotNull`, `@DecimalMin`) e `*Response`.
    * Implemente no `*Mapper` as conversões `toCommand(Request)` (incluindo parsing seguro de enums) e
      `toResponse(Domain)`.
    * Crie o endpoint no `*Controller` delegando para o `*Service` e retornando o `ResponseEntity` adequado (ex.:
      `201 Created` com `URI`).

---

## 5. Fluxo Ponta a Ponta (Exemplo: Criação de Item de Estoque)

```text
StockController.create(CreateStockItemRequest)
   │
   ▼  StockItemMapper.toCommand(request)  ──► Faz parsing seguro de enums
CreateStockItemCommand
   │
   ▼  StockItemService.create(command) [@Transactional]
StockItem.createNew(...)                  ──► Valida invariantes no domínio
   │
   ▼  StockItemPersistenceMapper.toEntity(item)
StockItemJpaEntity
   │
   ▼  StockItemJpaRepository.save(entity)
Banco de Dados
   │
   ▼  StockItemPersistenceMapper.toDomain(savedEntity)
StockItem
   │
   ▼  StockItemMapper.toResponse(created)
StockItemResponse (HTTP 201 Created)
```

---

## 6. Checklist Rápido de Conformidade

* [ ] **Domínio puro:** Zero imports de `jakarta.persistence.*` ou `org.springframework.*` dentro de `domain/`.
* [ ] **Sem vazamento de entidade JPA:** `*JpaEntity` nunca é retornada pelo `*Service` nem chega à camada
  `presentation`.
* [ ] **Validação única:** Construtor completo do domínio (e da `JpaEntity`) concentra as validações, e o `Builder`
  apenas delega para ele.
* [ ] **Fronteira HTTP limpa:** `Controller` trabalha apenas com `*Request`, `*Response` e `*Command`, sem regras de
  negócio.
* [ ] **Precisão e tipos:** Quantidades e preços modelados com `BigDecimal`, enums mapeados com
  `@Enumerated(EnumType.STRING)` e transações delimitadas no `*Service`.