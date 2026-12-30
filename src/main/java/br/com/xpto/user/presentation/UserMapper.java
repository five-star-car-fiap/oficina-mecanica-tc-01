package br.com.xpto.user.presentation;

import br.com.xpto.user.application.CreateUserCommand;
import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;
import br.com.xpto.user.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

  public UserResponse toResponse(User user) {
    return new UserResponse(
        user.id(),
        user.name(),
        user.cpf(),
        user.cnpj(),
        toContactResponse(user.contact()),
        toAddressResponse(user.address()),
        user.createdAt(),
        user.updatedAt());
  }

  public Page<UserResponse> toResponse(Page<User> entities) {
    return entities.map(user -> this.toResponse(user));
  }

  private ContactResponse toContactResponse(Contact contact) {
    if (contact == null) {
      return null;
    }
    return new ContactResponse(contact.phone(), contact.email());
  }

  private AddressResponse toAddressResponse(Address address) {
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

  public CreateUserCommand toCommand(CreateUserRequest request) {
    return new CreateUserCommand(
        request.name(),
        request.cpf(),
        request.cnpj(),
        toContactCommand(request.contact()),
        toAddressCommand(request.address()));
  }

  private Contact toContactCommand(ContactRequest request) {
    return new Contact(request.phone(), request.email());
  }

  private Address toAddressCommand(AddressRequest request) {
    return new Address(
        request.street(),
        request.number(),
        request.complement(),
        request.zipCode(),
        request.neighborhood(),
        request.city(),
        request.state());
  }
}
