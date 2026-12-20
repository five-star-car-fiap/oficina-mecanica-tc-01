package br.com.xpto.vehicle.domain;

import java.time.Year;

public class Vehicle {
    private final Long id;
    private final String plate;
    private final String model;
    private final String color;
    private final Integer manufacturingYear;

    public Vehicle(Long id, String plate, String model, String color, Integer manufacturingYear) {

        if (plate == null || plate.isBlank() || !plate.matches("^[A-Za-z]{3}-?[0-9][A-Za-z0-9][0-9]{2}$")){
            throw new IllegalArgumentException("Plate is required or Plate is invalid.");
        }

        if (model == null || model.isBlank()){
            throw new IllegalArgumentException("Plate is required");
        }

        if (color == null || color.isBlank()){
            throw new IllegalArgumentException("Color is required.");
        }

        if (manufacturingYear == null || manufacturingYear > 1769 || manufacturingYear <= Year.now().getValue()){
            throw new IllegalArgumentException("A valid manufacturing year is required.");
        }
        
        this.id             = id;
        this.plate          = plate;
        this.model          = model;
        this.color          = color;
        this.manufacturingYear  = manufacturingYear;
    }

    public static Vehicle createNew(String plate, String model, String color, Integer manufacturingYear){
        return new Vehicle(null, plate, model, color, manufacturingYear);
    }

    public Vehicle updateColor(String color){
        return new Vehicle(this.id, this.plate, this.model, color, this.manufacturingYear);
    }

    public Long getId(){
        return id;
    }

    public String getPlate(){
        return plate;
    }

    public String getModel(){
        return model;
    }

    public String color(){
        return color;
    }

    public Integer getManufacturingYear() {
        return manufacturingYear;
    }

    public Vehicle build() {
        return new Vehicle(
                id,
                plate,
                model,
                color,
                manufacturingYear
        );
    }
}