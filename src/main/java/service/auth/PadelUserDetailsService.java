package service.auth;

import domain.usuario.Credenciales;
import domain.usuario.Jugador;
import domain.usuario.Propietario;
import domain.usuario.Usuario;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import repository.CredencialesRepository;
import repository.UsuarioRepository;

@Service
public class PadelUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final CredencialesRepository credencialesRepository;

    public PadelUserDetailsService(UsuarioRepository usuarioRepository,
                                   CredencialesRepository credencialesRepository) {
        this.usuarioRepository = usuarioRepository;
        this.credencialesRepository = credencialesRepository;
    }

    /**
     * Spring Security llama a este método pasando el "username".
     * En nuestro caso, el username es el email del usuario.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("No existe usuario con email " + email));

        Credenciales credenciales = credencialesRepository.findByUsuario(usuario)
                .orElseThrow(() -> new UsernameNotFoundException("No hay credenciales para el usuario " + email));

        String rol;
        if (usuario instanceof Propietario) {
            rol = "PROPIETARIO";
        } else if (usuario instanceof Jugador) {
            rol = "JUGADOR";
        } else {
            rol = "USUARIO";
        }

        return User.withUsername(usuario.getEmail())
                .password(credenciales.getPasswordHash())
                .roles(rol) // Spring convierte a ROLE_JUGADOR, ROLE_PROPIETARIO, etc.
                .build();
    }
}
