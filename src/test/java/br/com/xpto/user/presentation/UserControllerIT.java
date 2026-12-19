package br.com.xpto.user.presentation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.handler.ExceptionResponse;
import br.com.xpto.handler.ValidationResponse;
import br.com.xpto.user.domain.State;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class UserControllerIT {

  @Autowired private TestRestTemplate restTemplate;

  @Autowired private ObjectMapper objectMapper;

  @Nested
  class GetUserById {

    @Test
    void shouldReturnUserWhenSearchingByValidId() throws JsonProcessingException {
      ResponseEntity<String> responseGet = restTemplate.getForEntity("/v1/users/1", String.class);
      assertEquals(HttpStatus.OK, responseGet.getStatusCode());

      UserResponse user = objectMapper.readValue(responseGet.getBody(), UserResponse.class);
      assertThat(user).isNotNull();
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
      ResponseEntity<UserResponse> response =
          restTemplate.getForEntity("/v1/users/{id}", UserResponse.class, id);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
      AddressResponse address = response.getBody().address();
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

      ExceptionResponse exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ExceptionResponse.class);
      assertThat(exceptionResponse.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
      assertThat(exceptionResponse.getMessage())
          .isEqualTo("User with ID %d was not found.".formatted(id));
    }

    @ParameterizedTest
    @CsvSource({
      "-1, User ID must be positive.",
      "0, User ID must be positive.",
      "1.5, User ID must be a valid integer.",
      "9223372036854775808, User ID must be a valid integer.",
      "'abc', User ID must be a valid integer.",
      "' ', User ID must be a valid integer."
    })
    void shouldReturnError400WhenSearchingByInvalidId(String id, String expectedMessage)
        throws JsonProcessingException {
      ResponseEntity<String> responseGet =
          restTemplate.getForEntity("/v1/users/%s".formatted(id), String.class);
      ExceptionResponse exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ExceptionResponse.class);

      assertThat(exceptionResponse.getTimestamp()).isNotNull();
      assertThat(responseGet.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      assertThat(exceptionResponse.getValidations())
          .containsExactly(new ValidationResponse("id", expectedMessage));
      assertThat(exceptionResponse.getMessage()).isEqualTo("Validation failed.");
      assertThat(exceptionResponse.getStatus()).isEqualTo(responseGet.getStatusCode());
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
      ResponseEntity<String> responseGet =
          restTemplate.getForEntity("/v1/users?cpf=%s".formatted(cpf), String.class);
      assertEquals(HttpStatus.OK, responseGet.getStatusCode());

      UserResponse user = objectMapper.readValue(responseGet.getBody(), UserResponse.class);
      assertThat(user).isNotNull();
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

      ExceptionResponse exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ExceptionResponse.class);
      assertThat(exceptionResponse).isInstanceOf(ExceptionResponse.class);
      assertThat(exceptionResponse.getMessage())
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
      ExceptionResponse exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ExceptionResponse.class);

      assertThat(exceptionResponse.getTimestamp()).isNotNull();
      assertThat(exceptionResponse).isInstanceOf(ExceptionResponse.class);
      assertThat(responseGet.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      assertThat(exceptionResponse.getValidations())
          .contains(new ValidationResponse("cpf", expectedMessage));
      assertThat(exceptionResponse.getMessage()).isEqualTo("Validation failed.");
      assertThat(exceptionResponse.getStatus()).isEqualTo(responseGet.getStatusCode());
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
      ResponseEntity<String> responseGet =
          restTemplate.getForEntity("/v1/users?cnpj=%s".formatted(cnpj), String.class);
      assertEquals(HttpStatus.OK, responseGet.getStatusCode());

      UserResponse user = objectMapper.readValue(responseGet.getBody(), UserResponse.class);
      assertThat(user).isNotNull();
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

      ExceptionResponse exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ExceptionResponse.class);
      assertThat(exceptionResponse).isInstanceOf(ExceptionResponse.class);
      assertThat(exceptionResponse.getMessage())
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
      ExceptionResponse exceptionResponse =
          objectMapper.readValue(responseGet.getBody(), ExceptionResponse.class);

      assertThat(exceptionResponse.getTimestamp()).isNotNull();
      assertThat(exceptionResponse).isInstanceOf(ExceptionResponse.class);
      assertThat(responseGet.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      assertThat(exceptionResponse.getValidations())
          .contains(new ValidationResponse("cnpj", expectedMessage));
      assertThat(exceptionResponse.getMessage()).isEqualTo("Validation failed.");
      assertThat(exceptionResponse.getStatus()).isEqualTo(responseGet.getStatusCode());
    }
  }
}
