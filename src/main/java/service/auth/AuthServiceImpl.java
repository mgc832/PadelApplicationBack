package service.auth;
import domain.usuario.Credenciales;
import domain.usuario.Jugador;
import domain.usuario.Propietario;
import domain.usuario.Usuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import repository.CredencialesRepository;
import repository.UsuarioRepository;
import web.dto.auth.LoginRequestDto;
import web.dto.auth.LoginResponseDto;

@Service
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final CredencialesRepository credencialesRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UsuarioRepository usuarioRepository,
                           CredencialesRepository credencialesRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.credencialesRepository = credencialesRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponseDto login(LoginRequestDto request) {

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales incorrectas"));

        Credenciales credenciales = credencialesRepository.findByUsuario(usuario)
                .orElseThrow(() -> new IllegalArgumentException("Credenciales incorrectas"));

        if (!passwordEncoder.matches(request.getPassword(), credenciales.getPasswordHash())) {
            throw new IllegalArgumentException("Credenciales incorrectas");
        }

        String tipo = obtenerTipoUsuario(usuario);

        String token = jwtService.generateToken(usuario.getEmail(), tipo);

        return new LoginResponseDto(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getEmail(),
                tipo,
                token
        );
    }

    private String obtenerTipoUsuario(Usuario usuario) {
        if (usuario instanceof Jugador) {
            return "JUGADOR";
        } else if (usuario instanceof Propietario) {
            return "PROPIETARIO";
        }
        return "USUARIO";
    }
}
