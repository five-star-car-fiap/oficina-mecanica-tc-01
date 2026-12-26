package br.com.xpto.vehicle.application;

import br.com.xpto.vehicle.application.command.CreateVehicleCommand;
import br.com.xpto.vehicle.application.command.UpdateVehicleCommand;
import br.com.xpto.vehicle.domain.Vehicle;
import br.com.xpto.vehicle.exception.VehicleNotFoundException;
import br.com.xpto.vehicle.persistence.VehicleJpaEntity;
import br.com.xpto.vehicle.persistence.VehicleJpaRepository;
import br.com.xpto.vehicle.persistence.VehiclePersistenceMapper;
import org.springframework.stereotype.Service;

import java.util.List;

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
         return VehiclePersistenceMapper.toDomain(vehicleJpaRepository.findById(id).orElseThrow(() -> new VehicleNotFoundException("Vehicle not found. It does not exist.")));
    }

    public List<Vehicle> findAllVehicles(){
        return vehicleJpaRepository.findAll().stream().map(VehiclePersistenceMapper::toDomain).toList();
    }

    public Vehicle updateVehicle(UpdateVehicleCommand command) {

        Vehicle vehicle = findVehicleById(command.id());
        Vehicle vehicleNewData = vehicle.update(command.plate(), command.model(), command.color(), command.manufacturingYear());
        VehicleJpaEntity result = VehiclePersistenceMapper.toEntity(vehicleNewData);
        VehicleJpaEntity saveResult = vehicleJpaRepository.save(result);

        return VehiclePersistenceMapper.toDomain(saveResult);

    }

    public void deleteVehicle(Long id){
        findVehicleById(id);
        vehicleJpaRepository.deleteById(id);
    }
}