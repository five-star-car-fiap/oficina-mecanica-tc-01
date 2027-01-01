package br.com.xpto.user.unit.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import br.com.xpto.user.domain.State;
import br.com.xpto.user.presentation.AddressRequest;
import br.com.xpto.user.presentation.ContactRequest;
import br.com.xpto.user.presentation.CreateUserRequest;
import br.com.xpto.user.presentation.LoginRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("CreateUserRequest - Validation Tests")
class CreateUserRequestTest {

  private static final String CPF = "52998224725";
  private static final String CNPJ = "64257031000105";
  private static ValidatorFactory validatorFactory;
  private static Validator validator;

  @BeforeAll
  static void setUpValidator() {
    validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @AfterAll
  static void closeValidator() {
    validatorFactory.close();
  }

  private static CreateUserRequest request(String cpf, String cnpj) {
    return new CreateUserRequest(
        "Natasha Romanoff",
        cpf,
        cnpj,
        new ContactRequest("11987654321"),
        new AddressRequest(
            "Avenida dos Vingadores", "616", null, "05417000", "Pinheiros", "São Paulo", State.SP),
        new LoginRequest("natasha.romanoff@example.com", "Senha@123"));
  }

  static Stream<Arguments> documents() {
    return Stream.of(
        arguments(CPF, null, true),
        arguments(null, CNPJ, true),
        arguments(null, null, false),
        arguments(CPF, CNPJ, false));
  }

  @ParameterizedTest
  @MethodSource("documents")
  @DisplayName("Should require exactly one of CPF and CNPJ")
  void shouldRequireExactlyOneDocument(String cpf, String cnpj, boolean valid) {
    // Given
    final var request = request(cpf, cnpj);

    // When
    final var violations = validator.validate(request);

    // Then
    if (valid) {
      assertThat(violations).isEmpty();
    } else {
      assertThat(violations)
          .extracting(v -> v.getPropertyPath().toString())
          .containsExactly("documentValid");
    }
  }

  @Test
  @DisplayName("Should require contact, address and login")
  void shouldRequireContactAddressAndLogin() {
    // Given
    final var request = new CreateUserRequest("Natasha Romanoff", CPF, null, null, null, null);

    // When
    final var violations = validator.validate(request);

    // Then
    assertThat(violations)
        .extracting(v -> v.getPropertyPath().toString())
        .containsExactlyInAnyOrder("contact", "address", "login");
  }

  @Test
  @DisplayName("Should validate nested contact, address and login fields")
  void shouldValidateNestedContactAddressAndLogin() {
    // Given
    final var contact = new ContactRequest("123");
    final var login = new LoginRequest("invalid", "Senha123");
    final var address =
        new AddressRequest(
            "Avenida dos Vingadores",
            "1234567",
            null,
            "05417-000",
            "Pinheiros",
            "São Paulo",
            State.SP);
    final var request =
        new CreateUserRequest("Natasha Romanoff", CPF, null, contact, address, login);

    // When
    final var violations = validator.validate(request);

    // Then
    assertThat(violations)
        .extracting(v -> v.getPropertyPath().toString())
        .containsExactlyInAnyOrder(
            "contact.phone",
            "address.number",
            "address.zipCode",
            "login.email",
            "login.password");
  }

  static Stream<Arguments> passwordsByByteLength() {
    return Stream.of(
        arguments("Ab@1" + "ç".repeat(34), null),
        arguments("Ab@1" + "ç".repeat(34) + "a", "passwordWithinByteLimit"),
        arguments("Ab@1" + "ç".repeat(68), "passwordWithinByteLimit"),
        arguments("Ab@1" + "ç".repeat(69), "password"));
  }

  @ParameterizedTest
  @MethodSource("passwordsByByteLength")
  @DisplayName("Should limit the password to the 72 bytes supported by BCrypt")
  void shouldLimitPasswordBytes(String password, String invalidField) {
    // Given
    final var login = new LoginRequest("natasha.romanoff@example.com", password);

    // When
    final var violations = validator.validate(login);

    // Then
    if (invalidField == null) {
      assertThat(violations).isEmpty();
    } else {
      assertThat(violations)
          .extracting(v -> v.getPropertyPath().toString())
          .containsExactly(invalidField);
    }
  }

  private static Class<?> requestType(String field) {
    return switch (field) {
      case "name", "cpf", "cnpj" -> CreateUserRequest.class;
      case "phone" -> ContactRequest.class;
      case "email", "password" -> LoginRequest.class;
      default -> AddressRequest.class;
    };
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "name",
        "phone",
        "email",
        "password",
        "street",
        "number",
        "zipCode",
        "neighborhood",
        "city"
      })
  @DisplayName("Should reject null, empty and blank text in required fields")
  void shouldRequireNonBlankText(String field) {
    // Given
    final var type = requestType(field);

    // When
    final var missing = validator.validateValue(type, field, null);
    final var empty = validator.validateValue(type, field, "");
    final var blank = validator.validateValue(type, field, "   ");

    // Then
    assertViolation(missing, "NotBlank");
    assertViolation(empty, "NotBlank");
    assertViolation(blank, "NotBlank");
  }

  static Stream<Arguments> limits() {
    String email = "a".repeat(64) + "@" + ("b".repeat(62) + ".").repeat(3) + "c";
    return Stream.of(
        arguments("name", "A " + "b".repeat(253)),
        arguments("email", email),
        arguments("password", "Abc@1234" + "a".repeat(64)),
        arguments("street", "A".repeat(255)),
        arguments("number", "1".repeat(6)),
        arguments("complement", "A".repeat(255)),
        arguments("neighborhood", "A".repeat(50)),
        arguments("city", "A".repeat(100)));
  }

  @ParameterizedTest(name = "{0} - maximum length")
  @MethodSource("limits")
  @DisplayName("Should accept the maximum length and reject one extra character")
  void shouldAcceptLimitAndRejectOneExtraCharacter(String field, String value) {
    // Given
    final var type = requestType(field);

    // When
    final var atLimit = validator.validateValue(type, field, value);
    final var overLimit = validator.validateValue(type, field, value + "a");

    // Then
    assertThat(atLimit).isEmpty();
    assertViolation(overLimit, "Size");
  }

  static Stream<Arguments> invalidValues() {
    return Stream.of(
        arguments("name", "Natasha", "Pattern"),
        arguments("name", "Natasha ", "Pattern"),
        arguments("name", " Natasha Romanoff", "Pattern"),
        arguments("cpf", "52998224726", "CPF"),
        arguments("cpf", "11111111111", "CPF"),
        arguments("cpf", "529.982.247-25", "Pattern"),
        arguments("cpf", "123", "Pattern"),
        arguments("cpf", "", "Pattern"),
        arguments("cnpj", "64257031000106", "CNPJ"),
        arguments("cnpj", "64.257.031/0001-05", "Pattern"),
        arguments("cnpj", "123", "Pattern"),
        arguments("cnpj", "", "Pattern"),
        arguments("phone", "01987654321", "Pattern"),
        arguments("phone", "11887654321", "Pattern"),
        arguments("phone", "1162345678", "Pattern"),
        arguments("phone", "(11) 98765-4321", "Pattern"),
        arguments("phone", "1198765432", "Pattern"),
        arguments("email", "natasha.romanoff.example.com", "Email"),
        arguments("email", "natasha.romanoff@", "Email"),
        arguments("password", "Abc@123", "Size"),
        arguments("password", "12345@78", "Pattern"),
        arguments("password", "Senha@abc", "Pattern"),
        arguments("password", "Senha1234", "Pattern"),
        arguments("password", "Senha 1234", "Pattern"),
        arguments("zipCode", "1234567", "Pattern"),
        arguments("zipCode", "123456789", "Pattern"),
        arguments("zipCode", "1234-5678", "Pattern"),
        arguments("zipCode", "01001-000", "Pattern"),
        arguments("zipCode", "ABCDE123", "Pattern"),
        arguments("neighborhood", "Centro@", "Pattern"),
        arguments("city", "Cidade123", "Pattern"),
        arguments("city", "São  Paulo", "Pattern"),
        arguments("city", "São Paulo ", "Pattern"),
        arguments("state", null, "NotNull"));
  }

  @ParameterizedTest
  @MethodSource("invalidValues")
  @DisplayName("Should reject invalid field values")
  void shouldRejectInvalidValue(String field, Object value, String constraint) {
    // Given
    final var type = requestType(field);

    // When
    final var violations = validator.validateValue(type, field, value);

    // Then
    assertViolation(violations, constraint);
  }

  static Stream<Arguments> validValues() {
    return Stream.of(
        arguments("name", "Capitão Steve Rogers"),
        arguments("phone", "1123456789"),
        arguments("phone", "1151234567"),
        arguments("phone", "21987654321"),
        arguments("email", "natasha.romanoff+teste@example.com"),
        arguments("password", "Abc@1234"),
        arguments("password", "senha_123"),
        arguments("street", "Avenida dos Vingadores"),
        arguments("number", "S/N"),
        arguments("complement", null),
        arguments("complement", ""),
        arguments("zipCode", "01001000"),
        arguments("neighborhood", "25 de Março"),
        arguments("neighborhood", "Vila D'Ávila"),
        arguments("city", "Ji-Paraná"),
        arguments("city", "Santa Bárbara d'Oeste"));
  }

  @ParameterizedTest
  @MethodSource("validValues")
  @DisplayName("Should accept valid field values")
  void shouldAcceptValidValue(String field, String value) {
    // Given
    final var type = requestType(field);

    // When
    final var violations = validator.validateValue(type, field, value);

    // Then
    assertThat(violations).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(State.class)
  @DisplayName("Should accept every Brazilian state")
  void shouldAcceptEachState(State state) {
    // Given
    final var address =
        new AddressRequest(
            "Avenida dos Vingadores", "616", null, "05417000", "Pinheiros", "São Paulo", state);

    // When
    final var violations = validator.validate(address);

    // Then
    assertThat(violations).isEmpty();
  }

  private static void assertViolation(
      Set<? extends ConstraintViolation<?>> violations, String constraint) {
    assertThat(violations)
        .extracting(
            v -> v.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName())
        .contains(constraint);
  }
}
