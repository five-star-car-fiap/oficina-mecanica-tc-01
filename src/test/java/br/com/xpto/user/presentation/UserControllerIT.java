package br.com.xpto.user.presentation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.shared.presentation.ApiResponse.ApiError;
import br.com.xpto.shared.presentation.ApiResponse.FieldError;
import br.com.xpto.user.domain.State;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class UserControllerIT {

  @Autowired private TestRestTemplate restTemplate;

  @Autowired private ObjectMapper objectMapper;

  private static final ParameterizedTypeReference<ApiResponse<UserResponse>> SUCCESS_RESPONSE =
      new ParameterizedTypeReference<>() {};

  private static final ParameterizedTypeReference<ApiResponse<Void>> ERROR_RESPONSE =
      new ParameterizedTypeReference<>() {};

  private UserResponse assertSuccess(
      ResponseEntity<ApiResponse<UserResponse>> response, HttpStatus status) {
    assertThat(response.getStatusCode()).isEqualTo(status);
    final var body = response.getBody();
    assertThat(body).isNotNull();
    assertThat(body.error()).isNull();
    assertThat(body.data()).isNotNull();
    return body.data();
  }

  private ApiError assertError(
      ResponseEntity<ApiResponse<Void>> response, HttpStatus status, String message) {
    assertThat(response.getStatusCode()).isEqualTo(status);
    final var body = response.getBody();
    assertThat(body).isNotNull();
    assertThat(body.data()).isNull();
    assertThat(body.error()).isNotNull();
    assertThat(body.error().timestamp()).isNotNull();
    assertThat(body.error().message()).isEqualTo(message);
    return body.error();
  }

  @Nested
  class GetUserById {

    @Test
    void shouldReturnUserWhenSearchingByValidId() throws JsonProcessingException {
      final var response =
          restTemplate.exchange(
              "/v1/users/1", HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE);
      final var user = assertSuccess(response, HttpStatus.OK);
      assertThat(user.id()).isEqualTo(1L);
      assertThat(user.contact().phone()).isEqualTo("11900000021");
      assertThat(user.createdAt()).isNotNull();
      assertThat(user.name()).isEqualTo("Steve Rogers");
      assertThat(user.address().zipCode()).isEqualTo("05417000");
      assertThat(user.address().state()).isEqualTo(State.SP);
    }

    @ParameterizedTest
    @CsvSource({
      "6, Vila D'Ávila, São Paulo, 12",
      "8, Centro, Ji-Paraná, 90",
      "10, Santo Antônio, Recife, 123456"
    })
    void shouldPreserveAddressWhenSearchingById(
        long id, String neighborhood, String city, String number) {
      final var response =
          restTemplate.exchange("/v1/users/{id}", HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE, id);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
      AddressResponse address = assertSuccess(response, HttpStatus.OK).address();
      assertThat(address.neighborhood()).isEqualTo(neighborhood);
      assertThat(address.city()).isEqualTo(city);
      assertThat(address.number()).isEqualTo(number);
    }

    @Test
    void shouldReturnError404WhenSearchingByNonExistentId() throws JsonProcessingException {
      Long id = 999L;
      ResponseEntity<String> responseGet =
          restTemplate.getForEntity("/v1/users/%d".formatted(id), String.class);
      assertEquals(HttpStatus.NOT_FOUND, responseGet.getStatusCode());
      assertThat(objectMapper.readTree(responseGet.getBody()).has("validations")).isFalse();

      ApiResponse<?> exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ApiResponse.class);
      assertThat(exceptionResponse.error().message())
          .isEqualTo("User with ID %d was not found.".formatted(id));
    }

    @Test
    void shouldReturnBadRequestWhenBlankIdConvertsToNull() {
      var response = restTemplate.getForEntity("/v1/users/{id}", JsonNode.class, " ");

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      assertThat(response.getBody().required("status").asInt()).isEqualTo(400);
      assertThat(response.getBody().required("error").asText()).isEqualTo("Bad Request");
    }

    @ParameterizedTest
    @CsvSource({
      "-1, Invalid data., User ID must be positive.",
      "0, Invalid data., User ID must be positive.",
      "1.5, Invalid parameter., Invalid parameter type.",
      "9223372036854775808, Invalid parameter., Invalid parameter type.",
      "'abc', Invalid parameter., Invalid parameter type."
    })
    void shouldReturnError400WhenSearchingByInvalidId(
        String id, String expectedSummary, String expectedMessage) throws JsonProcessingException {
      ResponseEntity<String> responseGet =
          restTemplate.getForEntity("/v1/users/%s".formatted(id), String.class);
      ApiResponse<?> exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ApiResponse.class);

      assertThat(exceptionResponse.error().timestamp()).isNotNull();
      assertThat(responseGet.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      assertThat(exceptionResponse.error().fields())
          .containsExactly(new FieldError("id", expectedMessage));
      assertThat(exceptionResponse.error().message()).isEqualTo(expectedSummary);
    }
  }

  @Nested
  class GetUserByCpf {

    @ParameterizedTest
    @CsvSource({
      "49628173022, Steve Rogers, 124, Apto 32",
      "49628173103, Bruce Banner, 203,",
      "49628173294, Wanda Maximoff, 17A,",
      "49628173375, Sam Wilson, S/N, Km 4",
      "49628173456, T'Challa Udaku, 8, Casa 2"
    })
    void shouldReturnUserWhenSearchingByValidCpf(
        String cpf, String name, String number, String complement) throws JsonProcessingException {
      final var response =
          restTemplate.exchange(
              "/v1/users?cpf=%s".formatted(cpf), HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE);
      final var user = assertSuccess(response, HttpStatus.OK);
      assertThat(user.name()).isEqualTo(name);
      assertThat(user.cnpj()).isNull();
      assertThat(user.address().number()).isEqualTo(number);
      assertThat(user.address().complement()).isEqualTo(complement);
      assertThat(user.cpf()).isEqualTo(cpf);
    }

    @Test
    void shouldReturnError404WhenSearchingByNotExistCpf() throws JsonProcessingException {
      String cpf = "12345678909";
      ResponseEntity<String> responseGet =
          restTemplate.getForEntity("/v1/users?cpf=%s".formatted(cpf), String.class);
      assertEquals(HttpStatus.NOT_FOUND, responseGet.getStatusCode());

      ApiResponse<?> exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ApiResponse.class);
      assertThat(exceptionResponse).isInstanceOf(ApiResponse.class);
      assertThat(exceptionResponse.error().message())
          .isEqualTo("User with CPF %s was not found.".formatted(cpf));
    }

    @ParameterizedTest
    @CsvSource({
      "abc,Invalid CPF.",
      "123, Invalid CPF.",
      "12345678900, Invalid CPF.",
      "'', CPF is required.",
      "' ', CPF is required."
    })
    void shouldReturnError400WhenSearchingByInvalidCpf(String cpf, String expectedMessage)
        throws JsonProcessingException {
      ResponseEntity<String> responseGet =
          restTemplate.getForEntity("/v1/users?cpf=%s".formatted(cpf), String.class);
      ApiResponse<?> exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ApiResponse.class);

      assertThat(exceptionResponse.error().timestamp()).isNotNull();
      assertThat(exceptionResponse).isInstanceOf(ApiResponse.class);
      assertThat(responseGet.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      assertThat(exceptionResponse.error().fields())
          .contains(new FieldError("cpf", expectedMessage));
      assertThat(exceptionResponse.error().message()).isEqualTo("Invalid data.");
    }
  }

  @Test
  void shouldRejectSimultaneousCpfAndCnpj() {
    var response = restTemplate.getForEntity(
        "/v1/users?cpf=49628173022&cnpj=64257031000105", String.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
  }

  @Nested
  class GetUserByCnpj {

    @ParameterizedTest
    @CsvSource({
      "64257031000105, Tony Stark Indústrias Ltda, 4132340022, tony.stark@example.com",
      "64257032000150, Clint Barton Treinamentos Ltda, 51900000024, clint.barton+arco@example.com",
      "64257033000102, Thor Odinson Energia Ltda, 11900000026, thor.odinson@example.com",
      "64257034000149, Scott Lang Tecnologia Ltda, 69900000028, scott.lang@example.com",
      "64257035000193, Carol Danvers Aviação Ltda, 81900000030, carol.danvers@example.com"
    })
    void shouldReturnUserWhenSearchingByValidCnpj(
        String cnpj, String name, String phone, String email) throws JsonProcessingException {
      final var response =
          restTemplate.exchange(
              "/v1/users?cnpj=%s".formatted(cnpj), HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE);
      final var user = assertSuccess(response, HttpStatus.OK);
      assertThat(user.name()).isEqualTo(name);
      assertThat(user.cpf()).isNull();
      assertThat(user.contact()).isEqualTo(new ContactResponse(phone, email));
      assertThat(user.cnpj()).isEqualTo(cnpj);
    }

    @Test
    void shouldReturnError404WhenSearchingByNotExistCnpj() throws JsonProcessingException {
      String cnpj = "12345678000195";
      ResponseEntity<String> responseGet =
          restTemplate.getForEntity("/v1/users?cnpj=%s".formatted(cnpj), String.class);
      assertEquals(HttpStatus.NOT_FOUND, responseGet.getStatusCode());

      ApiResponse<?> exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ApiResponse.class);
      assertThat(exceptionResponse).isInstanceOf(ApiResponse.class);
      assertThat(exceptionResponse.error().message())
          .isEqualTo("User with CNPJ %s was not found.".formatted(cnpj));
    }

    @ParameterizedTest
    @CsvSource({
      "abc,Invalid CNPJ.",
      "123, Invalid CNPJ.",
      "12345678000199, Invalid CNPJ.",
      "'', CNPJ is required.",
      "' ', CNPJ is required."
    })
    void shouldReturnError400WhenSearchingByInvalidCnpj(String cnpj, String expectedMessage)
        throws JsonProcessingException {
      ResponseEntity<String> responseGet =
          restTemplate.getForEntity("/v1/users?cnpj=%s".formatted(cnpj), String.class);
      ApiResponse<?> exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ApiResponse.class);

      assertThat(exceptionResponse.error().timestamp()).isNotNull();
      assertThat(exceptionResponse).isInstanceOf(ApiResponse.class);
      assertThat(responseGet.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      assertThat(exceptionResponse.error().fields())
          .contains(new FieldError("cnpj", expectedMessage));
      assertThat(exceptionResponse.error().message()).isEqualTo("Invalid data.");
    }
  }

  @Nested
  class CreateUser {

    private final ContactRequest contact =
        new ContactRequest("11987654321", "natasha.romanoff@example.com");

    private final AddressRequest address =
        new AddressRequest(
            "Avenida dos Vingadores",
            "616",
            "Torre dos Vingadores",
            "05417000",
            "Pinheiros",
            "São Paulo",
            State.SP);

    private CreateUserRequest individualRequest() {
      return new CreateUserRequest("Natasha Romanoff", "52998224725", null, contact, address);
    }

    @Test
    void shouldCreateIndividualAndFindItByCpf() {
      CreateUserRequest individual = individualRequest();

      final var response =
          restTemplate.exchange(
              "/v1/users", HttpMethod.POST, new HttpEntity<>(individual), SUCCESS_RESPONSE);

      final var created = assertSuccess(response, HttpStatus.CREATED);
      assertThat(created.id()).isPositive();
      assertThat(created.createdAt()).isNotNull();
      assertThat(response.getHeaders().getLocation().getPath()).isEqualTo("/v1/users/" + created.id());
      assertThat(created.name()).isEqualTo(individual.name());
      assertThat(created.cpf()).isEqualTo(individual.cpf());
      assertThat(created.cnpj()).isNull();
      assertThat(created.contact().phone()).isEqualTo(individual.contact().phone());
      assertThat(created.contact().email()).isEqualTo(individual.contact().email());

      final var lookup =
          restTemplate.exchange(
              "/v1/users?cpf={cpf}", HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE, individual.cpf());

      assertThat(assertSuccess(lookup, HttpStatus.OK)).isEqualTo(created);
    }

    @Test
    void shouldCreateCompanyAndFindItByCnpj() {
      CreateUserRequest company =
          new CreateUserRequest(
              "Pepper Potts Tecnologia Ltda",
              null,
              "64257036000138",
              new ContactRequest("11987654322", "pepper.potts@example.com"),
              address);

      final var response =
          restTemplate.exchange(
              "/v1/users", HttpMethod.POST, new HttpEntity<>(company), SUCCESS_RESPONSE);

      final var created = assertSuccess(response, HttpStatus.CREATED);
      assertThat(created.id()).isPositive();
      assertThat(created.createdAt()).isNotNull();
      assertThat(response.getHeaders().getLocation().getPath()).isEqualTo("/v1/users/" + created.id());
      assertThat(created.name()).isEqualTo(company.name());
      assertThat(created.cpf()).isNull();
      assertThat(created.cnpj()).isEqualTo(company.cnpj());
      assertThat(created.contact().phone()).isEqualTo(company.contact().phone());
      assertThat(created.contact().email()).isEqualTo(company.contact().email());

      final var lookup =
          restTemplate.exchange(
              "/v1/users?cnpj={cnpj}", HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE, company.cnpj());

      assertThat(assertSuccess(lookup, HttpStatus.OK)).isEqualTo(created);
    }

    @ParameterizedTest(name = "Duplicate {0} returns HTTP 409")
    @CsvSource({
      "cpf, 49628173022, , 11987654323, vision@example.com",
      "cnpj, , 64257031000105, 11987654323, vision@example.com",
      "phone, 49628173537, , 11900000021, vision@example.com",
      "email, 49628173537, , 11987654323, steve.rogers@example.com"
    })
    void shouldRejectDuplicateRegistration(
        String field, String cpf, String cnpj, String phone, String email) {
      var request =
          new CreateUserRequest(
              "Vision Westview", cpf, cnpj, new ContactRequest(phone, email), address);
      var response = restTemplate.postForEntity("/v1/users", request, ApiResponse.class);

      assertThat(response.getStatusCode()).as("Duplicate %s", field).isEqualTo(HttpStatus.CONFLICT);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().error().message()).isEqualTo("A unique value is already in use.");
    }

    @Test
    void shouldReturnAllValidationsIncludingRepeatedFields() {
      ObjectNode body = objectMapper.valueToTree(individualRequest());
      body.remove("cpf");
      body.withObject("/contact").put("phone", "").put("email", "invalid");
      body.withObject("/address").put("zipCode", "123");

      var response = restTemplate.postForEntity("/v1/users", body, ApiResponse.class);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().error().message()).isEqualTo("Invalid data.");
      assertThat(response.getBody().error().fields())
          .containsExactlyInAnyOrder(
              new FieldError(
                  "documentValid", "Either CPF or CNPJ must be provided, but not both."),
              new FieldError("contact.phone", "Phone is required."),
              new FieldError("contact.phone", "Invalid phone."),
              new FieldError("contact.email", "Invalid email."),
              new FieldError("address.zipCode", "Invalid zip code."));
    }

    @Test
    @DisplayName("Should return 400 for an unknown state")
    void shouldRejectUnknownState() {
      // Given
      final var uri = "/v1/users";
      ObjectNode body = objectMapper.valueToTree(individualRequest());
      body.withObject("/address").put("state", "XX");

      // When
      final var response =
          restTemplate.exchange(uri, HttpMethod.POST, new HttpEntity<>(body), ERROR_RESPONSE);

      // Then
      assertBadRequest(response, "Invalid request body.", "state", "Invalid value XX.");
    }

    @Test
    @DisplayName("Should return 400 when the state is missing")
    void shouldReturnBadRequestWhenStateIsOmittedFromJson() {
      // Given
      final var uri = "/v1/users";
      ObjectNode body = objectMapper.valueToTree(individualRequest());
      body.withObject("/address").remove("state");

      // When
      final var response =
          restTemplate.exchange(uri, HttpMethod.POST, new HttpEntity<>(body), ERROR_RESPONSE);

      // Then
      assertBadRequest(response, "Invalid data.", "address.state", "State is required.");
    }

    @ParameterizedTest
    @CsvSource({
      "'', Malformed or unreadable JSON request body.",
      "'null', Malformed or unreadable JSON request body.",
      "'[]', Invalid JSON structure for the expected payload."
    })
    @DisplayName("Should return 400 without field errors for a missing or incompatible JSON body")
    void shouldRejectInvalidRootBody(String json, String expectedMessage) {
      // Given
      final var request = jsonRequest(json);

      // When
      final var response =
          restTemplate.exchange("/v1/users", HttpMethod.POST, request, ERROR_RESPONSE);

      // Then
      final var error = assertError(response, HttpStatus.BAD_REQUEST, expectedMessage);
      assertThat(error.fields()).isNull();
    }

    @Test
    @DisplayName("Should report the line and column of a JSON syntax error")
    void shouldRejectMalformedJson() {
      // Given
      final var request = jsonRequest("{\n  \"name\": }");

      // When
      final var response =
          restTemplate.exchange("/v1/users", HttpMethod.POST, request, ERROR_RESPONSE);

      // Then
      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      final var body = response.getBody();
      assertThat(body).isNotNull();
      assertThat(body.data()).isNull();
      assertThat(body.error()).isNotNull();
      assertThat(body.error().timestamp()).isNotNull();
      assertThat(body.error().message())
          .matches("JSON syntax error at line 2, column [1-9][0-9]*\\.");
      assertThat(body.error().fields()).isNull();
    }

    @ParameterizedTest
    @CsvSource({
      "'{\"contact\":[]}', contact",
      "'{\"address\":false}', address",
      "'{\"contact\":{\"email\":{}}}', email",
      "'{\"address\":{\"zipCode\":[]}}', zipCode"
    })
    @DisplayName("Should return 400 and identify the field with an incompatible JSON type")
    void shouldRejectUnexpectedFieldType(String json, String field) {
      // Given
      final var request = jsonRequest(json);

      // When
      final var response =
          restTemplate.exchange("/v1/users", HttpMethod.POST, request, ERROR_RESPONSE);

      // Then
      assertBadRequest(response, "Invalid request body.", field, "Missing or invalid value.");
    }

    private HttpEntity<String> jsonRequest(String json) {
      final var headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      return new HttpEntity<>(json, headers);
    }

    private void assertBadRequest(
        ResponseEntity<ApiResponse<Void>> response, String summary, String field, String message) {
      final var error = assertError(response, HttpStatus.BAD_REQUEST, summary);
      assertThat(error.fields()).containsExactly(new FieldError(field, message));
    }
  }
}
