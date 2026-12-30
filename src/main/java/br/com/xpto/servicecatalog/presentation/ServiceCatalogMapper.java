package br.com.xpto.servicecatalog.presentation;

import br.com.xpto.servicecatalog.application.CreateServiceCommand;
import br.com.xpto.servicecatalog.domain.ServiceCatalogItem;
import org.springframework.stereotype.Component;

@Component
public class ServiceCatalogMapper {

  public CreateServiceCommand toCommand(CreateServiceRequest request) {
    return new CreateServiceCommand(request.name(), request.unitPrice());
  }

  public ServiceResponse toResponse(ServiceCatalogItem item) {
    return new ServiceResponse(item.id(), item.name(), item.unitPrice());
  }
}
