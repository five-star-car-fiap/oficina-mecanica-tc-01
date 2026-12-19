package br.com.xpto.user.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import br.com.xpto.user.domain.State;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class CreateUserRequestTest {
  private static final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
  private static final Validator validator = factory.getValidator();
  private static final String CPF = "52998224725";
  private static final String CNPJ = "64257031000105";

  @AfterAll
  static void closeFactory() {
    factory.close();
  }

  private static CreateUserRequest request(String cpf, String cnpj) {
    return new CreateUserRequest(
        "Marina Silva",
        cpf,
        cnpj,
        new ContactRequest("11987654321", "marina@example.com"),
        new AddressRequest(
            "Rua das Flores", "123", null, "05417000", "Pinheiros", "São Paulo", State.SP));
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
  void shouldRequireExactlyOneDocument(String cpf, String cnpj, boolean valid) {
    var violations = validator.validate(request(cpf, cnpj));
    if (valid) {
      assertThat(violations).isEmpty();
    } else {
      assertThat(violations)
          .extracting(v -> v.getPropertyPath().toString())
          .containsExactly("documentValid");
    }
  }

  @Test
  void shouldRequireContactAndAddress() {
    var request = new CreateUserRequest("Marina Silva", CPF, null, null, null);
    assertThat(validator.validate(request))
        .extracting(v -> v.getPropertyPath().toString())
        .containsExactlyInAnyOrder("contact", "address");
  }

  @Test
  void shouldValidateNestedContactAndAddress() {
    var contact = new ContactRequest("11987654321", "invalid");
    var address =
        new AddressRequest(
            "Rua das Flores", "1234567", null, "05417-000", "Pinheiros", "São Paulo", State.SP);
    var request = new CreateUserRequest("Marina Silva", CPF, null, contact, address);
    assertThat(validator.validate(request))
        .extracting(v -> v.getPropertyPath().toString())
        .containsExactlyInAnyOrder("contact.email", "address.number", "address.zipCode");
  }

  private static Class<?> requestType(String field) {
    return switch (field) {
      case "name", "cpf", "cnpj" -> CreateUserRequest.class;
      case "phone", "email" -> ContactRequest.class;
      default -> AddressRequest.class;
    };
  }

  private static void assertViolation(String field, Object value, String constraint) {
    var errors = validator.validateValue(requestType(field), field, value);
    assertThat(errors)
        .extracting(
            v -> v.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName())
        .contains(constraint);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"name", "phone", "email", "street", "number", "zipCode", "neighborhood", "city"})
  void shouldRequireNonBlankText(String field) {
    assertViolation(field, null, "NotBlank");
    assertViolation(field, "", "NotBlank");
    assertViolation(field, "   ", "NotBlank");
  }

  static Stream<Arguments> limits() {
    String email = "a".repeat(64) + "@" + ("b".repeat(62) + ".").repeat(3) + "c";
    return Stream.of(
        arguments("name", "A " + "b".repeat(253)),
        arguments("email", email),
        arguments("street", "A".repeat(255)),
        arguments("number", "1".repeat(6)),
        arguments("complement", "A".repeat(255)),
        arguments("neighborhood", "A".repeat(50)),
        arguments("city", "A".repeat(100)));
  }

  @ParameterizedTest(name = "{0} - tamanho máximo")
  @MethodSource("limits")
  void shouldAcceptLimitAndRejectOneExtraCharacter(String field, String value) {
    assertThat(validator.validateValue(requestType(field), field, value)).isEmpty();
    assertViolation(field, value + "a", "Size");
  }

  static Stream<Arguments> invalidValues() {
    return Stream.of(
        arguments("name", "Marina", "Pattern"),
        arguments("name", "Marina ", "Pattern"),
        arguments("name", " Marina Silva", "Pattern"),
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
        arguments("email", "marina.example.com", "Email"),
        arguments("email", "marina@", "Email"),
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
  void shouldRejectInvalidValue(String field, Object value, String constraint) {
    assertViolation(field, value, constraint);
  }

  static Stream<Arguments> validValues() {
    return Stream.of(
        arguments("name", "José da Silva"),
        arguments("phone", "1123456789"),
        arguments("phone", "1151234567"),
        arguments("phone", "21987654321"),
        arguments("email", "marina+teste@example.com"),
        arguments("street", "Paulista"),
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
  void shouldAcceptValidValue(String field, String value) {
    assertThat(validator.validateValue(requestType(field), field, value)).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(State.class)
  void shouldAcceptEachState(State state) {
    assertThat(validator.validateValue(AddressRequest.class, "state", state)).isEmpty();
  }
}
