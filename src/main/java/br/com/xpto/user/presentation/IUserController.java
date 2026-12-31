package br.com.xpto.user.presentation;

import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.shared.validation.ValidPageable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.br.CNPJ;
import org.hibernate.validator.constraints.br.CPF;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface IUserController {

  ResponseEntity<ApiResponse<UserResponse>> getUserById(
      @Positive(message = "User ID must be positive.") Long id);

  ResponseEntity<ApiResponse<UserResponse>> getUserByCpf(
      @NotBlank(message = "CPF is required.") @CPF(message = "Invalid CPF.") String cpf);

  ResponseEntity<ApiResponse<UserResponse>> getUserByCnpj(
      @NotBlank(message = "CNPJ is required.") @CNPJ(message = "Invalid CNPJ.") String cnpj);

  ResponseEntity<ApiResponse<Page<UserResponse>>> listAll(
      @ValidPageable(
          maxSize = 100,
          allowedSortFields = {"name", "id"})
      Pageable pageable);

  ResponseEntity<ApiResponse<UserResponse>> create(@Valid CreateUserRequest request);

  ResponseEntity<ApiResponse<UserResponse>> update(
      @Positive(message = "User ID must be positive.") Long id, @Valid CreateUserRequest request);

  ResponseEntity<Void> delete(@Positive(message = "User ID must be positive.") Long id);
}
