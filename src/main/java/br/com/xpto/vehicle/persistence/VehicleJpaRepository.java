package br.com.xpto.vehicle.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleJpaRepository extends JpaRepository<VehicleJpaEntity, Long> {
    List<VehicleJpaEntity> id(Long id);

    boolean existsByPlate(String plate);

    boolean existsByPlateAndIdNot(String plate, Long id);

    Optional<VehicleJpaEntity> findByPlate(String plate);

    List<VehicleJpaEntity> plate(String plate);
}