# ADR-001: Adoção do MySQL como SGBD padrão

**Data: 02/12/2026**

**Status:** Proposta

---

## Contexto

Para o projeto MVP referente a aplicação de **Ordem de Serviço (OS)** para uma mecânica de veículos. O domínio é rico e envolve relacionamento entre as entidades além de regras de negócio bem definidas para a mecânica.

**Requisitos funcionais**
- Cadastro da OS, cliente, veículos, mecânicos, serviços, peças, insumos.
- Gestão e acompanhamento do status da OS (Aguardando Veículo, Veículo Recebido, Em Diagnóstico, Aguardando Aprovação do Orçamento, Em Execução, Aguardando a Retirada do Veículo, Veículo Entregue e Cancelada)
- Controle e gestão do estoque de peças e insumos

---

## Decisão

Adotar o Banco de dados Relacional MySQL na versão 8.0+

---

## Consequências

**Positivas**
- Garante integridade entre cliente, veículo, OS, peças e insumos com transações ACID e chaves estrangeiras.
- Simples de subir, barato e fácil de manter no MVP com bom suporte nos principais ORMs e frameworks.
- Curva de aprendizado curta.
- Ótimo custo benefício, é open source e tem compatibilidades com  hospedagem em clouds como AWS RDS.

**Negativas**

- Exige disciplina com migrations para evoluir o schema sem quebrar o que já está rodando.
- Tem o desempenho degrado para armazenamento de arquivos binários como registro, caso necessário essa funcionalidade.
- Registros menos flexíveis no caos em que é necessário salvar dados como JSON.