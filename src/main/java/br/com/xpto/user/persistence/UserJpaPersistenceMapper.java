package br.com.xpto.user.persistence;

import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;
import br.com.xpto.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class UserJpaPersistenceMapper {

  public User toDomain(UserJpaEntity entity) {
    return new User.Builder()
        .id(entity.getId())
        .name(entity.getName())
        .cpf(entity.getCpf())
        .cnpj(entity.getCnpj())
        .contact(toDomain(entity.getContact()))
        .address(toDomain(entity.getAddress()))
        .createdAt(entity.getCreatedAt())
        .updatedAt(entity.getUpdatedAt())
        .build();
  }

  private Contact toDomain(ContactJpaEmbeddable contact) {
    if (contact == null) {
      return null;
    }
    return new Contact(contact.getPhone(), contact.getEmail());
  }

  private Address toDomain(AddressJpaEmbeddable address) {
    if (address == null) {
      return null;
    }
    return new Address(
        address.getStreet(),
        address.getNumber(),
        address.getComplement(),
        address.getZipCode(),
        address.getNeighborhood(),
        address.getCity(),
        address.getState());
  }

  public UserJpaEntity toEntity(User user) {
    return new UserJpaEntity.Builder()
        .id(user.id())
        .name(user.name())
        .cpf(user.cpf())
        .cnpj(user.cnpj())
        .contact(toEntity(user.contact()))
        .address(toEntity(user.address()))
        .createdAt(user.createdAt())
        .updatedAt(user.updatedAt())
        .build();
  }

  private ContactJpaEmbeddable toEntity(Contact contact) {
    if (contact == null) {
      return null;
    }
    return new ContactJpaEmbeddable(contact.email(), contact.phone());
  }

  private AddressJpaEmbeddable toEntity(Address address) {
    if (address == null) {
      return null;
    }

    return new AddressJpaEmbeddable(
        address.street(),
        address.number(),
        address.complement(),
        address.zipCode(),
        address.neighborhood(),
        address.city(),
        address.state());
  }
}
