package br.com.xpto.vehicle.unit.presentation;

import br.com.xpto.vehicle.domain.Vehicle;
import br.com.xpto.vehicle.presentation.mapper.VehicleMapper;
import br.com.xpto.vehicle.presentation.response.VehicleResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class VehicleMapperTest {
    @Test
    void shouldConvertVehicleToVehicleResponse(){
        //arrange
        Vehicle vehicle = new Vehicle(1L,"ABC1234", "Ford KA", "Branco", 2000);
        //act
        VehicleResponse result = VehicleMapper.toResponse(vehicle);

        //assert
        assertEquals(vehicle.getId(), result.id());
        assertEquals(vehicle.getPlate(), result.plate());
        assertEquals(vehicle.getModel(), result.model());
        assertEquals(vehicle.getColor(), result.color());
        assertEquals(vehicle.getManufacturingYear(), result.manufacturingYear());

    }
}
