package be.profacile.missionfacile.domain.support;

import be.profacile.missionfacile.domain.model.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Fixtures fictives et vérification des effets, sans implémenter les services. */
public final class ExerciceFixtures {
    private ExerciceFixtures() {
    }
    public static final String EMAIL="compte@example.invalid";
    public static <T> T id(T entity,long value) {
        try {
            Class<?> type=entity.getClass();
            while(type!=null){
                try{
                    var f=type.getDeclaredField("id");
                    f.setAccessible(true);
                    f.set(entity,value);
                    return entity;
                }
                catch(NoSuchFieldException e){
                    type=type.getSuperclass();
                }
            }
            throw new IllegalStateException("Identifiant absent");
        }
        catch(IllegalAccessException e){
            throw new IllegalStateException(e);
        }
    }
    public static <T> void echo(org.springframework.data.jpa.repository.JpaRepository<T,Long> repo) {
        when(repo.save(any())).thenAnswer(i->i.getArgument(0));
        when(repo.saveAndFlush(any())).thenAnswer(i->i.getArgument(0));
    }
    public static void sansEcriture(Object repo) {
        assertFalse(mockingDetails(repo).getInvocations().stream().anyMatch(i->i.getMethod().getName().startsWith("save")||i.getMethod().getName().startsWith("delete")),"Un refus ne doit pas écrire en base");
    }
    public static void avecEcriture(Object repo) {
        assertTrue(mockingDetails(repo).getInvocations().stream().anyMatch(i->i.getMethod().getName().startsWith("save")),"L’action doit être persistée");
    }
    public static Entreprise entreprise(){
        var e=id(new Entreprise(),10);
        e.setEmail(EMAIL);
        e.setNom("Entreprise fictive");
        e.setNumeroTva("TVA-FICTIVE");
        e.setSecteur("IT");
        return e;
    }
    public static Consultant consultant(){
        var c=id(new Consultant(),20);
        c.setEmail(EMAIL);
        c.setNom("Exemple");
        c.setPrenom("Consultant");
        c.setTjm(BigDecimal.TEN);
        c.setDisponibleLe(LocalDate.now());
        return c;
    }
    public static Offre offre(){
        var o=id(new Offre("Mission fictive", "Description", "Lieu", 10, BigDecimal.TEN, entreprise()),1);
        o.setTitre("Mission fictive");
        o.setDescription("Description");
        o.setLieu("Bruxelles");
        o.setDureeJours(10);
        o.setTjmMax(BigDecimal.TEN);
        o.setStatut(StatutOffre.BROUILLON);
        o.setEntreprise(entreprise());
        var c=id(new Competence("Java"),2);
        c.setLibelle("Java");
        o.getCompetences().add(c);
        return o;
    }
}
