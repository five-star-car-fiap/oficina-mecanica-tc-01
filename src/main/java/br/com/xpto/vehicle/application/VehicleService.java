package br.com.xpto.vehicle.application;

import br.com.xpto.vehicle.application.command.CreateVehicleCommand;
import br.com.xpto.vehicle.domain.Vehicle;
import br.com.xpto.vehicle.persistence.VehicleJpaEntity;
import br.com.xpto.vehicle.persistence.VehicleJpaRepository;
import br.com.xpto.vehicle.persistence.VehiclePersistenceMapper;
import org.springframework.stereotype.Service;

@Service
public class VehicleService {

    private final VehicleJpaRepository vehicleJpaRepository;

    public VehicleService(VehicleJpaRepository vehicleJpaRepository) {
        this.vehicleJpaRepository = vehicleJpaRepository;
    }

    public Vehicle createVehicle(CreateVehicleCommand command){
        Vehicle vehicle = Vehicle.createNew(command.plate(),command.model(), command.color(), command.manufacturingYear());

         VehicleJpaEntity vehicleEntity = VehiclePersistenceMapper.toEntity(vehicle);

         VehicleJpaEntity saveResult = vehicleJpaRepository.save(vehicleEntity);

         return VehiclePersistenceMapper.toDomain(saveResult);

    }
    
    public Vehicle findVehicleById(Long id){
         return VehiclePersistenceMapper.toDomain(vehicleJpaRepository.findById(id).orElseThrow(() -> new RuntimeException("Vehicle doesn't exist.")));
    }
}