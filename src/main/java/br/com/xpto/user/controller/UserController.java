package br.com.xpto.user.controller;

import br.com.xpto.user.domain.User;
import br.com.xpto.user.dto.UserIdRequest;
import br.com.xpto.user.exception.UserNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/users")
public class UserController {

    @PersistenceContext
    private EntityManager entityManager;

    @GetMapping(value = "/{id}")
    public ResponseEntity<User> getUserById(@PathVariable("id") UserIdRequest request) {
        User user = entityManager.find(User.class, request.id());
        if (user == null) {
            throw new UserNotFoundException(request.id());
        }
       return  ResponseEntity.ok(user);
    }
}