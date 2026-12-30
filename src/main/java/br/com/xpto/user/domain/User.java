package br.com.xpto.user.domain;

import java.time.LocalDateTime;

public record User(
    Long id,
    String name,
    String cpf,
    String cnpj,
    Contact contact,
    Address address,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static User createNew(
      String name, String cpf, String cnpj, Contact contact, Address address) {
    return new User(null, name, cpf, cnpj, contact, address, LocalDateTime.now().withNano(0), null);
  }

  public User update(String name, Contact contact, Address address) {
    return this.toBuilder()
        .name(name)
        .contact(contact)
        .address(address)
        .updatedAt(LocalDateTime.now().withNano(0))
        .build();
  }

  public static Builder builder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return builder()
        .id(this.id)
        .name(this.name)
        .cpf(this.cpf)
        .cnpj(this.cnpj)
        .contact(this.contact)
        .address(this.address)
        .createdAt(this.createdAt)
        .updatedAt(this.updatedAt);
  }

  public static class Builder {
    private Long id;
    private String name;
    private String cpf;
    private String cnpj;
    private Contact contact;
    private Address address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Builder id(Long id) {
      this.id = id;
      return this;
    }

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder cpf(String cpf) {
      this.cpf = cpf;
      return this;
    }

    public Builder cnpj(String cnpj) {
      this.cnpj = cnpj;
      return this;
    }

    public Builder contact(Contact contact) {
      this.contact = contact;
      return this;
    }

    public Builder address(Address address) {
      this.address = address;
      return this;
    }

    public Builder createdAt(LocalDateTime createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder updatedAt(LocalDateTime updatedAt) {
      this.updatedAt = updatedAt;
      return this;
    }

    public User build() {
      return new User(id, name, cpf, cnpj, contact, address, createdAt, updatedAt);
    }
  }
}
