package be.smc.education.profacile.consultingservice.core.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Réponse d'erreur détaillée")
public class ErrorResponse {

    @Schema(description = "Code de statut HTTP")
    private Integer status;

    @Schema(description = "Type d'erreur")
    private String error;

    @Schema(description = "Message principal")
    private String message;

    @Schema(description = "Chemin de la requête")
    private String path;

    @Schema(description = "Timestamp de l'erreur")
    private LocalDateTime timestamp;

    @Schema(description = "ID de trace pour le debugging")
    @JsonProperty("trace_id")
    private String traceId;

    @Schema(description = "Erreurs de validation détaillées")
    @JsonProperty("validation_errors")
    private List<ValidationError> validationErrors;

    @Data
    @Builder
    @Schema(description = "Erreur de validation sur un champ")
    public static class ValidationError {

        @Schema(description = "Nom du champ en erreur")
        private String field;

        @Schema(description = "Valeur rejetée")
        @JsonProperty("rejected_value")
        private Object rejectedValue;

        @Schema(description = "Message d'erreur")
        private String message;

        @Schema(description = "Code d'erreur spécifique")
        private String code;
    }
}