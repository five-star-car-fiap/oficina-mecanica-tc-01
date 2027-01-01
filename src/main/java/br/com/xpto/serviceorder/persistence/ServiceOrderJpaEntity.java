package br.com.xpto.serviceorder.persistence;

import br.com.xpto.serviceorder.domain.ServiceOrderStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "service_order")
public class ServiceOrderJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "customer_id", nullable = false, updatable = false)
  private Long customerId;

  @Column(name = "vehicle_id", nullable = false, updatable = false)
  private Long vehicleId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 40)
  private ServiceOrderStatus status;

  @Column(name = "reported_problem", nullable = false, length = 1000)
  private String reportedProblem;

  @Column(length = 2000)
  private String diagnosis;

  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  /** used only by hibernate */
  protected ServiceOrderJpaEntity() {}

  public ServiceOrderJpaEntity(
      Long id,
      Long customerId,
      Long vehicleId,
      ServiceOrderStatus status,
      String reportedProblem,
      String diagnosis,
      LocalDateTime createdAt) {
    this.id = id;
    this.customerId = Objects.requireNonNull(customerId, "customerId must not be null");
    this.vehicleId = Objects.requireNonNull(vehicleId, "vehicleId must not be null");
    this.status = Objects.requireNonNull(status, "status must not be null");
    this.reportedProblem = validateReportedProblem(reportedProblem);
    this.diagnosis = diagnosis;
    this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
  }

  public static Builder builder() {
    return new Builder();
  }

  private static String validateReportedProblem(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("reportedProblem must not be blank");
    }
    return value.trim();
  }

  public Long getId() {
    return id;
  }

  public Long getCustomerId() {
    return customerId;
  }

  public Long getVehicleId() {
    return vehicleId;
  }

  public ServiceOrderStatus getStatus() {
    return status;
  }

  public String getReportedProblem() {
    return reportedProblem;
  }

  public String getDiagnosis() {
    return diagnosis;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public static final class Builder {
    private Long id;
    private Long customerId;
    private Long vehicleId;
    private ServiceOrderStatus status;
    private String reportedProblem;
    private String diagnosis;
    private LocalDateTime createdAt;

    private Builder() {}

    public Builder id(Long id) {
      this.id = id;
      return this;
    }

    public Builder customerId(Long customerId) {
      this.customerId = customerId;
      return this;
    }

    public Builder vehicleId(Long vehicleId) {
      this.vehicleId = vehicleId;
      return this;
    }

    public Builder status(ServiceOrderStatus status) {
      this.status = status;
      return this;
    }

    public Builder reportedProblem(String reportedProblem) {
      this.reportedProblem = reportedProblem;
      return this;
    }

    public Builder diagnosis(String diagnosis) {
      this.diagnosis = diagnosis;
      return this;
    }

    public Builder createdAt(LocalDateTime createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public ServiceOrderJpaEntity build() {
      return new ServiceOrderJpaEntity(
          id, customerId, vehicleId, status, reportedProblem, diagnosis, createdAt);
    }
  }
}
