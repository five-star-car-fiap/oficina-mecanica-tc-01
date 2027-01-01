package br.com.xpto.user.persistence;

import static jakarta.persistence.GenerationType.IDENTITY;

import br.com.xpto.user.domain.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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

  @Embedded private LoginUserDetailsJpaEmbeddable loginUserDetails;

  @Column(nullable = false)
  private boolean active;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(nullable = false, length = 20)
  private Role role;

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
      LoginUserDetailsJpaEmbeddable loginUserDetails,
      boolean active,
      Role role,
      LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    this.id = id;
    this.name = name;
    this.cpf = cpf;
    this.cnpj = cnpj;
    this.contact = contact;
    this.address = address;
    this.loginUserDetails = loginUserDetails;
    this.active = active;
    this.role = role;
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

  public LoginUserDetailsJpaEmbeddable getLoginUserDetails() {
    return loginUserDetails;
  }

  public boolean isActive() {
    return active;
  }

  public Role getRole() {
    return role;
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
    private LoginUserDetailsJpaEmbeddable loginUserDetails;
    private boolean active;
    private Role role;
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

    public Builder loginUserDetails(LoginUserDetailsJpaEmbeddable loginUserDetails) {
      this.loginUserDetails = loginUserDetails;
      return this;
    }

    public Builder active(boolean active) {
      this.active = active;
      return this;
    }

    public Builder role(Role role) {
      this.role = role;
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
      return new UserJpaEntity(
          id,
          name,
          cpf,
          cnpj,
          contact,
          address,
          loginUserDetails,
          active,
          role,
          createdAt,
          updatedAt);
    }
  }
}
