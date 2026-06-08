package cl.previred.users.dto;

import cl.previred.users.validation.ValidRut;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@ValidRut
@Schema(name = "UserCreateRequest", description = "Datos para registrar un nuevo usuario")
public record UserCreateRequest(

        @Schema(description = "Nombres del usuario", example = "María José")
        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 100, message = "Los nombres no pueden superar los 100 caracteres")
        String nombres,

        @Schema(description = "Apellidos del usuario", example = "Pérez Soto")
        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
        String apellidos,

        @Schema(description = "RUT sin dígito verificador ni puntos", example = "12345678")
        @NotNull(message = "El RUT es obligatorio")
        @Positive(message = "El RUT debe ser un número positivo")
        Long rut,

        @Schema(description = "Dígito verificador del RUT (0-9 o K)", example = "5")
        @NotBlank(message = "El dígito verificador es obligatorio")
        @Pattern(regexp = "^[0-9kK]$", message = "El dígito verificador debe ser un dígito o la letra K")
        String dv,

        @Schema(description = "Fecha de nacimiento (yyyy-MM-dd)", example = "1990-05-21", type = "string", format = "date")
        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate fechaNacimiento,

        @Schema(description = "Correo electrónico único", example = "maria.perez@correo.cl")
        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El correo electrónico no tiene un formato válido")
        @Size(max = 150, message = "El correo electrónico no puede superar los 150 caracteres")
        String correoElectronico,

        @Schema(description = "Contraseña (mínimo 8 caracteres, una mayúscula, una minúscula y un número)", example = "Secreta123")
        @NotBlank(message = "La contraseña es obligatoria")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
                message = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número")
        String contrasena
) implements RutHolder {
}
