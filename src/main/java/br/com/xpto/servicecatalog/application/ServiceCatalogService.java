package br.com.xpto.servicecatalog.application;

import br.com.xpto.servicecatalog.domain.ServiceCatalogItem;
import br.com.xpto.servicecatalog.persistence.ServiceCatalogItemJpaEntity;
import br.com.xpto.servicecatalog.persistence.ServiceCatalogItemJpaRepository;
import br.com.xpto.servicecatalog.persistence.ServiceCatalogItemPersistenceMapper;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiceCatalogService {

  private final ServiceCatalogItemJpaRepository repository;
  private final ServiceCatalogItemPersistenceMapper persistenceMapper;

  public ServiceCatalogService(
      ServiceCatalogItemJpaRepository repository,
      ServiceCatalogItemPersistenceMapper persistenceMapper) {
    this.repository = repository;
    this.persistenceMapper = persistenceMapper;
  }

  @Transactional
  public ServiceCatalogItem create(CreateServiceCommand command) {
    ServiceCatalogItem item =
        ServiceCatalogItem.createNew(command.name(), command.unitPrice(), LocalDateTime.now());
    ServiceCatalogItemJpaEntity savedEntity = repository.save(persistenceMapper.toEntity(item));
    return persistenceMapper.toDomain(savedEntity);
  }
}
