package br.com.xpto.serviceorder.unit.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import br.com.xpto.serviceorder.application.CreateServiceOrderCommand;
import br.com.xpto.serviceorder.application.ServiceOrderService;
import br.com.xpto.serviceorder.domain.ServiceOrderStatus;
import br.com.xpto.serviceorder.persistence.ServiceOrderJpaEntity;
import br.com.xpto.serviceorder.persistence.ServiceOrderJpaRepository;
import br.com.xpto.serviceorder.persistence.ServiceOrderPersistenceMapper;
import br.com.xpto.shared.exception.InvalidReferenceException;
import br.com.xpto.user.persistence.UserJpaRepository;
import br.com.xpto.vehicle.persistence.VehicleJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("ServiceOrderService - Unit Tests")
class ServiceOrderServiceTest {

  @Mock private ServiceOrderJpaRepository repository;
  @Mock private UserJpaRepository userRepository;
  @Mock private VehicleJpaRepository vehicleRepository;

  private final CreateServiceOrderCommand command =
      new CreateServiceOrderCommand(1L, 2L, "Brake noise");

  private ServiceOrderService service;

  @BeforeEach
  void setUp() {
    service =
        new ServiceOrderService(
            repository, new ServiceOrderPersistenceMapper(), userRepository, vehicleRepository);
  }

  @Test
  @DisplayName("Should save a new order for an existing customer and vehicle")
  void shouldCreate() {
    // Given
    given(userRepository.existsById(1L)).willReturn(true);
    given(vehicleRepository.existsById(2L)).willReturn(true);
    given(repository.save(any(ServiceOrderJpaEntity.class)))
        .willAnswer(invocation -> invocation.getArgument(0));

    // When
    var order = service.create(command);

    // Then
    assertThat(order.status()).isEqualTo(ServiceOrderStatus.AWAITING_VEHICLE_DROP_OFF);
    assertThat(order.customerId()).isEqualTo(1L);
    assertThat(order.vehicleId()).isEqualTo(2L);
    assertThat(order.createdAt()).isNotNull();
  }

  @Test
  @DisplayName("Should not save when the customer does not exist")
  void shouldRejectUnknownCustomer() {
    // Given
    given(userRepository.existsById(1L)).willReturn(false);

    // When / Then
    assertThatThrownBy(() -> service.create(command))
        .isInstanceOfSatisfying(
            InvalidReferenceException.class, ex -> assertThat(ex.field()).isEqualTo("customerId"))
        .hasMessage("Customer with ID 1 was not found.");
    then(repository).should(never()).save(any());
  }

  @Test
  @DisplayName("Should not save when the vehicle does not exist")
  void shouldRejectUnknownVehicle() {
    // Given
    given(userRepository.existsById(1L)).willReturn(true);
    given(vehicleRepository.existsById(2L)).willReturn(false);

    // When / Then
    assertThatThrownBy(() -> service.create(command))
        .isInstanceOfSatisfying(
            InvalidReferenceException.class, ex -> assertThat(ex.field()).isEqualTo("vehicleId"))
        .hasMessage("Vehicle with ID 2 was not found.");
    then(repository).should(never()).save(any());
  }
}
