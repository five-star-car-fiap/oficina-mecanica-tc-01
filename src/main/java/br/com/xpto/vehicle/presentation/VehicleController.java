package br.com.xpto.vehicle.presentation;


import br.com.xpto.vehicle.application.VehicleService;
import br.com.xpto.vehicle.domain.Vehicle;
import br.com.xpto.vehicle.persistence.VehicleJpaEntity;
import br.com.xpto.vehicle.persistence.VehicleJpaRepository;
import br.com.xpto.vehicle.persistence.VehiclePersistenceMapper;
import br.com.xpto.vehicle.presentation.request.CreateVehicleRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("v1/vehicles")
public class VehicleController {
    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService, VehicleJpaRepository vehicleJpaRepository) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public ResponseEntity<Vehicle> createNewVehicle(@RequestBody CreateVehicleRequest createVehicleRequest){
        Vehicle result = vehicleService.createVehicle(createVehicleRequest.toCommand());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping("{id}")
    public ResponseEntity<Vehicle> findVehicleById(@PathVariable Long id){
        Vehicle result = vehicleService.findVehicleById(id);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }
}


