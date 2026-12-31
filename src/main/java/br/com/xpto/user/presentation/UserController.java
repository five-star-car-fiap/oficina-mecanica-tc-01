package br.com.xpto.user.presentation;

import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.user.application.CreateUserCommand;
import br.com.xpto.user.application.UserService;
import br.com.xpto.user.domain.User;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/users")
public class UserController implements IUserController {

  private final UserService userService;
  private final UserMapper userMapper;

  public UserController(UserService userService, UserMapper userMapper) {
    this.userService = userService;
    this.userMapper = userMapper;
  }

  @Override
  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable("id") Long id) {
    User user = userService.getUserById(id);
    UserResponse response = userMapper.toResponse(user);

    return ResponseEntity.ok(ApiResponse.ok(response));
  }

  @Override
  @GetMapping(params = {"cpf", "!cnpj"})
  public ResponseEntity<ApiResponse<UserResponse>> getUserByCpf(@RequestParam("cpf") String cpf) {
    User user = userService.getUserByCpf(cpf);
    UserResponse response = userMapper.toResponse(user);

    return ResponseEntity.ok(ApiResponse.ok(response));
  }

  @Override
  @GetMapping(params = {"cnpj", "!cpf"})
  public ResponseEntity<ApiResponse<UserResponse>> getUserByCnpj(
      @RequestParam("cnpj") String cnpj) {
    User user = userService.getUserByCnpj(cnpj);
    UserResponse response = userMapper.toResponse(user);

    return ResponseEntity.ok(ApiResponse.ok(response));
  }

  @Override
  @GetMapping(params = {"!cpf", "!cnpj"})
  public ResponseEntity<ApiResponse<Page<UserResponse>>> listAll(
      @PageableDefault(
              size = 20,
              sort = {"name", "id"})
          Pageable pageable) {
    Page<User> pageOfUsers = userService.listAll(pageable);
    Page<UserResponse> response = userMapper.toResponse(pageOfUsers);

    return ResponseEntity.ok(ApiResponse.ok(response));
  }

  @Override
  @PostMapping
  public ResponseEntity<ApiResponse<UserResponse>> create(@RequestBody CreateUserRequest request) {
    CreateUserCommand command = userMapper.toCommand(request);
    User user = userService.create(command);
    UserResponse response = userMapper.toResponse(user);

    return ResponseEntity.created(URI.create("/v1/users/%d".formatted(response.id())))
        .body(ApiResponse.ok(response));
  }

  @Override
  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<UserResponse>> update(
      @PathVariable Long id, @RequestBody CreateUserRequest request) {
    CreateUserCommand command = userMapper.toCommand(request);
    User user = userService.update(id, command);
    UserResponse response = userMapper.toResponse(user);

    return ResponseEntity.ok(ApiResponse.ok(response));
  }

  @Override
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    userService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
