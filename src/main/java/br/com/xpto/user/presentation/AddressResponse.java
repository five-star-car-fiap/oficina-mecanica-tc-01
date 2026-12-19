package br.com.xpto.user.presentation;

import br.com.xpto.user.domain.State;

public record AddressResponse(
    String street,
    String number,
    String complement,
    String zipCode,
    String neighborhood,
    String city,
    State state) {}
