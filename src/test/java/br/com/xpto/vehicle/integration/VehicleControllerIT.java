package br.com.xpto.vehicle.integration;

import br.com.xpto.vehicle.application.VehicleService;
import br.com.xpto.vehicle.domain.Vehicle;
import br.com.xpto.vehicle.persistence.VehicleJpaRepository;
import br.com.xpto.vehicle.presentation.mapper.VehicleMapper;
import br.com.xpto.vehicle.presentation.request.CreateVehicleRequest;
import br.com.xpto.vehicle.presentation.request.UpdateVehicleRequest;
import br.com.xpto.vehicle.presentation.response.VehicleResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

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
    @Autowired
    private VehicleService vehicleService;

    @BeforeEach
    void prepareData(){
        vehicleJpaRepository.deleteAll();
    }

    @Test
    void shouldCreateVehicleSuccessfully(){
        //arrange
        CreateVehicleRequest request = new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        //act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/v1/vehicles",
                request,
                String.class
        );

        //assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void shouldReturnBadRequestWhenCreatingVehicleWithInvalidData(){
        //arrange
        CreateVehicleRequest request = new CreateVehicleRequest("111", "Ford KA", "Branco", 2000);

        //act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/v1/vehicles",
                request,
                String.class
        );

        //assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void shouldReturnConflictWhenCreatingVehicleWithDuplicatedPlate(){
        //arrange
        CreateVehicleRequest requestOne = new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        CreateVehicleRequest requestTwo = new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        //act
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

        //assert
        assertEquals(HttpStatus.CREATED, responseOne.getStatusCode());
        assertEquals(HttpStatus.CONFLICT, responseTwo.getStatusCode());
    }

    @Test
    void shouldFindVehicleByIdSuccessfully () throws JsonProcessingException {
        //arrange
        CreateVehicleRequest request = new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        //act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/v1/vehicles",
                request,
                String.class
        );

        VehicleResponse vehicle = objectMapper.readValue(
                response.getBody(),
                VehicleResponse.class
        );

        Long id = vehicle.id();

        ResponseEntity<String> result = restTemplate.getForEntity(
                "/v1/vehicles/{id}",
                String.class,
                id
        );

        //assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    void shouldReturnNotFoundWhenVehicleDoesNotExist(){
        //arrange
        Long id = 1L;

        //act
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/v1/vehicles/{id}",
                String.class,
                id
        );

        //assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void shouldFindAllVehiclesSuccessfully(){
        //act
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/v1/vehicles",
                String.class
        );

        //assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void shouldUpdateVehicleSuccessfully() throws JsonProcessingException{
        //arrange
        CreateVehicleRequest requestCreate = new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        UpdateVehicleRequest requestUpdate = new UpdateVehicleRequest("ABC1234", "Ford KA", "Preto", 2000);

        //act
        ResponseEntity<String> responseCreate = restTemplate.postForEntity(
                "/v1/vehicles",
                requestCreate,
                String.class
        );

        VehicleResponse vehicle = objectMapper.readValue(
                responseCreate.getBody(),
                VehicleResponse.class
        );

        Long id = vehicle.id();

        ResponseEntity<String> responseUpdate = restTemplate.exchange(
                "/v1/vehicles/{id}",
                HttpMethod.PUT,
                new HttpEntity<>(requestUpdate),
                String.class,
                id
        );

        //assert
        assertEquals(HttpStatus.CREATED, responseCreate.getStatusCode());
        assertEquals(HttpStatus.OK, responseUpdate.getStatusCode());
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingVehicleWithInvalidData() throws JsonProcessingException {
        //arrange
        CreateVehicleRequest requestCreate = new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        UpdateVehicleRequest requestUpdate = new UpdateVehicleRequest("123", "Ford KA", "Branco", 2000);

        //act
        ResponseEntity<String> responseCreate = restTemplate.postForEntity(
                "/v1/vehicles",
                requestCreate,
                String.class
        );

        VehicleResponse vehicle = objectMapper.readValue(
                responseCreate.getBody(),
                VehicleResponse.class
        );

        Long id = vehicle.id();

        ResponseEntity<String> responseUpdate = restTemplate.exchange(
                "/v1/vehicles/{id}",
                HttpMethod.PUT,
                new HttpEntity<>(requestUpdate),
                String.class,
                id
        );

        //assert
        assertEquals(HttpStatus.CREATED, responseCreate.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, responseUpdate.getStatusCode());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingVehicleDoesNotExist(){
        //arrange
        UpdateVehicleRequest request = new UpdateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        Long id = 1L;

        //act
        ResponseEntity<String> response = restTemplate.exchange(
                "/v1/vehicles/{id}",
                HttpMethod.PUT,
                new HttpEntity<>(request),
                String.class,
                id
        );

        //assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void shouldDeleteVehicleSuccessfully() throws JsonProcessingException{
        //arrange
        CreateVehicleRequest request = new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        //act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/v1/vehicles",
                request,
                String.class
        );

        VehicleResponse vehicle = objectMapper.readValue(
                response.getBody(),
                VehicleResponse.class
        );

        Long id = vehicle.id();

        ResponseEntity<String> deleteResponse = restTemplate.exchange(
                "/v1/vehicles/{id}",
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                String.class,
                id
        );
        //assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingVehicleDoesNotExist(){
        //arrange
        Long id = 1L;

        ResponseEntity<String> deleteResponse = restTemplate.exchange(
                "/v1/vehicles/{id}",
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                String.class,
                id
        );
        //assert
        assertEquals(HttpStatus.NOT_FOUND, deleteResponse.getStatusCode());
    }

    @Test
    void shouldFindVehicleByPlateSuccessfully () throws JsonProcessingException {
        //arrange
        CreateVehicleRequest request = new CreateVehicleRequest("ABC1234", "Ford KA", "Branco", 2000);

        //act
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/v1/vehicles",
                request,
                String.class
        );

        VehicleResponse vehicle = objectMapper.readValue(
                response.getBody(),
                VehicleResponse.class
        );

        String plate = vehicle.plate();

        ResponseEntity<String> result = restTemplate.getForEntity(
                "/v1/vehicles/plate/{plate}",
                String.class,
                plate
        );

        //assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    void shouldReturnNotFoundWhenVehicleDoesNotExistPlate(){
        //arrange
        String plate = "ABC1234";

        //act
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/v1/vehicles/plate/{plate}",
                String.class,
                plate
        );

        //assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}