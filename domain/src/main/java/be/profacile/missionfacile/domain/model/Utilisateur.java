package be.profacile.missionfacile.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "utilisateur")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Utilisateur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    public Long getId() { return id; }
    @Column(name = "email", nullable = false, unique = true)
    private String email;
    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse;
    @Column(name = "date_inscription", nullable = false)
    private LocalDateTime dateInscription;
    public Utilisateur() { }
    public String getEmail() { return email; }
    public void setEmail(String value) { this.email = value; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String value) { this.motDePasse = value; }
    public LocalDateTime getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDateTime value) { this.dateInscription = value; }
}
