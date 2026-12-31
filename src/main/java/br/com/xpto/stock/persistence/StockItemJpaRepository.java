package br.com.xpto.stock.persistence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StockItemJpaRepository extends JpaRepository<StockItemJpaEntity, Long> {
  boolean existsBySku(String sku);

  Optional<StockItemJpaEntity> findBySku(String sku);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select item from StockItemJpaEntity item where item.id = :id")
  Optional<StockItemJpaEntity> findByIdForUpdate(@Param("id") long id);
}
