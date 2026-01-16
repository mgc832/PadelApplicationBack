package domain.usuario;

import jakarta.persistence.*;

@Entity
@Table(
        name = "credenciales",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_credenciales_usuario", columnNames = "usuario_id")
        }
)
public class Credenciales {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    public Credenciales() {}

    public Credenciales(Usuario usuario, String passwordHash) {
        this.usuario = usuario;
        this.passwordHash = passwordHash;
    }

    public Long getId() { return id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
}
