package br.com.xpto.stock.domain;

import br.com.xpto.stock.utils.SkuValidator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class StockItem {
  public static final int MAX_NAME_LENGTH = 255;
  public static final String MAX_UNIT_PRICE = "9999999999.99";
  public static final int UNIT_PRICE_FRACTION_DIGITS = 2;
  private static final BigDecimal UNIT_PRICE_LIMIT = new BigDecimal(MAX_UNIT_PRICE);

  private Long id;
  private String sku;
  private String name;
  private StockItemType stockItemType;
  private StockItemMeasureUnit stockItemMeasureUnit;
  private BigDecimal totalBalance;
  private BigDecimal reservedBalance;
  private BigDecimal unitPrice;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public StockItem() {}

  public StockItem(
      Long id,
      String sku,
      String name,
      StockItemType stockItemType,
      StockItemMeasureUnit stockItemMeasureUnit,
      BigDecimal totalBalance,
      BigDecimal reservedBalance,
      BigDecimal unitPrice,
      LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    this.id = id;
    this.sku = SkuValidator.validate(sku);
    this.name = validateName(name);
    this.stockItemType = Objects.requireNonNull(stockItemType, "stockItemType is required");
    this.stockItemMeasureUnit =
        Objects.requireNonNull(stockItemMeasureUnit, "stockItemMeasureUnit is required");
    this.totalBalance = validateNonNegative(totalBalance, "totalBalance");
    this.reservedBalance = validateNonNegative(reservedBalance, "reservedBalance");
    this.unitPrice = validateNonNegative(unitPrice, "unitPrice");
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;

    if (this.reservedBalance.compareTo(this.totalBalance) > 0) {
      throw new IllegalArgumentException("reservedBalance cannot exceed totalBalance");
    }
  }

  public static StockItem createNew(
      String sku,
      String name,
      StockItemType stockItemType,
      StockItemMeasureUnit stockItemMeasureUnit,
      BigDecimal totalBalance,
      BigDecimal unitPrice,
      LocalDateTime createdAt) {
    LocalDateTime timestamp = Objects.requireNonNull(createdAt, "createdAt is required");
    return new Builder()
        .sku(sku)
        .name(name)
        .stockItemType(stockItemType)
        .stockItemMeasureUnit(stockItemMeasureUnit)
        .totalBalance(totalBalance)
        .reservedBalance(BigDecimal.ZERO)
        .unitPrice(unitPrice)
        .createdAt(timestamp)
        .updatedAt(timestamp)
        .build();
  }

  public void updateDetails(String name, BigDecimal unitPrice) {
    String validatedName = validateName(name);
    if (name.length() > MAX_NAME_LENGTH) {
      throw new IllegalArgumentException("name must have at most 255 characters");
    }
    BigDecimal validatedPrice = validateNonNegative(unitPrice, "unitPrice");
    if (validatedPrice.compareTo(UNIT_PRICE_LIMIT) > 0
        || validatedPrice.scale() > UNIT_PRICE_FRACTION_DIGITS) {
      throw new IllegalArgumentException("unitPrice must fit DECIMAL(12,2)");
    }
    this.name = validatedName;
    this.unitPrice = validatedPrice.setScale(UNIT_PRICE_FRACTION_DIGITS);
  }

  public BigDecimal availableBalance() {
    return totalBalance.subtract(reservedBalance);
  }

  public Long id() {
    return id;
  }

  public String sku() {
    return sku;
  }

  public String name() {
    return name;
  }

  public StockItemType stockItemType() {
    return stockItemType;
  }

  public StockItemMeasureUnit stockItemMeasureUnit() {
    return stockItemMeasureUnit;
  }

  public BigDecimal totalBalance() {
    return totalBalance;
  }

  public BigDecimal reservedBalance() {
    return reservedBalance;
  }

  public BigDecimal unitPrice() {
    return unitPrice;
  }

  public LocalDateTime createdAt() {
    return createdAt;
  }

  public LocalDateTime updatedAt() {
    return updatedAt;
  }

  private static String validateName(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("name must not be blank");
    }
    return value.trim();
  }

  private static BigDecimal validateNonNegative(BigDecimal value, String fieldName) {
    Objects.requireNonNull(value, fieldName + " is required");
    if (value.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException(fieldName + " must be non-negative");
    }
    return value;
  }

  public static class Builder {
    private Long id;
    private String sku;
    private String name;
    private StockItemType stockItemType;
    private StockItemMeasureUnit stockItemMeasureUnit;
    private BigDecimal totalBalance = BigDecimal.ZERO;
    private BigDecimal reservedBalance = BigDecimal.ZERO;
    private BigDecimal unitPrice = BigDecimal.ZERO;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Builder id(Long id) {
      this.id = id;
      return this;
    }

    public Builder sku(String sku) {
      this.sku = sku;
      return this;
    }

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder stockItemType(StockItemType stockItemType) {
      this.stockItemType = stockItemType;
      return this;
    }

    public Builder stockItemMeasureUnit(StockItemMeasureUnit stockItemMeasureUnit) {
      this.stockItemMeasureUnit = stockItemMeasureUnit;
      return this;
    }

    public Builder totalBalance(BigDecimal totalBalance) {
      this.totalBalance = totalBalance;
      return this;
    }

    public Builder reservedBalance(BigDecimal reservedBalance) {
      this.reservedBalance = reservedBalance;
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

    public StockItem build() {
      return new StockItem(
          id,
          sku,
          name,
          stockItemType,
          stockItemMeasureUnit,
          totalBalance,
          reservedBalance,
          unitPrice,
          createdAt,
          updatedAt);
    }
  }
}
