package service.usuario;


import web.dto.auth.RegisterUsuarioRequestDto;
import web.dto.auth.UsuarioResponseDto;

public interface UsuarioService {

    UsuarioResponseDto registrarUsuario(RegisterUsuarioRequestDto request);
}
