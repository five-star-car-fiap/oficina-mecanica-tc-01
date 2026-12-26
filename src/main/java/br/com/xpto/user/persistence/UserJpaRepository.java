package br.com.xpto.user.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {
  Optional<UserJpaEntity> findByCpf(String cpf);

  Optional<UserJpaEntity> findByCnpj(String cnpj);
}
