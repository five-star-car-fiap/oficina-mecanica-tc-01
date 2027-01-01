package br.com.xpto.user.application;

import br.com.xpto.shared.exception.ResourceNotFoundException;
import br.com.xpto.user.domain.LoginUserDetails;
import br.com.xpto.user.domain.User;
import br.com.xpto.user.persistence.UserJpaEntity;
import br.com.xpto.user.persistence.UserJpaPersistenceMapper;
import br.com.xpto.user.persistence.UserJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

  private final UserJpaRepository repository;
  private final UserJpaPersistenceMapper persistenceMapper;
  private final PasswordEncoder passwordEncoder;

  public UserService(
      UserJpaRepository repository,
      UserJpaPersistenceMapper persistenceMapper,
      PasswordEncoder passwordEncoder) {
    this.repository = repository;
    this.persistenceMapper = persistenceMapper;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional(readOnly = true)
  public User getUserById(Long id) {
    UserJpaEntity entity = findByIdOrThrow(id);
    return persistenceMapper.toDomain(entity);
  }

  @Transactional(readOnly = true)
  public User getUserByCpf(String cpf) {
    String normalizedCpf = cpf.replace(".", "").replace("-", "");
    UserJpaEntity entity =
        repository
            .findByCpf(normalizedCpf)
            .orElseThrow(() ->
                new ResourceNotFoundException("User with CPF %s was not found.".formatted(cpf)));
    return persistenceMapper.toDomain(entity);
  }

  @Transactional(readOnly = true)
  public User getUserByCnpj(String cnpj) {
    String normalizedCnpj = cnpj.replace(".", "").replace("/", "").replace("-", "");
    UserJpaEntity entity =
        repository
            .findByCnpj(normalizedCnpj)
            .orElseThrow(() ->
                new ResourceNotFoundException("User with CNPJ %s was not found.".formatted(cnpj)));
    return persistenceMapper.toDomain(entity);
  }

  @Transactional(readOnly = true)
  public Page<User> listAll(Pageable pageable) {
    Page<UserJpaEntity> entities = repository.findAll(pageable);
    return persistenceMapper.toDomain(entities);
  }

  @Transactional
  public User create(CreateUserCommand command) {
    LoginUserDetails loginConfiguredWithHash = configurePasswordWithHash(command.login());
    User user =
        User.create(
            command.name(),
            command.cpf(),
            command.cnpj(),
            command.contact(),
            command.address(),
            loginConfiguredWithHash);
    UserJpaEntity saved = repository.save(persistenceMapper.toEntity(user));
    return persistenceMapper.toDomain(saved);
  }

  private LoginUserDetails configurePasswordWithHash(LoginUserDetails loginUserDetails) {
    final var passwordHashed = passwordEncoder.encode(loginUserDetails.password());
    return new LoginUserDetails(loginUserDetails.email(), passwordHashed);
  }

  @Transactional
  public User update(Long id, UpdateUserCommand command) {
    UserJpaEntity entity = findByIdOrThrow(id);
    User user = persistenceMapper.toDomain(entity);
    User updatedUser =
        user.update(
            command.name(), command.cpf(), command.cnpj(), command.contact(), command.address());
    UserJpaEntity saved = repository.saveAndFlush(persistenceMapper.toEntity(updatedUser));
    return persistenceMapper.toDomain(saved);
  }

  private UserJpaEntity findByIdOrThrow(Long id) {
    return repository
        .findById(id)
        .orElseThrow(
            () -> new ResourceNotFoundException("User with ID %d was not found.".formatted(id)));
  }
}
