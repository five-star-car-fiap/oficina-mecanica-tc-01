# Diretriz de Testes Unitários

## Stack

- **JUnit 5** (`@Test`, `@ParameterizedTest`, `@DisplayName`, `@ExtendWith(MockitoExtension.class)`)
- **Mockito** (`BDDMockito.given` / `then`, `InOrder` quando a ordem importa)
- **AssertJ** (`assertThat`, `assertThatThrownBy`, `isEqualByComparingTo` para `BigDecimal`)

## Estrutura e Nomenclatura

- Espelhar as camadas em pacotes `unit.*` (ex.: `unit.presentation`, `unit.application`, `unit.domain`,
  `unit.persistence`, `unit.utils`).
- Usar `@DisplayName` em **inglês** na classe e em cada método de teste.
- Estruturar os testes com comentários `// Given`, `// When` e `// Then`.
- Nomear métodos em camelCase começando com `should...`.

## Regras

- Cobrir caminho feliz, nulos/brancos, limites, formatos inválidos e invariantes de domínio/persistência.
- Usar `@ParameterizedTest` com `@NullAndEmptySource` e `@ValueSource` para entradas inválidas repetitivas.
- Garantir `never()` em colaboradores nos cenários de exceção.
- Acessar callbacks JPA `protected` (`onCreate`, `onUpdate`) via helper de reflexão quando o teste estiver em
  `unit.persistence`.
- Usar `isEqualByComparingTo` em valores monetários e saldos `BigDecimal`.