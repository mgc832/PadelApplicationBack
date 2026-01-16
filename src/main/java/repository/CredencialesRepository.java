package repository;

import domain.usuario.Credenciales;
import domain.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CredencialesRepository extends JpaRepository<Credenciales, Long> {

    Optional<Credenciales> findByUsuario(Usuario usuario);
}