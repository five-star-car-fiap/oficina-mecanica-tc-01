package br.com.xpto.serviceorder.domain;

import static br.com.xpto.serviceorder.domain.ServiceOrderStatus.AWAITING_VEHICLE_DROP_OFF;

import java.time.LocalDateTime;
import java.util.Objects;

public class ServiceOrder {
  private static final int REPORTED_PROBLEM_MAX_LENGTH = 1000;

  private Long id;
  private Long customerId;
  private Long vehicleId;
  private ServiceOrderStatus status;
  private String reportedProblem;
  private String diagnosis;
  private LocalDateTime createdAt;

  public ServiceOrder() {}

  public ServiceOrder(
      Long id,
      Long customerId,
      Long vehicleId,
      ServiceOrderStatus status,
      String reportedProblem,
      String diagnosis,
      LocalDateTime createdAt) {
    this.id = id;
    this.customerId = validateId(customerId, "customerId");
    this.vehicleId = validateId(vehicleId, "vehicleId");
    this.status = Objects.requireNonNull(status, "status is required");
    this.reportedProblem = validateReportedProblem(reportedProblem);
    this.diagnosis = diagnosis;
    this.createdAt = Objects.requireNonNull(createdAt, "createdAt is required");
  }

  public static ServiceOrder createNew(
      Long customerId, Long vehicleId, String reportedProblem, LocalDateTime createdAt) {
    LocalDateTime timestamp = Objects.requireNonNull(createdAt, "createdAt is required");
    return new Builder()
        .customerId(customerId)
        .vehicleId(vehicleId)
        .status(AWAITING_VEHICLE_DROP_OFF)
        .reportedProblem(reportedProblem)
        .createdAt(timestamp)
        .build();
  }

  public Long id() {
    return id;
  }

  public Long customerId() {
    return customerId;
  }

  public Long vehicleId() {
    return vehicleId;
  }

  public ServiceOrderStatus status() {
    return status;
  }

  public String reportedProblem() {
    return reportedProblem;
  }

  public String diagnosis() {
    return diagnosis;
  }

  public LocalDateTime createdAt() {
    return createdAt;
  }

  private static Long validateId(Long value, String field) {
    Objects.requireNonNull(value, field + " is required");
    if (value <= 0) {
      throw new IllegalArgumentException(field + " must be greater than zero");
    }
    return value;
  }

  private static String validateReportedProblem(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("reportedProblem must not be blank");
    }
    String trimmed = value.trim();
    if (trimmed.length() > REPORTED_PROBLEM_MAX_LENGTH) {
      throw new IllegalArgumentException(
          "reportedProblem must have at most %d characters".formatted(REPORTED_PROBLEM_MAX_LENGTH));
    }
    return trimmed;
  }

  public static class Builder {
    private Long id;
    private Long customerId;
    private Long vehicleId;
    private ServiceOrderStatus status;
    private String reportedProblem;
    private String diagnosis;
    private LocalDateTime createdAt;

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

    public ServiceOrder build() {
      return new ServiceOrder(
          id, customerId, vehicleId, status, reportedProblem, diagnosis, createdAt);
    }
  }
}
