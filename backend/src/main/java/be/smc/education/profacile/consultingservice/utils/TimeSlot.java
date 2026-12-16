/*
package be.smc.education.profacile.consultingservice.utils;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

*/
/**
 * Classe utilitaire pour représenter un créneau horaire disponible.
 * Utilisée pour les réponses API et la logique métier.
 *//*

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSlot {
    
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private CourseFormat locationType;
    private boolean isSpecific; // true si provient d'une SpecificAvailability
    private Long availabilityId; // ID de la disponibilité source
    private boolean isReserved;
    
    */
/**
     * Crée un TimeSlot à partir d'une GeneralAvailability pour une date donnée.
     *//*

    public static TimeSlot fromGeneralAvailability(GeneralAvailability availability, java.time.LocalDate date) {
        return TimeSlot.builder()
                .startTime(date.atTime(availability.getStartTime()))
                .endTime(date.atTime(availability.getEndTime()))
                .locationType(availability.getLocationType())
                .availabilityId(availability.getId())
                .isSpecific(false)
                .isReserved(false)
                .build();
    }
    
    */
/**
     * Crée un TimeSlot à partir d'une SpecificAvailability.
     *//*

    public static TimeSlot fromSpecificAvailability(SpecificAvailability availability) {
        return TimeSlot.builder()
                .startTime(availability.getStartTime())
                .endTime(availability.getEndTime())
                .locationType(availability.getLocationType())
                .availabilityId(availability.getId())
                .isSpecific(true)
                .isReserved(availability.isReserved())
                .build();
    }
    
    */
/**
     * Vérifie si ce créneau chevauche avec un autre.
     *//*

    public boolean overlaps(TimeSlot other) {
        return !(this.endTime.compareTo(other.startTime) <= 0 ||
                this.startTime.compareTo(other.endTime) >= 0);
    }
    
    */
/**
     * Vérifie si le créneau est dans le futur.
     *//*

    public boolean isFuture() {
        return startTime.isAfter(LocalDateTime.now());
    }
    
    */
/**
     * Calcule la durée du créneau en minutes.
     *//*

    public long getDurationInMinutes() {
        return java.time.Duration.between(startTime, endTime).toMinutes();
    }
}*/
