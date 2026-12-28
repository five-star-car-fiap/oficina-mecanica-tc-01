
package br.com.xpto.vehicle.integration;

import br.com.xpto.vehicle.persistence.VehicleJpaRepository;
import br.com.xpto.vehicle.presentation.request.CreateVehicleRequest;
import br.com.xpto.vehicle.presentation.request.UpdateVehicleRequest;
import br.com.xpto.vehicle.presentation.response.VehicleResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class VehicleControllerIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private VehicleJpaRepository vehicleJpaRepository;

    @BeforeEach
    void prepareData() {
        vehicleJpaRepository.deleteAll();
    }

    private VehicleResponse extractVehicle(ResponseEntity<String> response)
            throws JsonProcessingException {

        JsonNode json = objectMapper.readTree(response.getBody());

        return objectMapper.treeToValue(
                json.get("data"),
                VehicleResponse.class
        );
    }

    @Test
    void shouldCreateVehicleSuccessfully() {
        CreateVehicleRequest request =
                new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/v1/vehicles",
                request,
                String.class
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void shouldReturnBadRequestWhenCreatingVehicleWithInvalidData() {
        CreateVehicleRequest request =
                new CreateVehicleRequest("111", "Ford KA", "Branco", 2000);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/v1/vehicles",
                request,
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void shouldReturnConflictWhenCreatingVehicleWithDuplicatedPlate() {
        CreateVehicleRequest requestOne =
                new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        CreateVehicleRequest requestTwo =
                new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        ResponseEntity<String> responseOne = restTemplate.postForEntity(
                "/v1/vehicles",
                requestOne,
                String.class
        );

        ResponseEntity<String> responseTwo = restTemplate.postForEntity(
                "/v1/vehicles",
                requestTwo,
                String.class
        );

        assertEquals(HttpStatus.CREATED, responseOne.getStatusCode());
        assertEquals(HttpStatus.CONFLICT, responseTwo.getStatusCode());
    }

    @Test
    void shouldFindVehicleByIdSuccessfully() throws JsonProcessingException {
        CreateVehicleRequest request =
                new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/v1/vehicles",
                request,
                String.class
        );

        VehicleResponse vehicle = extractVehicle(response);

        ResponseEntity<String> result = restTemplate.getForEntity(
                "/v1/vehicles/{id}",
                String.class,
                vehicle.id()
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    void shouldReturnNotFoundWhenVehicleDoesNotExist() {
        Long id = 1L;

        ResponseEntity<String> response = restTemplate.getForEntity(
                "/v1/vehicles/{id}",
                String.class,
                id
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void shouldFindAllVehiclesSuccessfully() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/v1/vehicles",
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void shouldUpdateVehicleSuccessfully() throws JsonProcessingException {
        CreateVehicleRequest requestCreate =
                new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        UpdateVehicleRequest requestUpdate =
                new UpdateVehicleRequest("ABC1234", "Ford KA", "Preto", 2000);

        ResponseEntity<String> responseCreate = restTemplate.postForEntity(
                "/v1/vehicles",
                requestCreate,
                String.class
        );

        VehicleResponse vehicle = extractVehicle(responseCreate);

        ResponseEntity<String> responseUpdate = restTemplate.exchange(
                "/v1/vehicles/{id}",
                HttpMethod.PUT,
                new HttpEntity<>(requestUpdate),
                String.class,
                vehicle.id()
        );

        assertEquals(HttpStatus.CREATED, responseCreate.getStatusCode());
        assertEquals(HttpStatus.OK, responseUpdate.getStatusCode());
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingVehicleWithInvalidData()
            throws JsonProcessingException {

        CreateVehicleRequest requestCreate =
                new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        UpdateVehicleRequest requestUpdate =
                new UpdateVehicleRequest("123", "Ford KA", "Branco", 2000);

        ResponseEntity<String> responseCreate = restTemplate.postForEntity(
                "/v1/vehicles",
                requestCreate,
                String.class
        );

        VehicleResponse vehicle = extractVehicle(responseCreate);

        ResponseEntity<String> responseUpdate = restTemplate.exchange(
                "/v1/vehicles/{id}",
                HttpMethod.PUT,
                new HttpEntity<>(requestUpdate),
                String.class,
                vehicle.id()
        );

        assertEquals(HttpStatus.CREATED, responseCreate.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, responseUpdate.getStatusCode());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingVehicleDoesNotExist() {
        UpdateVehicleRequest request =
                new UpdateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        ResponseEntity<String> response = restTemplate.exchange(
                "/v1/vehicles/{id}",
                HttpMethod.PUT,
                new HttpEntity<>(request),
                String.class,
                1L
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void shouldDeleteVehicleSuccessfully() throws JsonProcessingException {
        CreateVehicleRequest request =
                new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/v1/vehicles",
                request,
                String.class
        );

        VehicleResponse vehicle = extractVehicle(response);

        ResponseEntity<String> deleteResponse = restTemplate.exchange(
                "/v1/vehicles/{id}",
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                String.class,
                vehicle.id()
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingVehicleDoesNotExist() {
        ResponseEntity<String> response = restTemplate.exchange(
                "/v1/vehicles/{id}",
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                String.class,
                1L
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void shouldFindVehicleByPlateSuccessfully() throws JsonProcessingException {
        CreateVehicleRequest request =
                new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/v1/vehicles",
                request,
                String.class
        );

        VehicleResponse vehicle = extractVehicle(response);

        ResponseEntity<String> result = restTemplate.getForEntity(
                "/v1/vehicles/plate/{plate}",
                String.class,
                vehicle.plate()
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    void shouldReturnNotFoundWhenVehicleDoesNotExistPlate() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/v1/vehicles/plate/{plate}",
                String.class,
                "ABC1234"
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}