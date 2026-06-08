package cl.previred.users.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(name = "UserResponse", description = "Representación de un usuario")
public record UserResponse(

        @Schema(description = "Identificador único", example = "1")
        Long id,

        @Schema(description = "Nombres del usuario", example = "María José")
        String nombres,

        @Schema(description = "Apellidos del usuario", example = "Pérez Soto")
        String apellidos,

        @Schema(description = "RUT sin dígito verificador", example = "12345678")
        Long rut,

        @Schema(description = "Dígito verificador del RUT", example = "5")
        String dv,

        @Schema(description = "Fecha de nacimiento", example = "1990-05-21", type = "string", format = "date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate fechaNacimiento,

        @Schema(description = "Correo electrónico", example = "maria.perez@correo.cl")
        String correoElectronico,

        @Schema(description = "Fecha de creación del registro")
        LocalDateTime fechaCreacion,

        @Schema(description = "Fecha de última actualización del registro", nullable = true)
        LocalDateTime fechaActualizacion
) {
}
