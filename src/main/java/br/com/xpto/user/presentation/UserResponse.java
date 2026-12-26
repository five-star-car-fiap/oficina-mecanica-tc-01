package br.com.xpto.user.presentation;

import java.time.LocalDateTime;

public record UserResponse(
    long id,
    String name,
    String cpf,
    String cnpj,
    ContactResponse contact,
    AddressResponse address,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {}
