package br.com.xpto.vehicle.application;

import br.com.xpto.shared.exception.DuplicatedResourceException;
import br.com.xpto.shared.exception.ResourceNotFoundException;
import br.com.xpto.vehicle.application.command.CreateVehicleCommand;
import br.com.xpto.vehicle.application.command.UpdateVehicleCommand;
import br.com.xpto.vehicle.domain.Vehicle;
import br.com.xpto.vehicle.persistence.VehicleJpaEntity;
import br.com.xpto.vehicle.persistence.VehicleJpaRepository;
import br.com.xpto.vehicle.persistence.VehiclePersistenceMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class VehicleService {

    private final VehicleJpaRepository vehicleJpaRepository;

    public VehicleService(VehicleJpaRepository vehicleJpaRepository) {
        this.vehicleJpaRepository = vehicleJpaRepository;
    }

    @Transactional
    public Vehicle createVehicle(CreateVehicleCommand command){
        if (vehicleJpaRepository.existsByPlate(command.plate())) {
            throw new DuplicatedResourceException(command.plate(), "Unable to register vehicle with the provided data.");
        }
        Vehicle vehicle = Vehicle.createNew(command.plate(),command.model(), command.color(), command.manufacturingYear());

         VehicleJpaEntity vehicleEntity = VehiclePersistenceMapper.toEntity(vehicle);

         VehicleJpaEntity saveResult = vehicleJpaRepository.save(vehicleEntity);

         return VehiclePersistenceMapper.toDomain(saveResult);

    }

    @Transactional(readOnly = true)
    public Vehicle findVehicleById(Long id){
         return VehiclePersistenceMapper.toDomain(vehicleJpaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vehicle not found.")));
    }

    @Transactional(readOnly = true)
    public List<Vehicle> findAllVehicles(){
        return vehicleJpaRepository.findAll().stream().map(VehiclePersistenceMapper::toDomain).toList();
    }

    @Transactional
    public Vehicle updateVehicle(UpdateVehicleCommand command) {

        Vehicle vehicle = findVehicleById(command.id());
        if (vehicleJpaRepository.existsByPlateAndIdNot(command.plate(), command.id())){
            throw new DuplicatedResourceException(command.plate(), "Unable to register vehicle with the provided data.");
        };
        Vehicle vehicleNewData = vehicle.update(command.plate(), command.model(), command.color(), command.manufacturingYear());
        VehicleJpaEntity result = VehiclePersistenceMapper.toEntity(vehicleNewData);
        VehicleJpaEntity saveResult = vehicleJpaRepository.save(result);

        return VehiclePersistenceMapper.toDomain(saveResult);

    }

    @Transactional
    public void deleteVehicle(Long id){
        findVehicleById(id);
        vehicleJpaRepository.deleteById(id);
    }
    
    @Transactional(readOnly = true)
    public Vehicle findVehicleByPlate(String plate){
        return VehiclePersistenceMapper.toDomain(vehicleJpaRepository.findByPlate(plate).orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."))
        );
    }
}