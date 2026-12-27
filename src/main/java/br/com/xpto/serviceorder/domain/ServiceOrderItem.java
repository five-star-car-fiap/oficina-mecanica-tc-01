package br.com.xpto.serviceorder.domain;

import java.math.BigDecimal;
import java.util.Objects;

public class ServiceOrderItem {
  private Long id;
  private String sku;
  private ServiceOrderItemType type;
  private String name;
  private BigDecimal quantity;
  private BigDecimal unitPrice;

  public ServiceOrderItem() {}

  public ServiceOrderItem(
      Long id,
      String sku,
      ServiceOrderItemType type,
      String name,
      BigDecimal quantity,
      BigDecimal unitPrice) {
    this.id = id;
    this.sku = validateSku(sku);
    this.type = Objects.requireNonNull(type, "type is required");
    this.name = validateName(name);
    this.quantity = validatePositive(quantity, "quantity");
    this.unitPrice = validateNonNegative(unitPrice, "unitPrice");
  }

  public BigDecimal subtotal() {
    return unitPrice.multiply(quantity);
  }

  public Long id() {
    return id;
  }

  public String sku() {
    return sku;
  }

  public ServiceOrderItemType type() {
    return type;
  }

  public String name() {
    return name;
  }

  public BigDecimal quantity() {
    return quantity;
  }

  public BigDecimal unitPrice() {
    return unitPrice;
  }

  private static String validateSku(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("sku is required");
    }
    return value.trim().toUpperCase();
  }

  private static String validateName(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("name is required");
    }
    return value.trim();
  }

  private static BigDecimal validatePositive(BigDecimal value, String field) {
    Objects.requireNonNull(value, field + " is required");
    if (value.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException(field + " must be greater than zero");
    }
    return value;
  }

  private static BigDecimal validateNonNegative(BigDecimal value, String field) {
    Objects.requireNonNull(value, field + " is required");
    if (value.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException(field + " must be non-negative");
    }
    return value;
  }
}
