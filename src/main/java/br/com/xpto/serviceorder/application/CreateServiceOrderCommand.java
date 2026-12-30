package br.com.xpto.serviceorder.application;

public record CreateServiceOrderCommand(Long customerId, Long vehicleId, String reportedProblem) {}
