package br.com.xpto.user.presentation;

import br.com.xpto.user.application.CreateUserCommand;
import br.com.xpto.user.application.UserService;
import br.com.xpto.user.domain.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import org.hibernate.validator.constraints.br.CNPJ;
import org.hibernate.validator.constraints.br.CPF;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/users")
public class UserController {

  private final UserService userService;
  private final UserMapper userMapper;

  public UserController(UserService userService, UserMapper userMapper) {
    this.userService = userService;
    this.userMapper = userMapper;
  }

  @GetMapping("/{id}")
  public ResponseEntity<UserResponse> getUserById(
      @PathVariable("id") @Positive(message = "User ID must be positive.") Long id) {
    return ResponseEntity.ok(userMapper.toResponse(userService.getUserById(id)));
  }

  @GetMapping(params = {"cpf", "!cnpj"})
  public ResponseEntity<UserResponse> getUserByCpf(
      @RequestParam("cpf") @NotBlank(message = "CPF is required.") @CPF(message = "Invalid CPF.")
          String cpf) {
    return ResponseEntity.ok(userMapper.toResponse(userService.getUserByCpf(cpf)));
  }

  @GetMapping(params = {"cnpj", "!cpf"})
  public ResponseEntity<UserResponse> getUserByCnpj(
      @RequestParam("cnpj") @NotBlank(message = "CNPJ is required.") @CNPJ(message = "Invalid CNPJ.")
          String cnpj) {
    return ResponseEntity.ok(userMapper.toResponse(userService.getUserByCnpj(cnpj)));
  }

  @PostMapping
  public ResponseEntity<UserResponse> create(@RequestBody @Valid CreateUserRequest request) {
    CreateUserCommand command = userMapper.toCommand(request);
    User user = userService.create(command);
    UserResponse response = userMapper.toResponse(user);
    return ResponseEntity.created(URI.create("/v1/users/%d".formatted(response.id()))).body(response);
  }
}
