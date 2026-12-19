package br.com.xpto.user.presentation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.handler.ExceptionResponse;
import br.com.xpto.handler.ValidationResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnUserWhenSearchingByValidId() throws JsonProcessingException {
        ResponseEntity<String> responseGet = restTemplate.getForEntity("/v1/users/1", String.class);
        assertEquals(HttpStatus.OK, responseGet.getStatusCode());

        UserResponse user = objectMapper.readValue(responseGet.getBody(), UserResponse.class);
        assertThat(user).isNotNull();
        assertThat(user.id()).isEqualTo(1L);
        assertThat(user.contact().phone()).isEqualTo("11900000021");
        assertThat(user.address().zipCode()).isEqualTo("05417000");
        assertThat(user.createdAt()).isNotNull();
    }

    @Test
    void shouldReturnError404WhenSearchingByNonExistentId() throws JsonProcessingException {
        Long id = 21L;
        ResponseEntity<String> responseGet = restTemplate.getForEntity("/v1/users/%d".formatted(id), String.class);
        assertEquals(HttpStatus.NOT_FOUND, responseGet.getStatusCode());

        ExceptionResponse exceptionResponse = objectMapper.readValue(responseGet.getBody(), ExceptionResponse.class);
        assertThat(exceptionResponse).isInstanceOf(ExceptionResponse.class);
        assertThat(exceptionResponse.getMessage()).isEqualTo("User with ID %d was not found.".formatted(id));
    }

    @ParameterizedTest
    @CsvSource({
            "-1, User ID must be positive.",
            "0, User ID must be positive.",
            "'abc', User ID must be a valid integer.",
            "' ', User ID must be a valid integer."
    })
    void shouldReturnError400WhenSearchingByInvalidId(String id,  String expectedMessage) throws JsonProcessingException {
        ResponseEntity<String> responseGet = restTemplate.getForEntity("/v1/users/%s".formatted(id), String.class);
        assertEquals(HttpStatus.BAD_REQUEST, responseGet.getStatusCode());

        ExceptionResponse exceptionResponse = objectMapper.readValue(responseGet.getBody(), ExceptionResponse.class);
        assertThat(exceptionResponse).isInstanceOf(ExceptionResponse.class);
        assertThat(exceptionResponse.getMessage()).isEqualTo("Validation failed.");
        assertThat(exceptionResponse.getValidations())
                .containsExactly(new ValidationResponse("id", expectedMessage));
    }
}
