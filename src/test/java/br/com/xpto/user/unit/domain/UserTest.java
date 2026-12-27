package br.com.xpto.user.unit.domain;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;
import br.com.xpto.user.domain.State;
import br.com.xpto.user.domain.User;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("User - Unit Tests")
class UserTest {
  @ParameterizedTest
  @CsvSource({
    "Natasha Romanoff, 52998224725, , 11987654321, natasha.romanoff@example.com",
    "Tony Stark Indústrias Ltda, , 64257031000105, 4132340022, tony.stark@example.com"
  })
  @DisplayName("Should preserve registration data and initialize only the creation timestamp")
  void shouldCreateNewUser(String name, String cpf, String cnpj, String phone, String email) {
    // Given
    final var contact = new Contact(phone, email);
    final var address =
        new Address(
            "Avenida dos Vingadores", "616", null, "05417000", "Pinheiros", "São Paulo", State.SP);
    final var before = LocalDateTime.now().withNano(0);

    // When
    final var user = User.createNew(name, cpf, cnpj, contact, address);

    // Then
    assertThat(user.id()).isNull();
    assertThat(user.name()).isEqualTo(name);
    assertThat(user.cpf()).isEqualTo(cpf);
    assertThat(user.cnpj()).isEqualTo(cnpj);
    assertThat(user.contact()).isEqualTo(contact);
    assertThat(user.address()).isEqualTo(address);
    assertThat(user.createdAt()).isBetween(before, LocalDateTime.now());
    assertThat(user.createdAt().getNano()).isZero();
    assertThat(user.updatedAt()).isNull();
  }

  @ParameterizedTest
  @CsvSource({
    "Natasha Romanoff, 52998224725, , 11987654321, natasha.romanoff@example.com",
    "Tony Stark Indústrias Ltda, , 64257031000105, 4132340022, tony.stark@example.com"
  })
  @DisplayName("Should preserve identity and creation time and set the update timestamp")
  void shouldUpdateUser(String name, String cpf, String cnpj, String phone, String email) {
    // Given
    final var contact = new Contact(phone, email);
    final var address =
        new Address(
            "Avenida dos Vingadores", "616", null, "05417000", "Pinheiros", "São Paulo", State.SP);
    final var createdAt = LocalDateTime.of(2025, 1, 1, 12, 0);
    final var existing = new User(42L, "Original User", cpf, cnpj, null, null, createdAt, null);
    final var before = LocalDateTime.now().withNano(0);

    // When
    final var user = existing.update(name, contact, address);

    // Then
    assertThat(user.id()).isEqualTo(42L);
    assertThat(user.name()).isEqualTo(name);
    assertThat(user.cpf()).isEqualTo(cpf);
    assertThat(user.cnpj()).isEqualTo(cnpj);
    assertThat(user.contact()).isEqualTo(contact);
    assertThat(user.address()).isEqualTo(address);
    assertThat(user.updatedAt()).isBetween(before, LocalDateTime.now());
    assertThat(user.updatedAt().getNano()).isZero();
    assertThat(user.createdAt()).isEqualTo(createdAt);
  }
}
