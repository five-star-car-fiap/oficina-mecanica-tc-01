package br.com.xpto.user.presentation;

import br.com.xpto.user.application.UserService;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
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
}
