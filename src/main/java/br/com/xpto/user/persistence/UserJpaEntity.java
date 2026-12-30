package br.com.xpto.user.persistence;

import static jakarta.persistence.GenerationType.IDENTITY;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "user")
public class UserJpaEntity {
  @Id
  @GeneratedValue(strategy = IDENTITY)
  private Long id;

  @Column(nullable = false, columnDefinition = "VARCHAR(255)")
  private String name;

  @Column(unique = true)
  private String cpf;

  @Column(unique = true)
  private String cnpj;

  @Embedded private ContactJpaEmbeddable contact;

  @Embedded private AddressJpaEmbeddable address;

  @Column(nullable = false, name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  /** used only by hibernate */
  public UserJpaEntity() {}

  public UserJpaEntity(
      Long id,
      String name,
      String cpf,
      String cnpj,
      ContactJpaEmbeddable contact,
      AddressJpaEmbeddable address,
      LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    this.id = id;
    this.name = name;
    this.cpf = cpf;
    this.cnpj = cnpj;
    this.contact = contact;
    this.address = address;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  @PrePersist
  protected void onCreate() {
    if (this.createdAt == null) {
      this.createdAt = LocalDateTime.now();
    }
  }

  @PreUpdate
  protected void onUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public AddressJpaEmbeddable getAddress() {
    return address;
  }

  public ContactJpaEmbeddable getContact() {
    return contact;
  }

  public String getCnpj() {
    return cnpj;
  }

  public String getCpf() {
    return cpf;
  }

  public String getName() {
    return name;
  }

  public Long getId() {
    return id;
  }

  public static final class Builder {

    private Long id;
    private String name;
    private String cpf;
    private String cnpj;
    private ContactJpaEmbeddable contact;
    private AddressJpaEmbeddable address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Builder() {}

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

    public Builder contact(ContactJpaEmbeddable contact) {
      this.contact = contact;
      return this;
    }

    public Builder address(AddressJpaEmbeddable address) {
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

    public UserJpaEntity build() {
      return new UserJpaEntity(id, name, cpf, cnpj, contact, address, createdAt, updatedAt);
    }
  }
}
