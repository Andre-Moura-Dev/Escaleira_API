package br.com.escaleira.escaleira_api.repository;

import br.com.escaleira.escaleira_api.entity.UsuarioEntity;
import br.com.escaleira.escaleira_api.enums.TipoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {
    Optional<UsuarioEntity> findByEmail(String email);
    Optional<UsuarioEntity> findByEmailIgnoreCase(String email);
    Optional<UsuarioEntity> findFirstByTipoUsuario(TipoUsuario tipoUsuario);

    boolean existsByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailAndIdUsuarioNot(String email, Long idUsuario);
    boolean existsByEmailIgnoreCaseAndIdUsuarioNot(String email, Long idUsuario);
}
