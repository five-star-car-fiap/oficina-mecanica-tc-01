package br.com.xpto.user.domain;

public record Address(
    String street,
    String number,
    String complement,
    String zipCode,
    String neighborhood,
    String city,
    String state) {}
