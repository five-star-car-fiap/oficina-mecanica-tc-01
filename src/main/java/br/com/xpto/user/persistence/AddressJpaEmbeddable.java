package br.com.xpto.user.persistence;

import br.com.xpto.user.domain.State;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Embeddable
public class AddressJpaEmbeddable {
  @Column(columnDefinition = "VARCHAR(255)")
  private String street;

  @Column(columnDefinition = "VARCHAR(10)")
  private String number;

  @Column(columnDefinition = "VARCHAR(255)")
  private String complement;

  @Column(columnDefinition = "VARCHAR(10)")
  private String zipCode;

  @Column(columnDefinition = "VARCHAR(50)")
  private String neighborhood;

  @Column(columnDefinition = "VARCHAR(100)")
  private String city;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(length = 100)
  private State state;

  /** used only by hibernate */
  public AddressJpaEmbeddable() {}

  public AddressJpaEmbeddable(
      String street,
      String number,
      String complement,
      String zipCode,
      String neighborhood,
      String city,
      State state) {
    this.street = street;
    this.number = number;
    this.complement = complement;
    this.zipCode = zipCode;
    this.neighborhood = neighborhood;
    this.city = city;
    this.state = state;
  }

  public String getStreet() {
    return street;
  }

  public String getNumber() {
    return number;
  }

  public String getComplement() {
    return complement;
  }

  public String getZipCode() {
    return zipCode;
  }

  public String getNeighborhood() {
    return neighborhood;
  }

  public String getCity() {
    return city;
  }

  public State getState() {
    return state;
  }

  @Override
  public String toString() {
    return "Address{"
        + "street='"
        + street
        + '\''
        + ", number='"
        + number
        + '\''
        + ", complement='"
        + complement
        + '\''
        + ", zipCode='"
        + zipCode
        + '\''
        + ", neighborhood='"
        + neighborhood
        + '\''
        + ", city='"
        + city
        + '\''
        + ", state='"
        + state
        + '\''
        + '}';
  }
}
