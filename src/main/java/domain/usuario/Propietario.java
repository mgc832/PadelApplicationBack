package domain.usuario;

import java.util.ArrayList;
import java.util.List;

import domain.club.Club;
import jakarta.persistence.*;

@Entity
@DiscriminatorValue("PROPIETARIO")
public class Propietario extends Usuario {

    @OneToMany(mappedBy = "propietario")
    private List<Club> clubes = new ArrayList<>();

    public List<Club> getClubes() {
        return clubes;
    }

    public void setClubes(List<Club> clubes) {
        this.clubes = clubes;
    }
}
