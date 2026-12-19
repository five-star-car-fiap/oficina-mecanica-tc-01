package br.com.xpto.user.persistence;

import static jakarta.persistence.GenerationType.IDENTITY;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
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

    @Embedded
    private ContactJpaEmbeddable contact;

    @Embedded
    private AddressJpaEmbeddable address;

    @Column(nullable = false, name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** used only by hibernate */
    public UserJpaEntity() {}

    public UserJpaEntity(
            String name,
            String cpf,
            String cnpj,
            ContactJpaEmbeddable contact,
            AddressJpaEmbeddable address,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ){
        this.name = name;
        this.cpf = cpf;
        this.cnpj = cnpj;
        this.contact = contact;
        this.address = address;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    @Override
    public String toString() {
        return "User{"
                + "id="
                + id
                + ", name='"
                + name
                + '\''
                + ", cpf='"
                + cpf
                + '\''
                + ", cnpj='"
                + cnpj
                + '\''
                + ", contact="
                + contact
                + ", address="
                + address
                + ", createdAt="
                + createdAt
                + ", updatedAt="
                + updatedAt
                + '}';
    }
}
