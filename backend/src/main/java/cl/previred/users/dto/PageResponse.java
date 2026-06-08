package cl.previred.users.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(name = "PageResponse", description = "Página de resultados")
public record PageResponse<T>(

        @Schema(description = "Elementos de la página actual")
        List<T> content,

        @Schema(description = "Número de página (base 0)", example = "0")
        int page,

        @Schema(description = "Tamaño de página", example = "10")
        int size,

        @Schema(description = "Total de elementos", example = "25")
        long totalElements,

        @Schema(description = "Total de páginas", example = "3")
        int totalPages,

        @Schema(description = "Es la primera página")
        boolean first,

        @Schema(description = "Es la última página")
        boolean last
) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
