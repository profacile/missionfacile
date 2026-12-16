/*
package be.smc.education.profacile.consultingservice.utils;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

*/
/**
 * Classe utilitaire pour la gestion des disponibilités.
 *//*

public class AvailabilityUtils {
    
    */
/**
     * Trouve tous les créneaux disponibles pour un enseignant sur une période donnée.
     * 
     * @param teacher L'enseignant
     * @param startDate Date de début
     * @param endDate Date de fin
     * @param locationType Type de lieu (optionnel)
     * @param minDurationMinutes Durée minimum en minutes
     * @return Liste des créneaux disponibles
     *//*

    public static List<TimeSlot> findAvailableSlots(Teacher teacher,
                                                    LocalDate startDate,
                                                    LocalDate endDate,
                                                    CourseFormat locationType,
                                                    int minDurationMinutes) {
        List<TimeSlot> allSlots = teacher.getAvailableSlotsForDate(startDate);
        
        return allSlots.stream()
                .filter(slot -> slot.isFuture())
                .filter(slot -> slot.getDurationInMinutes() >= minDurationMinutes)
                .filter(slot -> locationType == null || slot.getLocationType() == locationType)
                .filter(slot -> !slot.isReserved())
                .collect(Collectors.toList());
    }
    
    */
/**
     * Vérifie si un enseignant est disponible pour un créneau spécifique.
     * 
     * @param teacher L'enseignant
     * @param startTime Heure de début souhaitée
     * @param endTime Heure de fin souhaitée
     * @param locationType Type de lieu
     * @return true si disponible
     *//*

    public static boolean isTeacherAvailable(Teacher teacher,
                                           LocalDateTime startTime,
                                           LocalDateTime endTime,
                                           CourseFormat locationType) {
        // Vérifier que l'enseignant accepte ce type de lieu
        if (!teacher.acceptsTeachingLocation(locationType)) {
            return false;
        }
        
        return teacher.isAvailableAt(startTime, endTime);
    }
    
    */
/**
     * Trouve les enseignants disponibles pour un créneau donné.
     * 
     * @param teachers Liste des enseignants à vérifier
     * @param startTime Heure de début
     * @param endTime Heure de fin
     * @param locationType Type de lieu
     * @return Liste des enseignants disponibles
     *//*

    public static List<Teacher> findAvailableTeachers(List<Teacher> teachers,
                                                     LocalDateTime startTime,
                                                     LocalDateTime endTime,
                                                     CourseFormat locationType) {
        return teachers.stream()
                .filter(teacher -> !teacher.isOnPause())
                .filter(teacher -> isTeacherAvailable(teacher, startTime, endTime, locationType))
                .collect(Collectors.toList());
    }
    
    */
/**
     * Calcule le prochain créneau disponible pour un enseignant.
     * 
     * @param teacher L'enseignant
     * @param fromDate Date à partir de laquelle chercher
     * @param durationMinutes Durée souhaitée en minutes
     * @return Le prochain créneau disponible ou null
     *//*

    public static TimeSlot getNextAvailableSlot(Teacher teacher, 
                                               LocalDate fromDate, 
                                               int durationMinutes) {
        // Chercher sur les 30 prochains jours
        for (int i = 0; i < 30; i++) {
            LocalDate checkDate = fromDate.plusDays(i);
            List<TimeSlot> slots = teacher.getAvailableSlotsForDate(checkDate);
            
            TimeSlot suitable = slots.stream()
                    .filter(slot -> slot.getDurationInMinutes() >= durationMinutes)
                    .filter(slot -> !slot.isReserved())
                    .filter(slot -> slot.isFuture())
                    .findFirst()
                    .orElse(null);
                    
            if (suitable != null) {
                return suitable;
            }
        }
        
        return null;
    }
}*/
