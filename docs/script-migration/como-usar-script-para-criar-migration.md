# Migrations (Flyway)

As migrations seguem o padrão `V<yyyyMMddHHmmss>__<descricao>.sql` e são geradas automaticamente em
`src/main/resources/db/migration`.

## Como usar

**Linux / macOS:**

```
./script/create-migration.sh <descricao>

```

*(Na primeira vez, dê permissão de execução com `chmod +x script/create-migration.sh`.)*

**Windows:**

```
script\create-migration.bat <descricao>

```

## Exemplos

```
./script/create-migration.sh create_table_user
./script/create-migration.sh create_table_stock_item
./script/create-migration.sh insert_parts_and_supplies_into_stock_item

```

Arquivos gerados:

```
src/main/resources/db/migration/
├── V20261221183615__create_table_user.sql
├── V20261221183710__create_table_stock_item.sql
└── V20261221183752__insert_parts_and_supplies_into_stock_item.sql

```

## Regras

* Não altere nem renomeie migrations já aplicadas no banco.

* Use sempre underline (`_`) para separar as palavras no nome da migration (ex.: `create_table_user`).