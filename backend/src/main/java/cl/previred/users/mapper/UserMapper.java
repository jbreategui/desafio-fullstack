package cl.previred.users.mapper;

import cl.previred.users.dto.UserCreateRequest;
import cl.previred.users.dto.UserResponse;
import cl.previred.users.dto.UserUpdateRequest;
import cl.previred.users.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserCreateRequest request) {
        User user = new User();
        applyCommonFields(user, request.nombres(), request.apellidos(), request.rut(),
                request.dv(), request.fechaNacimiento(), request.correoElectronico());
        return user;
    }

    public void updateEntity(User user, UserUpdateRequest request) {
        applyCommonFields(user, request.nombres(), request.apellidos(), request.rut(),
                request.dv(), request.fechaNacimiento(), request.correoElectronico());
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getNombres(),
                user.getApellidos(),
                user.getRut(),
                user.getDv(),
                user.getFechaNacimiento(),
                user.getCorreoElectronico(),
                user.getFechaCreacion(),
                user.getFechaActualizacion()
        );
    }

    private void applyCommonFields(User user, String nombres, String apellidos, Long rut,
                                   String dv, java.time.LocalDate fechaNacimiento, String correo) {
        user.setNombres(nombres.trim());
        user.setApellidos(apellidos.trim());
        user.setRut(rut);
        user.setDv(dv.trim().toUpperCase());
        user.setFechaNacimiento(fechaNacimiento);
        user.setCorreoElectronico(correo.trim().toLowerCase());
    }
}
