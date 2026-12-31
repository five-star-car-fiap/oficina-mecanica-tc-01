package br.com.xpto.user.presentation;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.br.CNPJ;
import org.hibernate.validator.constraints.br.CPF;

public record CreateUserRequest(
    @NotBlank(message = "Name is required.")
        @Pattern(regexp = "^\\S+(?: +\\S+)+$", message = "Name must have at least two words.")
        @Size(max = 255, message = "Name must not exceed 255 characters.")
        String name,
    @CPF @Pattern(regexp = "^[0-9]{11}$", message = "CPF must contain exactly 11 digits.")
        String cpf,
    @CNPJ @Pattern(regexp = "^[0-9]{14}$", message = "CNPJ must contain exactly 14 digits.")
        String cnpj,
    @NotNull(message = "Contact is required.") @Valid ContactRequest contact,
    @NotNull(message = "Address is required.") @Valid AddressRequest address) {

  @Schema(hidden = true)
  @AssertTrue(message = "Either CPF or CNPJ must be provided, but not both.")
  public boolean isDocumentValid() {
    return Boolean.logicalXor(cpf != null, cnpj != null);
  }
}
