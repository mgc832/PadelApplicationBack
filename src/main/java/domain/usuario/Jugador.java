package domain.usuario;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("JUGADOR")
public class Jugador extends Usuario {
    // En el futuro: nivel, reservas, etc.
}
