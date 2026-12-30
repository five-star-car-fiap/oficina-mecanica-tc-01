package br.com.xpto.vehicle.unit.application;

import br.com.xpto.shared.exception.DuplicatedResourceException;
import br.com.xpto.shared.exception.ResourceNotFoundException;
import br.com.xpto.vehicle.application.VehicleService;
import br.com.xpto.vehicle.application.command.CreateVehicleCommand;
import br.com.xpto.vehicle.application.command.UpdateVehicleCommand;
import br.com.xpto.vehicle.domain.Vehicle;
import br.com.xpto.vehicle.persistence.VehicleJpaEntity;
import br.com.xpto.vehicle.persistence.VehicleJpaRepository;
import br.com.xpto.vehicle.persistence.VehiclePersistenceMapper;
import br.com.xpto.vehicle.presentation.request.UpdateVehicleRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class VehicleServiceTest {
    @Mock
    private VehicleJpaRepository vehicleJpaRepository;
    @InjectMocks
    private VehicleService vehicleService;

    @Test
    void shouldCreateVehicleSuccessfully(){
        //arrange
        CreateVehicleCommand command = new CreateVehicleCommand("ABC1234", "Ford KA", "Branco", 2000);

        VehicleJpaEntity savedVehicle = new VehicleJpaEntity(
                1L, "ABC1234", "Ford KA", "Branco", 2000, null, null
        );

        when(vehicleJpaRepository.existsByPlate(command.plate())).thenReturn(false);

        when(vehicleJpaRepository.save(any(VehicleJpaEntity.class))).thenReturn(savedVehicle);

        //act
        Vehicle result = vehicleService.createVehicle(command);

        //assert
        assertEquals(1L, result.getId());
        assertEquals("ABC1234", result.getPlate());
        assertEquals("Ford KA", result.getModel());
        assertEquals("Branco", result.getColor());
        assertEquals(2000, result.getManufacturingYear());

        verify(vehicleJpaRepository).existsByPlate("ABC1234");
        verify(vehicleJpaRepository).save(any(VehicleJpaEntity.class));

    }

    @Test
    void shouldThrowExceptionWhenPlateAlreadyExists(){
        //arrange
        CreateVehicleCommand command = new CreateVehicleCommand("ABC1234", "Ford KA", "Branco", 2000);

        when(vehicleJpaRepository.existsByPlate("ABC1234")).thenReturn(true);

        //act
        DuplicatedResourceException duplicatedResourceException = assertThrows(DuplicatedResourceException.class, () -> {
                vehicleService.createVehicle(command);
        });

        //assert
        assertEquals("Unable to register vehicle with the provided data.", duplicatedResourceException.getMessage());

    }

    @Test
    void shouldFindVehicleByIdSuccessfully(){

        //arrange
        VehicleJpaEntity vehicleJpaEntity = new VehicleJpaEntity(
                1L, "ABC1234", "Ford KA", "Branco", 2000, null, null);

        when(vehicleJpaRepository.findById(1L)).thenReturn(Optional.of(vehicleJpaEntity));

        //act
        Vehicle vehicle = vehicleService.findVehicleById(1L);

        //assert
        assertEquals(vehicleJpaEntity.getId(), vehicle.getId());
        assertEquals(vehicleJpaEntity.getPlate(), vehicle.getPlate());
        assertEquals(vehicleJpaEntity.getModel(), vehicle.getModel());
        assertEquals(vehicleJpaEntity.getColor(), vehicle.getColor());
        assertEquals(vehicleJpaEntity.getManufacturingYear(), vehicle.getManufacturingYear());

        verify(vehicleJpaRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenVehicleDoesNotExist(){
        //arrange
        when(vehicleJpaRepository.findById(1L)).thenReturn(Optional.empty());

        //act
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> {
            vehicleService.findVehicleById(1L);
        });

        //assert
        assertEquals("Vehicle not found.", resourceNotFoundException.getMessage());

        verify(vehicleJpaRepository).findById(1L);
    }

    @Test
    void shouldFindAllVehiclesSuccessfully(){

        //arrange
        VehicleJpaEntity vehicleOne = new VehicleJpaEntity(
                1L, "ABC1234", "Ford KA", "Branco", 2000, null, null);

        VehicleJpaEntity vehicleTwo = new VehicleJpaEntity(
                2L, "ABC1235", "Ford KA", "Preto", 2000, null, null);

        List<VehicleJpaEntity> vehicles = List.of(vehicleOne, vehicleTwo);

        when(vehicleJpaRepository.findAll()).thenReturn(vehicles);

        //act
        List<Vehicle> result = vehicleService.findAllVehicles();

        //assert
        assertEquals(vehicles.size(), result.size());
        for (int i = 0; i < result.size(); i++) {
            assertEquals(vehicles.get(i).getId(), result.get(i).getId());
            assertEquals(vehicles.get(i).getPlate(), result.get(i).getPlate());
            assertEquals(vehicles.get(i).getModel(), result.get(i).getModel());
            assertEquals(vehicles.get(i).getColor(), result.get(i).getColor());
            assertEquals(vehicles.get(i).getManufacturingYear(), result.get(i).getManufacturingYear());
        }

        verify(vehicleJpaRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoVehiclesExist(){

        //arrange
        when(vehicleJpaRepository.findAll()).thenReturn(List.of());

        //act
        List<Vehicle> vehicles = vehicleService.findAllVehicles();

        //assert
        assertTrue(vehicles.isEmpty());

        verify(vehicleJpaRepository).findAll();
    }

    @Test
    void shouldUpdateVehicleSuccessfully(){
        //arrange
        VehicleJpaEntity vehicle = new VehicleJpaEntity(1L, "ABC1234", "Ford KA", "Branco", 2000, null, null);

        when(vehicleJpaRepository.findById(1L)).thenReturn(Optional.of(vehicle));

        when(vehicleJpaRepository.existsByPlateAndIdNot("ABC1234", 1L)).thenReturn(false);

        UpdateVehicleCommand updateCommand = new UpdateVehicleCommand(1L, "ABC1234", "Ford KA", "Preto", 2000);

        VehicleJpaEntity updatedVehicle = new VehicleJpaEntity(1L, "ABC1234", "Ford KA", "Preto", 2000, null, null);

        when(vehicleJpaRepository.save(any(VehicleJpaEntity.class))).thenReturn(updatedVehicle);

        //act
        Vehicle result = vehicleService.updateVehicle(updateCommand);

        //assert
        assertEquals("Preto", result.getColor());

        verify(vehicleJpaRepository).findById(1L);
        verify(vehicleJpaRepository).existsByPlateAndIdNot("ABC1234", 1L);
        verify(vehicleJpaRepository).save(any(VehicleJpaEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingVehicleDoesNotExist(){
        //arrange
        when(vehicleJpaRepository.findById(1L)).thenReturn(Optional.empty());

        UpdateVehicleCommand updateCommand = new UpdateVehicleCommand(1L, "ABC1234", "Ford KA","Branco",2000);

        //act
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> {
             vehicleService.updateVehicle(updateCommand);
        });

        //assert
        assertEquals("Vehicle not found.", resourceNotFoundException.getMessage());

        verify(vehicleJpaRepository).findById(1L);

    }

    @Test
    void shouldThrowExceptionWhenUpdatingVehicleWithDuplicatedPlate(){
        //arrange
        VehicleJpaEntity vehicleOne = new VehicleJpaEntity(1L, "ABC1234", "Ford KA", "Branco", 2000, null, null);

        when(vehicleJpaRepository.findById(1L)).thenReturn(Optional.of(vehicleOne));

        when(vehicleJpaRepository.existsByPlateAndIdNot("DCE1234", 1L)).thenReturn(true);

        UpdateVehicleCommand updateCommand = new UpdateVehicleCommand(1L, "DCE1234", "Ford KA", "Branco", 2000);

        //act
        DuplicatedResourceException duplicatedResourceException = assertThrows(DuplicatedResourceException.class, () -> {
            vehicleService.updateVehicle(updateCommand);
        });

        //assert
        assertEquals("Unable to register vehicle with the provided data.", duplicatedResourceException.getMessage());

        verify(vehicleJpaRepository).findById(1L);
        verify(vehicleJpaRepository).existsByPlateAndIdNot("DCE1234", 1L);
    }

    @Test
    void shouldDeleteVehicleSuccessfully(){
        //arrange
        VehicleJpaEntity vehicle = new VehicleJpaEntity(1L, "ABC1234","Nivus", "Branco", 2020, null, null);

        when(vehicleJpaRepository.findById(1L)).thenReturn(Optional.of(vehicle));

        //act
        vehicleService.deleteVehicle(1L);

        //assert
        verify(vehicleJpaRepository).findById(1L);
        verify(vehicleJpaRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingVehicleDoesNotExist(){
        //arrange
        when(vehicleJpaRepository.findById(1L)).thenReturn(Optional.empty());

        //act
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> {
            vehicleService.deleteVehicle(1L);
        });

        //assert
        assertEquals("Vehicle not found.", resourceNotFoundException.getMessage());

        verify(vehicleJpaRepository).findById(1L);
    }

    @Test
    void shouldFindVehicleSuccessfullyByPlate(){
        //arrange
        VehicleJpaEntity vehicle = new VehicleJpaEntity(1L, "ABC1234","Nivus", "Branco", 2020, null, null);

        when(vehicleJpaRepository.findByPlate("ABC1234")).thenReturn(Optional.of(vehicle));

        //act
        Vehicle result = vehicleService.findVehicleByPlate("ABC1234");

        //assert
        assertEquals(vehicle.getId(), result.getId());
        assertEquals(vehicle.getPlate(), result.getPlate());
        assertEquals(vehicle.getModel(), result.getModel());
        assertEquals(vehicle.getColor(), result.getColor());
        assertEquals(vehicle.getManufacturingYear(), result.getManufacturingYear());

        verify(vehicleJpaRepository).findByPlate("ABC1234");
    }

    @Test
    void shouldThrowExceptionWhenDoNotFoundVehicleByPlate(){
        //arrange
        when(vehicleJpaRepository.findByPlate("ABC1234")).thenReturn(Optional.empty());

        //act
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> {
            vehicleService.findVehicleByPlate("ABC1234");
        });

        //assert
        assertEquals("Vehicle not found.", resourceNotFoundException.getMessage());
    }
}
