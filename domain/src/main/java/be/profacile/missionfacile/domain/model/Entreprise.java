package be.profacile.missionfacile.domain.model;

import jakarta.persistence.*;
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
    public Entreprise() { }
    public String getNom() { return nom; }
    public void setNom(String value) { this.nom = value; }
    public String getNumeroTva() { return numeroTva; }
    public void setNumeroTva(String value) { this.numeroTva = value; }
    public String getSecteur() { return secteur; }
    public void setSecteur(String value) { this.secteur = value; }
}
