package br.com.xpto.serviceorder.domain;

public enum ServiceOrderStatus {
  AWAITING_VEHICLE_DROP_OFF,
  VEHICLE_RECEIVED,
  IN_DIAGNOSIS,
  AWAITING_APPROVAL,
  APPROVED,
  CANCELLED,
  IN_REPAIR,
  READY_FOR_PICKUP,
  DELIVERED
}
