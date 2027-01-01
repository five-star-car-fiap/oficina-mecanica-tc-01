package br.com.xpto.user.integration;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.shared.presentation.ApiResponse.ApiError;
import br.com.xpto.shared.presentation.ApiResponse.FieldError;
import br.com.xpto.user.domain.Role;
import br.com.xpto.user.domain.State;
import br.com.xpto.user.persistence.LoginUserDetailsJpaEmbeddable;
import br.com.xpto.user.persistence.UserJpaRepository;
import br.com.xpto.user.presentation.AddressRequest;
import br.com.xpto.user.presentation.ContactRequest;
import br.com.xpto.user.presentation.ContactResponse;
import br.com.xpto.user.presentation.CreateUserRequest;
import br.com.xpto.user.presentation.LoginRequest;
import br.com.xpto.user.presentation.UpdateUserRequest;
import br.com.xpto.user.presentation.UserResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class UserControllerIT {

  @Autowired private TestRestTemplate restTemplate;

  @Autowired private ObjectMapper objectMapper;

  @Autowired private UserJpaRepository repository;

  @Autowired private JdbcTemplate jdbcTemplate;

  @Autowired private PasswordEncoder passwordEncoder;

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

  private final ContactRequest contact = new ContactRequest("11987654321");

  private final LoginRequest login =
      new LoginRequest("natasha.romanoff@example.com", "Senha@123");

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
    return new CreateUserRequest(
        "Natasha Romanoff", "52998224725", null, contact, address, login);
  }

  @Test
  @DisplayName("Should return 200 and the user for an existing ID")
  void shouldReturnUserWhenSearchingByValidId() {
    // Given
    final var uri = "/v1/users/{id}";
    final var id = 1L;

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE, id);

    // Then
    final var user = assertSuccess(response, HttpStatus.OK);
    assertThat(user.id()).isEqualTo(1L);
    assertThat(user.contact().phone()).isEqualTo("11900000021");
    assertThat(user.createdAt()).isNotNull();
    assertThat(user.name()).isEqualTo("Steve Rogers");
    assertThat(user.email()).isEqualTo("steve.rogers@example.com");
    assertThat(user.address().zipCode()).isEqualTo("05417000");
    assertThat(user.address().state()).isEqualTo(State.SP);
  }

  @ParameterizedTest
  @CsvSource({
    "6, Vila D'Ávila, São Paulo, 12",
    "8, Centro, Ji-Paraná, 90",
    "10, Santo Antônio, Recife, 123456"
  })
  @DisplayName("Should preserve address fields when looking up a user by ID")
  void shouldPreserveAddressWhenSearchingById(
      long id, String neighborhood, String city, String number) {
    // Given
    final var uri = "/v1/users/{id}";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE, id);

    // Then
    final var user = assertSuccess(response, HttpStatus.OK);
    final var address = user.address();
    assertThat(address.neighborhood()).isEqualTo(neighborhood);
    assertThat(address.city()).isEqualTo(city);
    assertThat(address.number()).isEqualTo(number);
  }

  @Test
  @DisplayName("Should return 404 for an unknown user ID")
  void shouldReturnError404WhenSearchingByNonExistentId() {
    // Given
    final var id = 999L;
    final var uri = "/v1/users/{id}";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, ERROR_RESPONSE, id);

    // Then
    final var error =
        assertError(response, HttpStatus.NOT_FOUND, "User with ID %d was not found.".formatted(id));
    assertThat(error.fields()).isNull();
  }

  @Test
  @DisplayName("Should return 400 when a blank ID converts to null")
  void shouldReturnBadRequestWhenBlankIdConvertsToNull() {
    // Given
    final var uri = "/v1/users/{id}";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, JsonNode.class, " ");

    // Then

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
  @DisplayName("Should return 400 for an invalid user ID")
  void shouldReturnError400WhenSearchingByInvalidId(
      String id, String expectedSummary, String expectedMessage) {
    // Given
    final var uri = "/v1/users/{id}";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, ERROR_RESPONSE, id);

    // Then
    final var error = assertError(response, HttpStatus.BAD_REQUEST, expectedSummary);
    assertThat(error.fields()).containsExactly(new FieldError("id", expectedMessage));
  }

  @ParameterizedTest
  @CsvSource({
    "49628173022, Steve Rogers, 124, Apto 32",
    "49628173103, Bruce Banner, 203,",
    "49628173294, Wanda Maximoff, 17A,",
    "49628173375, Sam Wilson, S/N, Km 4",
    "49628173456, T'Challa Udaku, 8, Casa 2"
  })
  @DisplayName("Should return 200 and the individual for an existing CPF")
  void shouldReturnUserWhenSearchingByValidCpf(
      String cpf, String name, String number, String complement) {
    // Given
    final var uri = "/v1/users?cpf={cpf}";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE, cpf);

    // Then
    final var user = assertSuccess(response, HttpStatus.OK);
    assertThat(user.name()).isEqualTo(name);
    assertThat(user.cnpj()).isNull();
    assertThat(user.address().number()).isEqualTo(number);
    assertThat(user.address().complement()).isEqualTo(complement);
    assertThat(user.cpf()).isEqualTo(cpf);
  }

  @Test
  @DisplayName("Should return 404 for an unknown CPF")
  void shouldReturnError404WhenSearchingByNotExistCpf() {
    // Given
    final var cpf = "12345678909";
    final var uri = "/v1/users?cpf={cpf}";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, ERROR_RESPONSE, cpf);

    // Then
    final var error =
        assertError(
            response, HttpStatus.NOT_FOUND, "User with CPF %s was not found.".formatted(cpf));
    assertThat(error.fields()).isNull();
  }

  @ParameterizedTest(name = "{0} with and without punctuation")
  @CsvSource({"cpf, 49628173022, 496.281.730-22, 1", "cnpj, 64257031000105, 64.257.031/0001-05, 2"})
  @DisplayName("Should return 200 and the same user ID with and without document punctuation")
  void shouldReturnSameUserWhenSearchingWithAndWithoutDocumentPunctuation(
      String parameter, String unformattedDocument, String formattedDocument, long expectedId) {
    // Given
    final var uri = "/v1/users?" + parameter + "={document}";

    // When
    final var unformattedResponse =
        restTemplate.exchange(
            uri, HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE, unformattedDocument);
    final var formattedResponse =
        restTemplate.exchange(
            uri, HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE, formattedDocument);

    // Then
    final var unformattedUser = assertSuccess(unformattedResponse, HttpStatus.OK);
    assertThat(unformattedUser.id()).isEqualTo(expectedId);
    final var formattedUser = assertSuccess(formattedResponse, HttpStatus.OK);
    assertThat(formattedUser.id()).isEqualTo(unformattedUser.id());
  }

  @ParameterizedTest
  @CsvSource({
    "abc,Invalid CPF.",
    "123, Invalid CPF.",
    "12345678900, Invalid CPF.",
    "496.281.730-23, Invalid CPF.",
    "'', CPF is required.",
    "' ', CPF is required."
  })
  @DisplayName("Should return 400 for an invalid CPF")
  void shouldReturnError400WhenSearchingByInvalidCpf(String cpf, String expectedMessage) {
    // Given
    final var uri = "/v1/users?cpf={cpf}";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, ERROR_RESPONSE, cpf);

    // Then
    final var error = assertError(response, HttpStatus.BAD_REQUEST, "Invalid data.");
    assertThat(error.fields()).contains(new FieldError("cpf", expectedMessage));
  }

  @Test
  @DisplayName("Should return 400 when both CPF and CNPJ are supplied for lookup")
  void shouldRejectSimultaneousCpfAndCnpj() {
    // Given
    final var uri = "/v1/users?cpf=49628173022&cnpj=64257031000105";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, JsonNode.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
  }

  @ParameterizedTest
  @CsvSource({
    "64257031000105, Tony Stark Indústrias Ltda, 4132340022",
    "64257032000150, Clint Barton Treinamentos Ltda, 51900000024",
    "64257033000102, Thor Odinson Energia Ltda, 11900000026",
    "64257034000149, Scott Lang Tecnologia Ltda, 69900000028",
    "64257035000193, Carol Danvers Aviação Ltda, 81900000030"
  })
  @DisplayName("Should return 200 and the company for an existing CNPJ")
  void shouldReturnUserWhenSearchingByValidCnpj(String cnpj, String name, String phone) {
    // Given
    final var uri = "/v1/users?cnpj={cnpj}";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE, cnpj);

    // Then
    final var user = assertSuccess(response, HttpStatus.OK);
    assertThat(user.name()).isEqualTo(name);
    assertThat(user.cpf()).isNull();
    assertThat(user.contact()).isEqualTo(new ContactResponse(phone));
    assertThat(user.cnpj()).isEqualTo(cnpj);
  }

  @Test
  @DisplayName("Should return 404 for an unknown CNPJ")
  void shouldReturnError404WhenSearchingByNotExistCnpj() {
    // Given
    final var cnpj = "12345678000195";
    final var uri = "/v1/users?cnpj={cnpj}";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, ERROR_RESPONSE, cnpj);

    // Then
    final var error =
        assertError(
            response, HttpStatus.NOT_FOUND, "User with CNPJ %s was not found.".formatted(cnpj));
    assertThat(error.fields()).isNull();
  }

  @ParameterizedTest
  @CsvSource({
    "abc,Invalid CNPJ.",
    "123, Invalid CNPJ.",
    "12345678000199, Invalid CNPJ.",
    "64.257.031/0001-06, Invalid CNPJ.",
    "'', CNPJ is required.",
    "' ', CNPJ is required."
  })
  @DisplayName("Should return 400 for an invalid CNPJ")
  void shouldReturnError400WhenSearchingByInvalidCnpj(String cnpj, String expectedMessage) {
    // Given
    final var uri = "/v1/users?cnpj={cnpj}";

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, ERROR_RESPONSE, cnpj);

    // Then
    final var error = assertError(response, HttpStatus.BAD_REQUEST, "Invalid data.");
    assertThat(error.fields()).contains(new FieldError("cnpj", expectedMessage));
  }

  @Test
  @DisplayName("Should create an individual, return 201 and allow lookup by CPF")
  void shouldCreateIndividualAndFindItByCpf() {
    // Given
    final var uri = "/v1/users";
    final var individual = individualRequest();

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.POST, new HttpEntity<>(individual), SUCCESS_RESPONSE);
    final var lookup =
        restTemplate.exchange(
            "/v1/users?cpf={cpf}",
            HttpMethod.GET,
            HttpEntity.EMPTY,
            SUCCESS_RESPONSE,
            individual.cpf());

    // Then
    final var created = assertSuccess(response, HttpStatus.CREATED);
    assertThat(created.id()).isPositive();
    assertThat(created.createdAt()).isNotNull();
    assertThat(response.getHeaders().getLocation().getPath())
        .isEqualTo("/v1/users/" + created.id());
    assertThat(created.name()).isEqualTo(individual.name());
    assertThat(created.email()).isEqualTo(individual.login().email());
    assertThat(created.cpf()).isEqualTo(individual.cpf());
    assertThat(created.cnpj()).isNull();
    assertThat(created.contact().phone()).isEqualTo(individual.contact().phone());
    final var persisted = repository.findById(created.id()).orElseThrow();
    assertThat(persisted.isActive()).isTrue();
    assertThat(persisted.getRole()).isEqualTo(Role.CUSTOMER);
    final var found = assertSuccess(lookup, HttpStatus.OK);
    assertThat(created.updatedAt()).isNull();
    assertPersistedUser(found, created);
  }

  @Test
  @DisplayName("Should create a company, return 201 and allow lookup by CNPJ")
  void shouldCreateCompanyAndFindItByCnpj() {
    // Given
    final var uri = "/v1/users";
    final var company =
        new CreateUserRequest(
            "Pepper Potts Tecnologia Ltda",
            null,
            "64257036000138",
            new ContactRequest("11987654322"),
            address,
            new LoginRequest("pepper.potts@example.com", "Senha@123"));

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.POST, new HttpEntity<>(company), SUCCESS_RESPONSE);
    final var lookup =
        restTemplate.exchange(
            "/v1/users?cnpj={cnpj}",
            HttpMethod.GET,
            HttpEntity.EMPTY,
            SUCCESS_RESPONSE,
            company.cnpj());

    // Then
    final var created = assertSuccess(response, HttpStatus.CREATED);
    assertThat(created.id()).isPositive();
    assertThat(created.createdAt()).isNotNull();
    assertThat(response.getHeaders().getLocation().getPath())
        .isEqualTo("/v1/users/" + created.id());
    assertThat(created.name()).isEqualTo(company.name());
    assertThat(created.email()).isEqualTo(company.login().email());
    assertThat(created.cpf()).isNull();
    assertThat(created.cnpj()).isEqualTo(company.cnpj());
    assertThat(created.contact().phone()).isEqualTo(company.contact().phone());
    final var found = assertSuccess(lookup, HttpStatus.OK);
    assertThat(created.updatedAt()).isNull();
    assertPersistedUser(found, created);
  }

  @ParameterizedTest(name = "Duplicate {0} returns HTTP 409")
  @CsvSource({
    "cpf, 49628173022, , 11987654323, vision@example.com",
    "cnpj, , 64257031000105, 11987654323, vision@example.com",
    "phone, 49628173537, , 11900000021, vision@example.com",
    "email, 49628173537, , 11987654323, steve.rogers@example.com"
  })
  @DisplayName("Should return 409 when a unique user field is already in use")
  void shouldRejectDuplicateRegistration(
      String field, String cpf, String cnpj, String phone, String email) {
    // Given
    final var uri = "/v1/users";
    final var request =
        new CreateUserRequest(
            "Vision Westview",
            cpf,
            cnpj,
            new ContactRequest(phone),
            address,
            new LoginRequest(email, "Senha@123"));

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.POST, new HttpEntity<>(request), ERROR_RESPONSE);

    // Then
    assertError(response, HttpStatus.CONFLICT, "A unique value is already in use.");
  }

  @ParameterizedTest(name = "{0} {1}")
  @CsvSource({"POST, /v1/users", "PUT, /v1/users/1"})
  @DisplayName("Should return 400 with all validation errors including repeated fields")
  void shouldReturnAllValidationsIncludingRepeatedFields(String method, String uri) {
    // Given
    ObjectNode body = objectMapper.valueToTree(individualRequest());
    body.remove("cpf");
    body.withObject("/contact").put("phone", "");
    body.withObject("/login").put("email", "invalid").put("password", "Senha123");
    body.withObject("/address").put("zipCode", "123");

    // When
    final var response =
        restTemplate.exchange(
            uri, HttpMethod.valueOf(method), new HttpEntity<>(body), ERROR_RESPONSE);

    // Then
    final var error = assertError(response, HttpStatus.BAD_REQUEST, "Invalid data.");
    final var expected =
        new ArrayList<>(
            List.of(
                new FieldError(
                    "documentValid", "Either CPF or CNPJ must be provided, but not both."),
                new FieldError("contact.phone", "Phone is required."),
                new FieldError("contact.phone", "Invalid phone."),
                new FieldError("address.zipCode", "Invalid zip code.")));
    if (method.equals("POST")) {
      expected.add(new FieldError("login.email", "Invalid email."));
      expected.add(
          new FieldError(
              "login.password",
              "Password must contain at least one letter, one number and one special character."));
    }
    assertThat(error.fields()).containsExactlyInAnyOrderElementsOf(expected);
  }

  @ParameterizedTest(name = "{0} {1}")
  @CsvSource({"POST, /v1/users", "PUT, /v1/users/1"})
  @DisplayName("Should return 400 with both CPF and CNPJ")
  void shouldRejectWithBothDocuments(String method, String uri) {
    // Given
    ObjectNode body = objectMapper.valueToTree(individualRequest());
    body.put("cnpj", "64257036000138");

    // When
    final var response =
        restTemplate.exchange(
            uri, HttpMethod.valueOf(method), new HttpEntity<>(body), ERROR_RESPONSE);

    // Then
    assertBadRequest(
        response,
        "Invalid data.",
        "documentValid",
        "Either CPF or CNPJ must be provided, but not both.");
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
    "'{\"login\":{\"email\":{}}}', email",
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

  @ParameterizedTest
  @CsvSource({"/v1/users, 20", "/v1/users?size=3, 3", "/v1/users?size=100, 100"})
  @DisplayName("Should use the default or requested page size")
  void shouldListUsersWithPageSize(String uri, int expectedSize) {
    final var response = restTemplate.getForEntity(uri, JsonNode.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    final var page = response.getBody().required("data");
    assertThat(page.required("size").asInt()).isEqualTo(expectedSize);
    assertThat(page.required("content").size()).isLessThanOrEqualTo(expectedSize);
  }

  @ParameterizedTest
  @CsvSource(delimiter = '|', value = {
    "size=101 | size | Page size must not exceed 100 items.",
    "sort=cpf | sort | Invalid sort field 'cpf'. Allowed fields are: name, id.",
    "sort=name,asc&sort=createdAt,desc | sort | Invalid sort field 'createdAt'. Allowed fields are: name, id."
  })
  @DisplayName("Should reject oversized pages and unsupported sort fields")
  void shouldRejectInvalidPagination(String query, String field, String message) {
    // Given
    final var uri = "/v1/users?" + query;

    // When
    final var response = restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, ERROR_RESPONSE);

    // Then
    assertBadRequest(response, "Invalid data.", field, message);
  }

  @Test
  @DisplayName("Should report oversized pages and all invalid sort fields together")
  void shouldReportAllPaginationErrors() {
    // Given
    final var uri = "/v1/users?size=101&sort=cpf,asc&sort=email,desc";

    // When
    final var response = restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, ERROR_RESPONSE);

    // Then
    final var error = assertError(response, HttpStatus.BAD_REQUEST, "Invalid data.");
    assertThat(error.fields())
        .containsExactlyInAnyOrder(
            new FieldError("size", "Page size must not exceed 100 items."),
            new FieldError("sort", "Invalid sort field 'cpf'. Allowed fields are: name, id."),
            new FieldError("sort", "Invalid sort field 'email'. Allowed fields are: name, id."));
  }

  @ParameterizedTest
  @CsvSource({"name", "id"})
  @DisplayName("Should honor descending order by name or id")
  void shouldSortUsers(String field) {
    final var response =
        restTemplate.getForEntity("/v1/users?size=2&sort=" + field + ",desc", JsonNode.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    final var users = response.getBody().required("data").required("content");
    assertThat(users.size()).isEqualTo(2);
    if (field.equals("id")) {
      assertThat(users.get(0).required(field).asLong())
          .isGreaterThan(users.get(1).required(field).asLong());
    } else {
      assertThat(users.get(0).required(field).asText())
          .isGreaterThanOrEqualTo(users.get(1).required(field).asText());
    }
  }

  @ParameterizedTest
  @CsvSource({
    "83746210950, , 11990001111, 11990001112",
    ", 83746210000150, 11990001113, 11990001114"
  })
  @DisplayName("Should persist changes to name, contact and address, keep the login and return 200")
  void shouldUpdateUser(String cpf, String cnpj, String phone, String newPhone) {
    // Given
    final var original =
        new CreateUserRequest(
            "Original User",
            cpf,
            cnpj,
            new ContactRequest(phone),
            address,
            new LoginRequest(phone + "@example.com", "Senha@123"));
    final var created =
        assertSuccess(
            restTemplate.exchange(
                "/v1/users", HttpMethod.POST, new HttpEntity<>(original), SUCCESS_RESPONSE),
            HttpStatus.CREATED);
    final var uri = "/v1/users/" + created.id();
    final var newContact = new ContactRequest(newPhone);
    final var newAddress =
        new AddressRequest("Rua Nova", "42", null, "01001000", "Centro", "São Paulo", State.SP);
    final var request = new UpdateUserRequest("Updated User", cpf, cnpj, newContact, newAddress);

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.PUT, new HttpEntity<>(request), SUCCESS_RESPONSE);

    // Then
    final var updated = assertSuccess(response, HttpStatus.OK);
    assertThat(updated.id()).isEqualTo(created.id());
    assertThat(updated.createdAt()).isEqualTo(databaseTimestamp(created.createdAt()));
    assertThat(updated.updatedAt()).isNotNull().isAfterOrEqualTo(updated.createdAt());
    assertThat(updated.cpf()).isEqualTo(cpf);
    assertThat(updated.cnpj()).isEqualTo(cnpj);
    assertThat(updated.name()).isEqualTo(request.name());
    assertThat(updated.email()).isEqualTo(original.login().email());
    assertThat(updated.contact()).usingRecursiveComparison().isEqualTo(newContact);
    assertThat(updated.address()).usingRecursiveComparison().isEqualTo(newAddress);
    assertPersistedUser(fetchUser(uri), updated);
    final var persistedLogin =
        repository.findById(created.id()).orElseThrow().getLoginUserDetails();
    assertPersistedLogin(persistedLogin, original.login());
  }

  @ParameterizedTest
  @CsvSource({"cpf=49628173022, , 64257036000138", "cnpj=64257031000105, 52998224725, "})
  @DisplayName("Should return 422 and leave the user unchanged when the person type changes")
  void shouldRejectPersonTypeChange(String query, String cpf, String cnpj) {
    // Given
    final var existing = fetchUser("/v1/users?" + query);
    final var uri = "/v1/users/" + existing.id();
    final var request = new UpdateUserRequest("Updated User", cpf, cnpj, contact, address);

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.PUT, new HttpEntity<>(request), ERROR_RESPONSE);

    // Then
    assertError(response, HttpStatus.UNPROCESSABLE_ENTITY, "Person type cannot be changed.");
    assertThat(fetchUser(uri)).isEqualTo(existing);
  }

  @Test
  @DisplayName("Should return 409 when another user owns the phone")
  void shouldRejectDuplicateContactOnUpdate() {
    // Given
    final var existing = fetchUser("/v1/users?cpf=49628173103");
    final var uri = "/v1/users/" + existing.id();
    final var request =
        new UpdateUserRequest(
            "Updated User", existing.cpf(), null, new ContactRequest("11900000021"), address);

    // When
    final var response =
        restTemplate.exchange(uri, HttpMethod.PUT, new HttpEntity<>(request), ERROR_RESPONSE);

    // Then
    assertError(response, HttpStatus.CONFLICT, "A unique value is already in use.");
    assertThat(fetchUser(uri)).isEqualTo(existing);
  }

  @Test
  @DisplayName("Should return 404 when updating a missing user")
  void shouldRejectUpdateForMissingUser() {
    // Given
    final var uri = "/v1/users/999999";

    // When
    final var response =
        restTemplate.exchange(
            uri, HttpMethod.PUT, new HttpEntity<>(individualRequest()), ERROR_RESPONSE);

    // Then
    assertError(response, HttpStatus.NOT_FOUND, "User with ID 999999 was not found.");
  }

  @ParameterizedTest(name = "{0} {1}")
  @CsvSource({"POST, /v1/users", "PUT, /v1/users/1"})
  @DisplayName("Should return 400 without a document")
  void shouldRejectWithoutDocument(String method, String uri) {
    // Given
    final var request = new CreateUserRequest("Updated User", null, null, contact, address, login);

    // When
    final var response =
        restTemplate.exchange(
            uri, HttpMethod.valueOf(method), new HttpEntity<>(request), ERROR_RESPONSE);

    // Then
    assertBadRequest(
        response,
        "Invalid data.",
        "documentValid",
        "Either CPF or CNPJ must be provided, but not both.");
  }

  @Test
  @DisplayName("Should return 400 when the login is missing on creation")
  void shouldRejectCreationWithoutLogin() {
    // Given
    ObjectNode body = objectMapper.valueToTree(individualRequest());
    body.remove("login");

    // When
    final var response =
        restTemplate.exchange(
            "/v1/users", HttpMethod.POST, new HttpEntity<>(body), ERROR_RESPONSE);

    // Then
    assertBadRequest(response, "Invalid data.", "login", "Login is required.");
  }

  @ParameterizedTest(name = "{0} characters")
  @CsvSource({
    "7, Password must have at least 8 characters.",
    "73, Password must not exceed 72 characters."
  })
  @DisplayName("Should return 400 when the password length is out of bounds")
  void shouldRejectPasswordLengthOutOfBounds(int length, String message) {
    // Given
    ObjectNode body = objectMapper.valueToTree(individualRequest());
    body.withObject("/login").put("password", "Ab@1" + "a".repeat(length - 4));

    // When
    final var response =
        restTemplate.exchange(
            "/v1/users", HttpMethod.POST, new HttpEntity<>(body), ERROR_RESPONSE);

    // Then
    assertBadRequest(response, "Invalid data.", "login.password", message);
  }

  @Test
  @DisplayName("Should return 400 when an accented password exceeds 72 bytes")
  void shouldRejectPasswordAboveByteLimit() {
    // Given
    ObjectNode body = objectMapper.valueToTree(individualRequest());
    body.withObject("/login").put("password", "Ab@1" + "ç".repeat(68));

    // When
    final var response =
        restTemplate.exchange(
            "/v1/users", HttpMethod.POST, new HttpEntity<>(body), ERROR_RESPONSE);

    // Then
    assertBadRequest(
        response,
        "Invalid data.",
        "login.passwordWithinByteLimit",
        "Password is too long. Use fewer accented or special characters.");
  }

  @Test
  @DisplayName("Should ignore role and active sent on creation and accept the longest password")
  void shouldIgnoreRoleAndActiveOnCreation() {
    // Given
    final var password = "Ab@1" + "a".repeat(68);
    final var request =
        new CreateUserRequest(
            "Peter Parker",
            "73190528497",
            null,
            new ContactRequest("11990002221"),
            address,
            new LoginRequest("peter.parker@example.com", password));
    ObjectNode body = objectMapper.valueToTree(request);
    body.put("role", "ADMIN").put("active", false);

    // When
    final var response =
        restTemplate.exchange(
            "/v1/users", HttpMethod.POST, new HttpEntity<>(body), SUCCESS_RESPONSE);

    // Then
    final var created = assertSuccess(response, HttpStatus.CREATED);
    final var persisted = repository.findById(created.id()).orElseThrow();
    assertThat(persisted.getRole()).isEqualTo(Role.CUSTOMER);
    assertThat(persisted.isActive()).isTrue();
    assertPersistedLogin(persisted.getLoginUserDetails(), request.login());
  }

  @Test
  @DisplayName("Should keep role, active and login when they are sent on update")
  void shouldKeepRoleActiveAndLoginOnUpdate() {
    // Given
    final var original =
        new CreateUserRequest(
            "Stephen Strange",
            "73190536597",
            null,
            new ContactRequest("11990002222"),
            address,
            new LoginRequest("stephen.strange@example.com", "Senha@123"));
    final var created =
        assertSuccess(
            restTemplate.exchange(
                "/v1/users", HttpMethod.POST, new HttpEntity<>(original), SUCCESS_RESPONSE),
            HttpStatus.CREATED);
    jdbcTemplate.update(
        "UPDATE `user` SET active = FALSE, role = 'ADMIN' WHERE id = ?", created.id());
    ObjectNode body = objectMapper.valueToTree(original);
    body.put("name", "Updated User").put("role", "CUSTOMER").put("active", true);
    body.withObject("/login").put("email", "other@example.com").put("password", "Outra@456");

    // When
    final var response =
        restTemplate.exchange(
            "/v1/users/" + created.id(), HttpMethod.PUT, new HttpEntity<>(body), SUCCESS_RESPONSE);

    // Then
    assertThat(assertSuccess(response, HttpStatus.OK).name()).isEqualTo("Updated User");
    final var persisted = repository.findById(created.id()).orElseThrow();
    assertThat(persisted.getRole()).isEqualTo(Role.ADMIN);
    assertThat(persisted.isActive()).isFalse();
    assertPersistedLogin(persisted.getLoginUserDetails(), original.login());
  }

  private void assertPersistedLogin(LoginUserDetailsJpaEmbeddable persisted, LoginRequest sent) {
    assertThat(persisted.getEmail()).isEqualTo(sent.email());
    assertThat(persisted.getPassword()).isNotEqualTo(sent.password());
    assertThat(passwordEncoder.matches(sent.password(), persisted.getPassword())).isTrue();
  }

  private static LocalDateTime databaseTimestamp(LocalDateTime timestamp) {
    if (timestamp == null) {
      return null;
    }
    // TIMESTAMP rounds the nanoseconds returned by the JPA callbacks to microseconds.
    return timestamp.plusNanos(500).truncatedTo(ChronoUnit.MICROS);
  }

  private static void assertPersistedUser(UserResponse found, UserResponse saved) {
    assertThat(found)
        .usingRecursiveComparison()
        .ignoringFields("createdAt", "updatedAt")
        .isEqualTo(saved);
    assertThat(found.createdAt()).isEqualTo(databaseTimestamp(saved.createdAt()));
    assertThat(found.updatedAt()).isEqualTo(databaseTimestamp(saved.updatedAt()));
  }

  private UserResponse fetchUser(String uri) {
    return assertSuccess(
        restTemplate.exchange(uri, HttpMethod.GET, HttpEntity.EMPTY, SUCCESS_RESPONSE),
        HttpStatus.OK);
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
