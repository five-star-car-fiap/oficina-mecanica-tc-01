package br.com.xpto.user.unit.domain;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;
import br.com.xpto.user.domain.LoginUserDetails;
import br.com.xpto.user.domain.Role;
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
  @DisplayName("Should create an active customer with the registration data and no timestamps")
  void shouldCreateNewUser(String name, String cpf, String cnpj, String phone, String email) {
    // Given
    final var contact = new Contact(phone);
    final var login = new LoginUserDetails(email, "Senha@123");
    final var address =
        new Address(
            "Avenida dos Vingadores", "616", null, "05417000", "Pinheiros", "São Paulo", State.SP);

    // When
    final var user = User.create(name, cpf, cnpj, contact, address, login);

    // Then
    assertThat(user.id()).isNull();
    assertThat(user.name()).isEqualTo(name);
    assertThat(user.cpf()).isEqualTo(cpf);
    assertThat(user.cnpj()).isEqualTo(cnpj);
    assertThat(user.contact()).isEqualTo(contact);
    assertThat(user.address()).isEqualTo(address);
    assertThat(user.loginUserDetails()).isEqualTo(login);
    assertThat(user.active()).isTrue();
    assertThat(user.role()).isEqualTo(Role.CUSTOMER);
    assertThat(user.createdAt()).isNull();
    assertThat(user.updatedAt()).isNull();
  }

  @ParameterizedTest
  @CsvSource({
    "Natasha Romanoff, 52998224725, , 11987654321, natasha.romanoff@example.com",
    "Tony Stark Indústrias Ltda, , 64257031000105, 4132340022, tony.stark@example.com"
  })
  @DisplayName("Should preserve identity, login, status, role and timestamps when changing the document number")
  void shouldUpdateUser(String name, String cpf, String cnpj, String phone, String email) {
    // Given
    final var contact = new Contact(phone);
    final var login = new LoginUserDetails(email, "Senha@123");
    final var address =
        new Address(
            "Avenida dos Vingadores", "616", null, "05417000", "Pinheiros", "São Paulo", State.SP);
    final var createdAt = LocalDateTime.of(2025, 1, 1, 12, 0);
    final var existing =
        User.builder()
            .id(42L)
            .name("Original User")
            .cpf(cpf == null ? null : "49628173022")
            .cnpj(cnpj == null ? null : "64257036000138")
            .loginUserDetails(login)
            .active(false)
            .role(Role.ADMIN)
            .createdAt(createdAt)
            .updatedAt(createdAt.plusDays(1))
            .build();

    // When
    final var user = existing.update(name, cpf, cnpj, contact, address);

    // Then
    assertThat(user.id()).isEqualTo(42L);
    assertThat(user.name()).isEqualTo(name);
    assertThat(user.cpf()).isEqualTo(cpf);
    assertThat(user.cnpj()).isEqualTo(cnpj);
    assertThat(user.contact()).isEqualTo(contact);
    assertThat(user.address()).isEqualTo(address);
    assertThat(user.loginUserDetails()).isEqualTo(login);
    assertThat(user.active()).isFalse();
    assertThat(user.role()).isEqualTo(Role.ADMIN);
    assertThat(user.updatedAt()).isEqualTo(existing.updatedAt());
    assertThat(user.createdAt()).isEqualTo(createdAt);
  }
}
