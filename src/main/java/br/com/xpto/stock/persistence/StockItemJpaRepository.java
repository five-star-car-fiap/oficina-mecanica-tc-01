package br.com.xpto.stock.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockItemJpaRepository extends JpaRepository<StockItemJpaEntity, Long> {
  boolean existsBySku(String sku);
}
