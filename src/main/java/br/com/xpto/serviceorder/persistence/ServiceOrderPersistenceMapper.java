package br.com.xpto.serviceorder.persistence;

import br.com.xpto.serviceorder.domain.ServiceOrder;
import org.springframework.stereotype.Component;

@Component
public class ServiceOrderPersistenceMapper {

  public ServiceOrderJpaEntity toEntity(ServiceOrder order) {
    return ServiceOrderJpaEntity.builder()
        .id(order.id())
        .customerId(order.customerId())
        .vehicleId(order.vehicleId())
        .status(order.status())
        .reportedProblem(order.reportedProblem())
        .diagnosis(order.diagnosis())
        .createdAt(order.createdAt())
        .build();
  }

  public ServiceOrder toDomain(ServiceOrderJpaEntity entity) {
    return new ServiceOrder.Builder()
        .id(entity.getId())
        .customerId(entity.getCustomerId())
        .vehicleId(entity.getVehicleId())
        .status(entity.getStatus())
        .reportedProblem(entity.getReportedProblem())
        .diagnosis(entity.getDiagnosis())
        .createdAt(entity.getCreatedAt())
        .build();
  }
}
