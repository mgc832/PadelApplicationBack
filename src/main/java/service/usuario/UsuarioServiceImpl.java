package service.usuario;


import domain.usuario.Credenciales;
import domain.usuario.Jugador;
import domain.usuario.Propietario;
import domain.usuario.Usuario;
import repository.CredencialesRepository;
import repository.UsuarioRepository;
import web.dto.auth.RegisterUsuarioRequestDto;
import web.dto.auth.UsuarioResponseDto;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final CredencialesRepository credencialesRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              CredencialesRepository credencialesRepository,
                              PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.credencialesRepository = credencialesRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UsuarioResponseDto registrarUsuario(RegisterUsuarioRequestDto request) {

        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese email");
        }

        Usuario usuario = crearUsuarioSegunTipo(request.getTipoUsuario());

        usuario.setNombre(request.getNombre());
        usuario.setApellidos(request.getApellidos());
        usuario.setEmail(request.getEmail());
        usuario.setDni(request.getDni());
        usuario.setTelefono(request.getTelefono());
        usuario.setActivo(true);

        Usuario saved = usuarioRepository.save(usuario);

        String hash = passwordEncoder.encode(request.getPassword());
        Credenciales credenciales = new Credenciales(saved, hash);
        credencialesRepository.save(credenciales);

        String tipo = obtenerTipoUsuario(saved);

        return new UsuarioResponseDto(
                saved.getId(),
                saved.getNombre(),
                saved.getApellidos(),
                saved.getEmail(),
                tipo
        );
    }

    private Usuario crearUsuarioSegunTipo(String tipoUsuario) {
        if ("JUGADOR".equalsIgnoreCase(tipoUsuario)) {
            return new Jugador();
        } else if ("PROPIETARIO".equalsIgnoreCase(tipoUsuario)) {
            return new Propietario();
        }
        throw new IllegalArgumentException("Tipo de usuario no válido: " + tipoUsuario);
    }

    private String obtenerTipoUsuario(Usuario usuario) {
        if (usuario instanceof Jugador) {
            return "JUGADOR";
        } else if (usuario instanceof Propietario) {
            return "PROPIETARIO";
        }
        return "DESCONOCIDO";
    }
}
