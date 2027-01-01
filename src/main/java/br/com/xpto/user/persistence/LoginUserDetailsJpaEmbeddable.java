package br.com.xpto.user.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class LoginUserDetailsJpaEmbeddable {
  @Column(columnDefinition = "VARCHAR(255)", nullable = false, unique = true)
  private String email;

  @Column(columnDefinition = "VARCHAR(60)", length = 60)
  private String password;

  /** used only by hibernate */
  public LoginUserDetailsJpaEmbeddable() {}

  public LoginUserDetailsJpaEmbeddable(String email, String password) {
    this.email = email;
    this.password = password;
  }

  public String getEmail() {
    return email;
  }

  public String getPassword() {
    return password;
  }
}
