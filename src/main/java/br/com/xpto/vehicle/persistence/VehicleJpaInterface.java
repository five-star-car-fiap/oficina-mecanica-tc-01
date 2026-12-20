package br.com.xpto.vehicle.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleJpaInterface extends JpaRepository<VehicleJpaInterface, Long> {
}
