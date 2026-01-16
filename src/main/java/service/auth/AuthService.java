package service.auth;


import web.dto.auth.LoginRequestDto;
import web.dto.auth.LoginResponseDto;

public interface AuthService {

    LoginResponseDto login(LoginRequestDto request);
}
