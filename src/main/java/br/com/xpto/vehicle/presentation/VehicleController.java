package br.com.xpto.vehicle.presentation;


import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.vehicle.application.VehicleService;
import br.com.xpto.vehicle.domain.Vehicle;
import br.com.xpto.vehicle.presentation.mapper.VehicleMapper;
import br.com.xpto.vehicle.presentation.request.CreateVehicleRequest;
import br.com.xpto.vehicle.presentation.request.UpdateVehicleRequest;
import br.com.xpto.vehicle.presentation.response.VehicleResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;


@RestController
@RequestMapping("v1/vehicles")
public class VehicleController {
    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VehicleResponse>> createNewVehicle(@Valid @RequestBody CreateVehicleRequest createVehicleRequest){
        Vehicle vehicle = vehicleService.createVehicle(createVehicleRequest.toCommand());
        VehicleResponse result = VehicleMapper.toResponse(vehicle);
        URI location = URI.create("/v1/vehicles/%s".formatted((result.id())));
        return ResponseEntity.created(location).body(ApiResponse.ok(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleResponse>> findVehicleById(@PathVariable @Positive(message="Vehicle id must be greater than zero") Long id){
        Vehicle vehicle = vehicleService.findVehicleById(id);
        VehicleResponse result = VehicleMapper.toResponse(vehicle);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> findAllVehicles(){
        List<Vehicle> vehicle = vehicleService.findAllVehicles();
        List<VehicleResponse> result = vehicle.stream().map(VehicleMapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleResponse>> updateVehicle(@PathVariable Long id, @Valid @RequestBody UpdateVehicleRequest updateVehicleRequest){
        Vehicle vehicle = vehicleService.updateVehicle(updateVehicleRequest.toCommand(id));
        VehicleResponse result = VehicleMapper.toResponse(vehicle);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id){
        vehicleService.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/plate/{plate}")
    public ResponseEntity<ApiResponse<VehicleResponse>> findVehicleByPlate(@PathVariable String plate){
        Vehicle vehicle = vehicleService.findVehicleByPlate(plate);
        VehicleResponse result = VehicleMapper.toResponse(vehicle);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}