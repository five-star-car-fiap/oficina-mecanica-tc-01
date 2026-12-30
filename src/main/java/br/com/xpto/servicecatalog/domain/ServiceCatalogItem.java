package br.com.xpto.servicecatalog.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public record ServiceCatalogItem(
    Long id, String name, BigDecimal unitPrice, LocalDateTime createdAt, LocalDateTime updatedAt) {

  public static final int NAME_MAX_LENGTH = 255;
  public static final int PRICE_PRECISION = 12;
  public static final int PRICE_SCALE = 2;
  public static final String MAX_UNIT_PRICE = "9999999999.99";

  private static final BigDecimal MAX_PRICE = new BigDecimal(MAX_UNIT_PRICE);

  public ServiceCatalogItem {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Name is required");
    }
    if (name.length() > NAME_MAX_LENGTH) {
      throw new IllegalArgumentException("Name must have at most 255 characters");
    }
    if (unitPrice == null || unitPrice.signum() < 0) {
      throw new IllegalArgumentException("Unit price is required and must be non-negative");
    }
    if (unitPrice.scale() > PRICE_SCALE || unitPrice.compareTo(MAX_PRICE) > 0) {
      throw new IllegalArgumentException(
          "Unit price must have at most 10 integer digits and 2 decimal places");
    }
    unitPrice = unitPrice.setScale(PRICE_SCALE);
    Objects.requireNonNull(createdAt, "createdAt is required");
  }

  public static ServiceCatalogItem createNew(
      String name, BigDecimal unitPrice, LocalDateTime createdAt) {
    return new ServiceCatalogItem(null, name, unitPrice, createdAt, null);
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

    public ServiceCatalogItem build() {
      return new ServiceCatalogItem(id, name, unitPrice, createdAt, updatedAt);
    }
  }
}
