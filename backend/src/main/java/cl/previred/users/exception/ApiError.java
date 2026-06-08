package cl.previred.users.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "ApiError", description = "Respuesta estándar de error")
public record ApiError(

        @Schema(description = "Momento en que ocurrió el error")
        LocalDateTime timestamp,

        @Schema(description = "Código HTTP", example = "400")
        int status,

        @Schema(description = "Descripción corta del error", example = "Solicitud inválida")
        String error,

        @Schema(description = "Detalle del error", example = "El RUT ya se encuentra registrado")
        String message,

        @Schema(description = "Errores de validación por campo", nullable = true)
        Map<String, String> fieldErrors
) {

    public static ApiError of(int status, String error, String message) {
        return new ApiError(LocalDateTime.now(), status, error, message, null);
    }

    public static ApiError validation(int status, String error, String message, Map<String, String> fieldErrors) {
        return new ApiError(LocalDateTime.now(), status, error, message, fieldErrors);
    }
}
