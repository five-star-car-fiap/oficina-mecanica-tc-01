package br.com.xpto.servicecatalog.persistence;

import br.com.xpto.servicecatalog.domain.ServiceCatalogItem;
import org.springframework.stereotype.Component;

@Component
public class ServiceCatalogItemPersistenceMapper {

  public ServiceCatalogItemJpaEntity toEntity(ServiceCatalogItem item) {
    return new ServiceCatalogItemJpaEntity.Builder()
        .id(item.id())
        .name(item.name())
        .unitPrice(item.unitPrice())
        .createdAt(item.createdAt())
        .updatedAt(item.updatedAt())
        .build();
  }

  public ServiceCatalogItem toDomain(ServiceCatalogItemJpaEntity entity) {
    return new ServiceCatalogItem.Builder()
        .id(entity.getId())
        .name(entity.getName())
        .unitPrice(entity.getUnitPrice())
        .createdAt(entity.getCreatedAt())
        .updatedAt(entity.getUpdatedAt())
        .build();
  }
}
