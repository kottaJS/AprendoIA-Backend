package cl.duoc.aprendoia.usuarios.repository;

import cl.duoc.aprendoia.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    Optional<Usuario> findByAliasIgnoreCase(String alias);

    boolean existsByEmailIgnoreCase(String email);

    List<Usuario> findAllByOrderByPuntajeDesc();
}
