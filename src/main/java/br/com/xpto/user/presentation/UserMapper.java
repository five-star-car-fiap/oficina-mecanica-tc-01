package br.com.xpto.user.presentation;

import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;
import br.com.xpto.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

  public UserResponse toResponse(User user) {
    return new UserResponse(
        user.id(),
        user.name(),
        user.cpf(),
        user.cnpj(),
        toResponse(user.contact()),
        toResponse(user.address()),
        user.createdAt(),
        user.updatedAt());
  }

  private ContactResponse toResponse(Contact contact) {
    if (contact == null) {
      return null;
    }
    return new ContactResponse(contact.phone(), contact.email());
  }

  private AddressResponse toResponse(Address address) {
    if (address == null) {
      return null;
    }
    return new AddressResponse(
        address.street(),
        address.number(),
        address.complement(),
        address.zipCode(),
        address.neighborhood(),
        address.city(),
        address.state());
  }
}
