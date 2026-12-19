package br.com.xpto.user.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Contact {
  @Column(columnDefinition = "VARCHAR(20)", nullable = false, unique = true)
  private String phone;

  @Column(columnDefinition = "VARCHAR(255)", nullable = false, unique = true)
  private String email;

  /** used by only hibernate */
  public Contact() {}

  public Contact(String email, String phone) {
    this.email = email;
    this.phone = phone;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }

  @Override
  public String toString() {
    return "Contact{" + "phone='" + phone + '\'' + ", email='" + email + '\'' + '}';
  }
}
