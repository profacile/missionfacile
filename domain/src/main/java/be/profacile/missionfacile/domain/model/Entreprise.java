package be.profacile.missionfacile.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "entreprise")
public class Entreprise extends Utilisateur {

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "numero_tva", nullable = false, unique = true)
    private String numeroTva;

    @Column(name = "secteur", nullable = false)
    private String secteur;

    public Entreprise() {}

    public Entreprise(
            String email,
            String motDePasse,
            LocalDateTime dateInscription,
            String nom,
            String numeroTva,
            String secteur) {
        super(email, motDePasse, dateInscription);
        this.nom = nom;
        this.numeroTva = numeroTva;
        this.secteur = secteur;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getNumeroTva() {
        return numeroTva;
    }

    public void setNumeroTva(String numeroTva) {
        this.numeroTva = numeroTva;
    }

    public String getSecteur() {
        return secteur;
    }

    public void setSecteur(String secteur) {
        this.secteur = secteur;
    }
}
