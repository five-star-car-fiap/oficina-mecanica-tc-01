package br.com.xpto.serviceorder.application;

import br.com.xpto.serviceorder.domain.ServiceOrder;
import br.com.xpto.serviceorder.persistence.ServiceOrderJpaEntity;
import br.com.xpto.serviceorder.persistence.ServiceOrderJpaRepository;
import br.com.xpto.serviceorder.persistence.ServiceOrderPersistenceMapper;
import br.com.xpto.shared.exception.InvalidReferenceException;
import br.com.xpto.user.persistence.UserJpaRepository;
import br.com.xpto.vehicle.persistence.VehicleJpaRepository;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiceOrderService {

  private final ServiceOrderJpaRepository repository;
  private final ServiceOrderPersistenceMapper persistenceMapper;
  private final UserJpaRepository userRepository;
  private final VehicleJpaRepository vehicleRepository;

  public ServiceOrderService(
      ServiceOrderJpaRepository repository,
      ServiceOrderPersistenceMapper persistenceMapper,
      UserJpaRepository userRepository,
      VehicleJpaRepository vehicleRepository) {
    this.repository = repository;
    this.persistenceMapper = persistenceMapper;
    this.userRepository = userRepository;
    this.vehicleRepository = vehicleRepository;
  }

  @Transactional
  public ServiceOrder create(CreateServiceOrderCommand command) {
    if (!userRepository.existsById(command.customerId())) {
      throw new InvalidReferenceException(
          "customerId", "Customer with ID %d was not found.".formatted(command.customerId()));
    }
    if (!vehicleRepository.existsById(command.vehicleId())) {
      throw new InvalidReferenceException(
          "vehicleId", "Vehicle with ID %d was not found.".formatted(command.vehicleId()));
    }

    ServiceOrder order =
        ServiceOrder.createNew(
            command.customerId(),
            command.vehicleId(),
            command.reportedProblem(),
            LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));

    ServiceOrderJpaEntity saved = repository.save(persistenceMapper.toEntity(order));
    return persistenceMapper.toDomain(saved);
  }
}
