package be.profacile.missionfacile.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "gestionnaire")
public class Gestionnaire extends Utilisateur {
    public Gestionnaire() { }
}
