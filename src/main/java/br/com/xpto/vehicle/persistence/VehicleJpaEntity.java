package br.com.xpto.vehicle.persistence;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "vehicle")
public class VehicleJpaEntity {
    @Id
    @GeneratedValue(Strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plate", nullable = false)
    private String plate;

    @Column(name = "model", nullable = false)
    private  String model;

    @Column(name = "color", nullable = false)
    private  String color;

    @Column(name = "manufacturing_year", nullable = false)
    private  Integer manufacturingYear;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    protected VehicleJpaEntity(){};

    public VehicleJpaEntity(
            Long id,
            String plate,
            String model,
            String color,
            Integer manufacturingYear,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ){
        this.id                 =id;
        this.plate              =plate;
        this.model              =model;
        this.color              =color;
        this.manufacturingYear  =manufacturingYear;
        this.createdAt          =createdAt;
        this.updatedAt          =updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getPlate() {
        return plate;
    }

    public String getModel() {
        return model;
    }

    public String getColor() {
        return color;
    }

    public Integer getManufacturingYear() {
        return manufacturingYear;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
