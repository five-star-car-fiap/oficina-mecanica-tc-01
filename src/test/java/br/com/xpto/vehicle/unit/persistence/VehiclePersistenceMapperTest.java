package br.com.xpto.vehicle.unit.persistence;

import br.com.xpto.vehicle.domain.Vehicle;
import br.com.xpto.vehicle.persistence.VehicleJpaEntity;
import br.com.xpto.vehicle.persistence.VehiclePersistenceMapper;
import br.com.xpto.vehicle.presentation.mapper.VehicleMapper;
import br.com.xpto.vehicle.presentation.response.VehicleResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class VehiclePersistenceMapperTest {
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 19, 18, 0, 0);
    private static final LocalDateTime UPDATED_AT = LocalDateTime.of(2026, 12, 19, 18, 30, 0);

    @Test
    void shouldConvertVehicleToJpaEntity(){
        //arrange
        Vehicle vehicle = new Vehicle(1L,"ABC1234", "Ford KA", "Branco", 2000);

        //act
        VehicleJpaEntity result = VehiclePersistenceMapper.toEntity(vehicle);

        //assert
        assertEquals(vehicle.getId(), result.getId());
        assertEquals(vehicle.getPlate(), result.getPlate());
        assertEquals(vehicle.getModel(), result.getModel());
        assertEquals(vehicle.getColor(), result.getColor());
        assertEquals(vehicle.getManufacturingYear(), result.getManufacturingYear());

    }

    @Test
    void shouldConvertJpaEntityToVehicle(){
        //arrange
        VehicleJpaEntity vehicleJpa = new VehicleJpaEntity(1L,"ABC1234", "Ford KA", "Branco", 2000, CREATED_AT, UPDATED_AT);

        //act
        Vehicle result = VehiclePersistenceMapper.toDomain(vehicleJpa);

        //assert
        assertEquals(vehicleJpa.getId(), result.getId());
        assertEquals(vehicleJpa.getPlate(), result.getPlate());
        assertEquals(vehicleJpa.getModel(), result.getModel());
        assertEquals(vehicleJpa.getColor(), result.getColor());
        assertEquals(vehicleJpa.getManufacturingYear(), result.getManufacturingYear());
    }
}
