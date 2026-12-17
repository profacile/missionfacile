package be.smc.education.profacile.consultingservice.core.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Réponse API générique")
public class ApiResponse<T> {

    @Schema(description = "Succès de l'opération")
    private Boolean success;

    @Schema(description = "Message de statut")
    private String message;

    @Schema(description = "Données de la réponse")
    private T data;

    @Schema(description = "Code d'erreur (si applicable)")
    @JsonProperty("error_code")
    private String errorCode;

    @Schema(description = "Détails de l'erreur (si applicable)")
    @JsonProperty("error_details")
    private Object errorDetails; // Changé de String à Object

    @Schema(description = "Timestamp de la réponse")
    private LocalDateTime timestamp;

    @Schema(description = "Chemin de la requête")
    private String path;

    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Opération réussie");
    }

    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return error(message, null);
    }

    // Nouvelle méthode pour les erreurs avec détails
    public static <T> ApiResponse<T> error(String message, String errorCode, Object errorDetails) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .errorDetails(errorDetails)
                .timestamp(LocalDateTime.now())
                .build();
    }
}