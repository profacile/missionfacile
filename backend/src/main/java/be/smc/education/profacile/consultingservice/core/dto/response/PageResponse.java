package be.smc.education.profacile.consultingservice.core.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Réponse paginée générique")
public class PageResponse<T> {

    @Schema(description = "Contenu de la page")
    private List<T> content;

    @Schema(description = "Numéro de page (0-indexed)")
    private Integer page;

    @Schema(description = "Taille de la page")
    private Integer size;

    @Schema(description = "Nombre total d'éléments")
    @JsonProperty("total_elements")
    private Long totalElements;

    @Schema(description = "Nombre total de pages")
    @JsonProperty("total_pages")
    private Integer totalPages;

    @Schema(description = "Première page")
    private Boolean first;

    @Schema(description = "Dernière page")
    private Boolean last;

    @Schema(description = "Page vide")
    private Boolean empty;

    @Schema(description = "Nombre d'éléments dans cette page")
    @JsonProperty("number_of_elements")
    private Integer numberOfElements;

    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        return PageResponse.<T>builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .first(page == 0)
                .last(page >= totalPages - 1)
                .empty(content.isEmpty())
                .numberOfElements(content.size())
                .build();
    }

    public boolean hasNext() {
        return !last;
    }

    public boolean hasPrevious() {
        return !first;
    }
}