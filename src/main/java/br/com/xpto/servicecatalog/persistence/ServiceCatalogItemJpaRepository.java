package br.com.xpto.servicecatalog.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceCatalogItemJpaRepository
    extends JpaRepository<ServiceCatalogItemJpaEntity, Long> {}
