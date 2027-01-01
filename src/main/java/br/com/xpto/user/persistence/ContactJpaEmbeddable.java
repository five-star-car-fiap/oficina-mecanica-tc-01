package br.com.xpto.user.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ContactJpaEmbeddable {
  @Column(columnDefinition = "VARCHAR(20)", nullable = false, unique = true)
  private String phone;

  /** used by only hibernate */
  public ContactJpaEmbeddable() {}

  public ContactJpaEmbeddable(String phone) {
    this.phone = phone;
  }

  public String getPhone() {
    return phone;
  }

  @Override
  public String toString() {
    return "Contact{" + "phone='" + phone + '\'' + '}';
  }
}
