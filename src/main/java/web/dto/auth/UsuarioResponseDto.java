package web.dto.auth;

public class UsuarioResponseDto {

    private Long id;
    private String nombre;
    private String apellidos;
    private String email;
    private String tipoUsuario; // "JUGADOR" o "PROPIETARIO"

    public UsuarioResponseDto() {}

    public UsuarioResponseDto(Long id, String nombre, String apellidos,
                              String email, String tipoUsuario) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.tipoUsuario = tipoUsuario;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTipoUsuario() { return tipoUsuario; }
    public void setTipoUsuario(String tipoUsuario) { this.tipoUsuario = tipoUsuario; }
}
