package br.com.xpto.serviceorder.presentation;

import br.com.xpto.serviceorder.application.CreateServiceOrderCommand;
import br.com.xpto.serviceorder.domain.ServiceOrder;
import org.springframework.stereotype.Component;

@Component
public class ServiceOrderMapper {

  public CreateServiceOrderCommand toCommand(CreateServiceOrderRequest request) {
    return new CreateServiceOrderCommand(
        request.customerId(), request.vehicleId(), request.reportedProblem());
  }

  public ServiceOrderResponse toResponse(ServiceOrder order) {
    return new ServiceOrderResponse(
        order.id(),
        order.customerId(),
        order.vehicleId(),
        order.status().name(),
        order.reportedProblem(),
        order.createdAt());
  }
}
