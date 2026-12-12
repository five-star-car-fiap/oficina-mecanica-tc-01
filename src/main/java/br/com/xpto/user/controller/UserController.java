package br.com.xpto.user.controller;

import br.com.xpto.user.domain.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
// TODO: refact this controller
public class UserController {

  @PersistenceContext private EntityManager entityManager;

  @GetMapping("/v1/users")
  public void getUser() {
    List<User> users =
        entityManager.createNativeQuery("SELECT * FROM `user`", User.class).getResultList();

    users.forEach(System.out::println);
  }
}
