import domain.usuario.Credenciales;
import domain.usuario.Jugador;
import domain.usuario.Propietario;
import domain.usuario.Usuario;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import repository.CredencialesRepository;
import repository.UsuarioRepository;
import service.usuario.UsuarioServiceImpl;
import web.dto.auth.RegisterUsuarioRequestDto;
import web.dto.auth.UsuarioResponseDto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class UsuarioServiceImplTest {

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final CredencialesRepository credencialesRepository = mock(CredencialesRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

    private final UsuarioServiceImpl usuarioService =
            new UsuarioServiceImpl(usuarioRepository, credencialesRepository, passwordEncoder);

    @Test
    void registrarUsuario_creaJugador_cuandoEmailNoExiste() throws Exception {
        RegisterUsuarioRequestDto request = new RegisterUsuarioRequestDto();
        request.setNombre("Miguel");
        request.setApellidos("García");
        request.setEmail("miguel@example.com");
        request.setDni("12345678A");
        request.setTelefono("600000000");
        request.setTipoUsuario("JUGADOR");
        request.setPassword("passwordSegura");

        when(usuarioRepository.existsByEmail("miguel@example.com")).thenReturn(false);
        when(passwordEncoder.encode("passwordSegura")).thenReturn("HASH");

        Jugador saved = new Jugador();
        saved.setNombre("Miguel");
        saved.setApellidos("García");
        saved.setEmail("miguel@example.com");

        var idField = Usuario.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(saved, 1L);

        when(usuarioRepository.save(any(Usuario.class))).thenReturn(saved);

        UsuarioResponseDto response = usuarioService.registrarUsuario(request);

        // verificamos qué se guardó en usuarioRepository
        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(usuarioCaptor.capture());
        Usuario usuarioGuardado = usuarioCaptor.getValue();

        assertThat(usuarioGuardado).isInstanceOf(Jugador.class);
        assertThat(usuarioGuardado.getEmail()).isEqualTo("miguel@example.com");

        // verificamos que se guardan credenciales correctamente
        ArgumentCaptor<Credenciales> credCaptor = ArgumentCaptor.forClass(Credenciales.class);
        verify(credencialesRepository).save(credCaptor.capture());
        Credenciales credGuardada = credCaptor.getValue();

        assertThat(credGuardada.getUsuario()).isEqualTo(saved);
        assertThat(credGuardada.getPasswordHash()).isEqualTo("HASH");

        // verificamos el DTO devuelto
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("miguel@example.com");
        assertThat(response.getTipoUsuario()).isEqualTo("JUGADOR");
    }

    @Test
    void registrarUsuario_creaPropietario_cuandoTipoEsPropietario() throws Exception {
        RegisterUsuarioRequestDto request = new RegisterUsuarioRequestDto();
        request.setNombre("Laura");
        request.setApellidos("Pérez");
        request.setEmail("laura@example.com");
        request.setTipoUsuario("PROPIETARIO");
        request.setPassword("password");

        when(usuarioRepository.existsByEmail("laura@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("HASH2");

        Propietario saved = new Propietario();
        saved.setNombre("Laura");
        saved.setApellidos("Pérez");
        saved.setEmail("laura@example.com");

        var idField = Usuario.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(saved, 10L);

        when(usuarioRepository.save(any(Usuario.class))).thenReturn(saved);

        UsuarioResponseDto response = usuarioService.registrarUsuario(request);

        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(usuarioCaptor.capture());
        Usuario usuarioGuardado = usuarioCaptor.getValue();

        assertThat(usuarioGuardado).isInstanceOf(Propietario.class);
        assertThat(response.getTipoUsuario()).isEqualTo("PROPIETARIO");
        assertThat(response.getEmail()).isEqualTo("laura@example.com");
    }

    @Test
    void registrarUsuario_lanzaExcepcion_siEmailYaExiste() {
        RegisterUsuarioRequestDto request = new RegisterUsuarioRequestDto();
        request.setNombre("Miguel");
        request.setApellidos("García");
        request.setEmail("miguel@example.com");
        request.setTipoUsuario("JUGADOR");
        request.setPassword("password");

        when(usuarioRepository.existsByEmail("miguel@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(request));

        verify(usuarioRepository, never()).save(any());
        verify(credencialesRepository, never()).save(any());
    }

    @Test
    void registrarUsuario_lanzaExcepcion_siTipoUsuarioEsInvalido() {
        RegisterUsuarioRequestDto request = new RegisterUsuarioRequestDto();
        request.setNombre("Miguel");
        request.setApellidos("García");
        request.setEmail("miguel@example.com");
        request.setTipoUsuario("ADMIN");
        request.setPassword("password");

        when(usuarioRepository.existsByEmail("miguel@example.com")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(request));

        verify(usuarioRepository, never()).save(any());
        verify(credencialesRepository, never()).save(any());
    }
}
