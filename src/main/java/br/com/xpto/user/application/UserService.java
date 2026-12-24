package br.com.xpto.user.application;

import br.com.xpto.shared.exception.ImmutableFieldException;
import br.com.xpto.shared.exception.ResourceNotFoundException;
import br.com.xpto.user.domain.User;
import br.com.xpto.user.persistence.UserJpaEntity;
import br.com.xpto.user.persistence.UserJpaPersistenceMapper;
import br.com.xpto.user.persistence.UserJpaRepository;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

  private final UserJpaRepository repository;
  private final UserJpaPersistenceMapper persistenceMapper;

  public UserService(UserJpaRepository repository, UserJpaPersistenceMapper persistenceMapper) {
    this.repository = repository;
    this.persistenceMapper = persistenceMapper;
  }

  @Transactional(readOnly = true)
  public User getUserById(long id) {
    UserJpaEntity entity =
        repository
            .findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("User with ID %d was not found.".formatted(id)));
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

  @Transactional
  public User create(CreateUserCommand command) {
    User user =
        User.createNew(
            command.name(), command.cpf(), command.cnpj(), command.contact(), command.address());
    UserJpaEntity saved = repository.save(persistenceMapper.toEntity(user));
    return persistenceMapper.toDomain(saved);
  }

  @Transactional
  public User update(Long id, CreateUserCommand command) {
    UserJpaEntity entity =
        repository
            .findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("User with ID %d was not found.".formatted(id)));

    if (!Objects.equals(command.cpf(), entity.getCpf())
        || !Objects.equals(command.cnpj(), entity.getCnpj())) {
      throw new ImmutableFieldException("CPF or CNPJ cannot be changed.");
    }

    User user =
        User.update(
            entity.getId(),
            command.name(),
            entity.getCpf(),
            entity.getCnpj(),
            command.contact(),
            command.address(),
            entity.getCreatedAt());

    UserJpaEntity saved = repository.save(persistenceMapper.toEntity(user));
    return persistenceMapper.toDomain(saved);
  }
}
