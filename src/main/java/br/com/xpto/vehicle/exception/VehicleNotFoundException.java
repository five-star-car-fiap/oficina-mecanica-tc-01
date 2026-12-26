package br.com.xpto.vehicle.exception;

public class VehicleNotFoundException extends RuntimeException{

    public VehicleNotFoundException(String message){
        super(message);
    }
}

