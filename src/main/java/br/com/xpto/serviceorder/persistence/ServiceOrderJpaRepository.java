package br.com.xpto.serviceorder.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceOrderJpaRepository extends JpaRepository<ServiceOrderJpaEntity, Long> {}
