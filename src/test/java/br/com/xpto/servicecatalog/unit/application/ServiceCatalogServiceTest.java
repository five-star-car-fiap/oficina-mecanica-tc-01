package br.com.xpto.servicecatalog.unit.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import br.com.xpto.servicecatalog.application.CreateServiceCommand;
import br.com.xpto.servicecatalog.application.ServiceCatalogService;
import br.com.xpto.servicecatalog.persistence.ServiceCatalogItemJpaEntity;
import br.com.xpto.servicecatalog.persistence.ServiceCatalogItemJpaRepository;
import br.com.xpto.servicecatalog.persistence.ServiceCatalogItemPersistenceMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Service catalog creation")
class ServiceCatalogServiceTest {

  @Mock private ServiceCatalogItemJpaRepository repository;

  private ServiceCatalogService service;

  @BeforeEach
  void setUp() {
    service = new ServiceCatalogService(repository, new ServiceCatalogItemPersistenceMapper());
  }

  @Test
  @DisplayName("Should save a new item and return the data from persistence")
  void shouldSaveAndReturnCreatedItem() {
    // Given
    var command = new CreateServiceCommand("Alignment", new BigDecimal("125.50"));
    given(repository.save(any(ServiceCatalogItemJpaEntity.class))).willAnswer(invocation -> {
      ServiceCatalogItemJpaEntity item = invocation.getArgument(0);
      assertThat(item.getId()).isNull();
      assertThat(item.getName()).isEqualTo(command.name());
      assertThat(item.getUnitPrice()).isEqualByComparingTo(command.unitPrice());
      assertThat(item.getCreatedAt()).isNotNull();
      assertThat(item.getUpdatedAt()).isNull();
      return new ServiceCatalogItemJpaEntity(
          7L, item.getName(), item.getUnitPrice(), item.getCreatedAt(), item.getUpdatedAt());
    });

    // When
    var created = service.create(command);

    // Then
    assertThat(created.id()).isEqualTo(7L);
    assertThat(created.name()).isEqualTo(command.name());
    assertThat(created.unitPrice()).isEqualByComparingTo(command.unitPrice());
    then(repository).should().save(any(ServiceCatalogItemJpaEntity.class));
  }

  @Test
  @DisplayName("Should reject an invalid command before saving")
  void shouldRejectInvalidCommandBeforeSaving() {
    // Given
    var command = new CreateServiceCommand("Alignment", new BigDecimal("0.001"));

    // When / Then
    assertThatThrownBy(() -> service.create(command)).isInstanceOf(IllegalArgumentException.class);
    then(repository).should(never()).save(any());
  }
}
