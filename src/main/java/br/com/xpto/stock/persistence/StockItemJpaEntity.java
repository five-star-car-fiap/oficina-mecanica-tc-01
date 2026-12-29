package br.com.xpto.stock.persistence;

import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import br.com.xpto.stock.utils.SkuValidator;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Table(name = "stock_item")
@DynamicUpdate
public class StockItemJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 40)
  private String sku;

  @Column(nullable = false)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(name = "item_type", nullable = false, length = 20)
  private StockItemType stockItemType;

  @Enumerated(EnumType.STRING)
  @Column(name = "measure_unit", nullable = false, length = 20)
  private StockItemMeasureUnit stockItemMeasureUnit;

  @Column(name = "total_balance", nullable = false, precision = 12, scale = 3)
  private BigDecimal totalBalance;

  @Column(name = "reserved_balance", nullable = false, precision = 12, scale = 3)
  private BigDecimal reservedBalance;

  @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
  private BigDecimal unitPrice;

  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  /** used only by hibernate */
  public StockItemJpaEntity() {}

  public StockItemJpaEntity(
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
    this.stockItemType = Objects.requireNonNull(stockItemType, "itemType must not be null");
    this.stockItemMeasureUnit =
        Objects.requireNonNull(stockItemMeasureUnit, "measureUnit must not be null");
    this.totalBalance = validateNonNegative(totalBalance, "totalBalance");
    this.reservedBalance = validateNonNegative(reservedBalance, "reservedBalance");
    this.unitPrice = validateNonNegative(unitPrice, "unitPrice");
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;

    if (this.reservedBalance.compareTo(this.totalBalance) > 0) {
      throw new IllegalArgumentException("reservedBalance must not exceed totalBalance");
    }
  }

  public static Builder builder() {
    return new Builder();
  }

  private static String validateName(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("name must not be blank");
    }
    return value.trim();
  }

  private static BigDecimal validateNonNegative(BigDecimal value, String fieldName) {
    Objects.requireNonNull(value, fieldName + " must not be null");
    if (value.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException(fieldName + " must be >= 0");
    }
    return value;
  }

  @PrePersist
  protected void onCreate() {
    LocalDateTime now = LocalDateTime.now();
    if (this.createdAt == null) {
      this.createdAt = now;
    }
    this.updatedAt = now;
    if (this.reservedBalance == null) {
      this.reservedBalance = BigDecimal.ZERO;
    }
  }

  @PreUpdate
  protected void onUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void updateDetails(String name, BigDecimal unitPrice) {
    this.name = name;
    this.unitPrice = unitPrice;
  }

  public Long getId() {
    return id;
  }

  public String getSku() {
    return sku;
  }

  public String getName() {
    return name;
  }

  public StockItemType getStockItemType() {
    return stockItemType;
  }

  public StockItemMeasureUnit getStockItemMeasureUnit() {
    return stockItemMeasureUnit;
  }

  public BigDecimal getTotalBalance() {
    return totalBalance;
  }

  public BigDecimal getReservedBalance() {
    return reservedBalance;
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

  public static final class Builder {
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

    private Builder() {}

    public Builder sku(String sku) {
      this.sku = sku;
      return this;
    }

    public Builder id(Long id) {
      this.id = id;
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

    public StockItemJpaEntity build() {
      return new StockItemJpaEntity(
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
