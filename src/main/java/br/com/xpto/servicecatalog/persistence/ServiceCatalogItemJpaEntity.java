package br.com.xpto.servicecatalog.persistence;

import br.com.xpto.servicecatalog.domain.ServiceCatalogItem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_catalog")
public class ServiceCatalogItemJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = ServiceCatalogItem.NAME_MAX_LENGTH)
  private String name;

  @Column(
      name = "unit_price",
      nullable = false,
      precision = ServiceCatalogItem.PRICE_PRECISION,
      scale = ServiceCatalogItem.PRICE_SCALE)
  private BigDecimal unitPrice;

  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @Column(name = "updated_at", insertable = false, updatable = false)
  private LocalDateTime updatedAt;

  protected ServiceCatalogItemJpaEntity() {}

  public ServiceCatalogItemJpaEntity(
      Long id, String name, BigDecimal unitPrice, LocalDateTime createdAt, LocalDateTime updatedAt) {
    this.id = id;
    this.name = name;
    this.unitPrice = unitPrice;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public BigDecimal getUnitPrice() {
    return unitPrice;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public static class Builder {
    private Long id;
    private String name;
    private BigDecimal unitPrice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Builder id(Long id) {
      this.id = id;
      return this;
    }

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder unitPrice(BigDecimal unitPrice) {
      this.unitPrice = unitPrice;
      return this;
    }

    public Builder createdAt(LocalDateTime createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder updatedAt(LocalDateTime updatedAt) {
      this.updatedAt = updatedAt;
      return this;
    }

    public ServiceCatalogItemJpaEntity build() {
      return new ServiceCatalogItemJpaEntity(id, name, unitPrice, createdAt, updatedAt);
    }
  }
}
