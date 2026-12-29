package br.com.xpto.user.persistence;

import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;
import br.com.xpto.user.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class UserJpaPersistenceMapper {

  public User toDomain(UserJpaEntity entity) {
    return new User.Builder()
        .id(entity.getId())
        .name(entity.getName())
        .cpf(entity.getCpf())
        .cnpj(entity.getCnpj())
        .contact(toContactDomain(entity.getContact()))
        .address(toAddressDomain(entity.getAddress()))
        .createdAt(entity.getCreatedAt())
        .updatedAt(entity.getUpdatedAt())
        .build();
  }

  public Page<User> toDomain(Page<UserJpaEntity> entities) {
    return entities.map(this::toDomain);
  }

  private Contact toContactDomain(ContactJpaEmbeddable contact) {
    if (contact == null) {
      return null;
    }
    return new Contact(contact.getPhone(), contact.getEmail());
  }

  private Address toAddressDomain(AddressJpaEmbeddable address) {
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
        .contact(toContactEntity(user.contact()))
        .address(toAddressEntity(user.address()))
        .createdAt(user.createdAt())
        .updatedAt(user.updatedAt())
        .build();
  }

  private ContactJpaEmbeddable toContactEntity(Contact contact) {
    if (contact == null) {
      return null;
    }
    return new ContactJpaEmbeddable(contact.email(), contact.phone());
  }

  private AddressJpaEmbeddable toAddressEntity(Address address) {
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
