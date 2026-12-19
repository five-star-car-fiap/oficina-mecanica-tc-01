package br.com.xpto.user.application;

import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;

public record CreateUserCommand(
    String name, String cpf, String cnpj, Contact contact, Address address) {}
