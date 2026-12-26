package br.com.xpto.vehicle.unit.domain;

import br.com.xpto.vehicle.domain.Vehicle;
import org.junit.jupiter.api.Test;

import java.time.Year;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class VehicleTest {

    @Test
    void shouldCreateVehicleSuccessfully(){
        //arrange
        String plate = "ABC1234";
        String model = "Ford KA";
        String color = "Branco";
        Integer manufacturingYear = 1989;

        //act
        Vehicle vehicle = Vehicle.createNew(
                plate,
                model,
                color,
                manufacturingYear
        );

        //assert
        assertEquals(plate, vehicle.getPlate());
        assertEquals(model, vehicle.getModel());
        assertEquals(color, vehicle.getColor());
        assertEquals(manufacturingYear, vehicle.getManufacturingYear());
    }

    @Test
    void shouldThrowExceptionWhenPlateIsInvalid(){
        //arrange
        String plate = "ABC12";

        //act
        IllegalArgumentException result = assertThrows(IllegalArgumentException.class, () -> {
            Vehicle.createNew(
                    plate,
                    "Ford KA",
                    "Branco",
                    1989
            );
        });

        //assert
        assertEquals("Plate is required or Plate is invalid.", result.getMessage());

    }

    @Test
    void shouldThrowExceptionWhenModelIsInvalid(){
        //arrange
        String model = "";

        //act
        IllegalArgumentException result = assertThrows(IllegalArgumentException.class, () -> {
            Vehicle.createNew(
                    "ABC1234",
                    model,
                    "Amarelo",
                    2000
                    );
        });

        //assert
        assertEquals("Model is required", result.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenColorIsInvalid(){
        //arrange
        String color = "";

        //act
        IllegalArgumentException result = assertThrows(IllegalArgumentException.class, () -> {
            Vehicle.createNew(
                    "ABC1234",
                    "Ford KA",
                    color,
                    2000
            );
        });

        //assert
        assertEquals("Color is required.", result.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenManufacturingYearIsNull(){
        //arrange
        Integer manufacturingYear = null;

        //act
        IllegalArgumentException result = assertThrows(IllegalArgumentException.class, () -> {
            Vehicle.createNew(
                    "ABC1234",
                    "Ford KA",
                    "Branco",
                    manufacturingYear
            );
        });

        //assert
        assertEquals("A valid manufacturing year is required.", result.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenManufacturingYearIsLowerThanMin(){
        //arrange
        Integer manufacturingYear = 1700;

        //act
        IllegalArgumentException result = assertThrows(IllegalArgumentException.class, () -> {
            Vehicle.createNew(
                    "ABC1234",
                    "Ford KA",
                    "Branco",
                    manufacturingYear
            );
        });

        //assert
        assertEquals("A valid manufacturing year is required.", result.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenManufacturingYearIsBiggerThanCurrent(){
        //arrange
        Integer manufacturingYear = Year.now().getValue() + 1;

        //act
        IllegalArgumentException result = assertThrows(IllegalArgumentException.class, () -> {
            Vehicle.createNew(
                    "ABC1234",
                    "Ford KA",
                    "Branco",
                    manufacturingYear
            );
        });

        //assert
        assertEquals("A valid manufacturing year is required.", result.getMessage());
    }
}
