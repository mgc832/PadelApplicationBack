package web.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.auth.AuthService;
import service.usuario.UsuarioService;
import web.dto.auth.LoginRequestDto;
import web.dto.auth.LoginResponseDto;
import web.dto.auth.RegisterUsuarioRequestDto;
import web.dto.auth.UsuarioResponseDto;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final AuthService authService;

    public AuthController(UsuarioService usuarioService,
                          AuthService authService) {
        this.usuarioService = usuarioService;
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponseDto> register(@RequestBody RegisterUsuarioRequestDto request) {
        return ResponseEntity.ok(usuarioService.registrarUsuario(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
