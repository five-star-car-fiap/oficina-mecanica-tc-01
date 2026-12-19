package br.com.xpto.user.presentation;

public record AddressResponse(
    String street,
    String number,
    String complement,
    String zipCode,
    String neighborhood,
    String city,
    String state) {}
