package br.com.xpto.vehicle.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleJpaRepository extends JpaRepository<VehicleJpaEntity, Long> {
    List<VehicleJpaEntity> id(Long id);

    boolean existsByPlate(String plate);
    boolean existsByPlateAndIdNot(String plate, Long id);
}