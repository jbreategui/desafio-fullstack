package cl.previred.users.service;

import cl.previred.users.dto.PageResponse;
import cl.previred.users.dto.UserCreateRequest;
import cl.previred.users.dto.UserResponse;
import cl.previred.users.dto.UserUpdateRequest;
import cl.previred.users.entity.User;
import cl.previred.users.exception.DuplicateFieldException;
import cl.previred.users.exception.UserNotFoundException;
import cl.previred.users.mapper.UserMapper;
import cl.previred.users.repository.UserRepository;
import cl.previred.users.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
        userService = new UserServiceImpl(userRepository, userMapper, passwordEncoder);
    }

    private UserCreateRequest createRequest() {
        return new UserCreateRequest("María", "Pérez", 12345678L, "5",
                LocalDate.of(1990, 5, 21), "maria@correo.cl", "Secreta123");
    }

    private UserUpdateRequest updateRequest(String contrasena) {
        return new UserUpdateRequest("María Editada", "Pérez", 12345678L, "5",
                LocalDate.of(1990, 5, 21), "maria@correo.cl", contrasena);
    }

    @Test
    @DisplayName("findAll: retorna página con metadatos y filtro aplicado")
    void findAllRetornaPagina() {
        User existente = userMapper.toEntity(createRequest());
        existente.setId(1L);
        when(userRepository.search(eq("maría"), eq("maría"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(existente), PageRequest.of(0, 10), 1));

        PageResponse<UserResponse> page = userService.findAll("maría", PageRequest.of(0, 10));

        assertThat(page.content()).hasSize(1);
        assertThat(page.totalElements()).isEqualTo(1);
        assertThat(page.first()).isTrue();
    }

    @Test
    @DisplayName("findAll: traduce search null a cadena vacía")
    void findAllConSearchNull() {
        when(userRepository.search(eq(""), eq(""), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        PageResponse<UserResponse> page = userService.findAll(null, PageRequest.of(0, 10));

        assertThat(page.totalElements()).isZero();
        verify(userRepository).search(eq(""), eq(""), any(Pageable.class));
    }

    @Test
    @DisplayName("findAll: normaliza el RUT quitando puntos, guión y espacios")
    void findAllNormalizaRut() {
        when(userRepository.search(eq("11.223.344-K"), eq("11223344K"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        userService.findAll("11.223.344-K", PageRequest.of(0, 10));

        verify(userRepository).search(eq("11.223.344-K"), eq("11223344K"), any(Pageable.class));
    }

    @Test
    @DisplayName("create: hashea la contraseña y persiste el usuario")
    void createHasheaContrasena() {
        when(userRepository.existsByRut(12345678L)).thenReturn(false);
        when(userRepository.existsByCorreoElectronicoIgnoreCase("maria@correo.cl")).thenReturn(false);
        when(passwordEncoder.encode("Secreta123")).thenReturn("$hash$");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserResponse response = userService.create(createRequest());

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.correoElectronico()).isEqualTo("maria@correo.cl");
        verify(passwordEncoder).encode("Secreta123");
    }

    @Test
    @DisplayName("create: rechaza RUT duplicado con DuplicateFieldException")
    void createRechazaRutDuplicado() {
        when(userRepository.existsByRut(12345678L)).thenReturn(true);

        assertThatThrownBy(() -> userService.create(createRequest()))
                .isInstanceOf(DuplicateFieldException.class)
                .hasMessageContaining("RUT");
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("create: rechaza correo duplicado con DuplicateFieldException")
    void createRechazaCorreoDuplicado() {
        when(userRepository.existsByRut(12345678L)).thenReturn(false);
        when(userRepository.existsByCorreoElectronicoIgnoreCase("maria@correo.cl")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(createRequest()))
                .isInstanceOf(DuplicateFieldException.class)
                .hasMessageContaining("correo");
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("findById: lanza UserNotFoundException si no existe")
    void findByIdNoExiste() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(99L))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("update: conserva la contraseña actual si no se envía una nueva")
    void updateConservaContrasena() {
        User existente = userMapper.toEntity(createRequest());
        existente.setId(1L);
        existente.setContrasena("$hashOriginal$");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(userRepository.existsByRutAndIdNot(12345678L, 1L)).thenReturn(false);
        when(userRepository.existsByCorreoElectronicoIgnoreCaseAndIdNot("maria@correo.cl", 1L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.update(1L, updateRequest(null));

        assertThat(existente.getContrasena()).isEqualTo("$hashOriginal$");
        assertThat(existente.getNombres()).isEqualTo("María Editada");
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    @DisplayName("update: hashea la nueva contraseña cuando se envía")
    void updateActualizaContrasena() {
        User existente = userMapper.toEntity(createRequest());
        existente.setId(1L);
        existente.setContrasena("$hashOriginal$");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(userRepository.existsByRutAndIdNot(12345678L, 1L)).thenReturn(false);
        when(userRepository.existsByCorreoElectronicoIgnoreCaseAndIdNot("maria@correo.cl", 1L)).thenReturn(false);
        when(passwordEncoder.encode("NuevaClave1")).thenReturn("$hashNuevo$");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.update(1L, updateRequest("NuevaClave1"));

        assertThat(existente.getContrasena()).isEqualTo("$hashNuevo$");
    }

    @Test
    @DisplayName("delete: elimina el usuario cuando existe")
    void deleteEliminaUsuario() {
        User existente = userMapper.toEntity(createRequest());
        existente.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existente));

        userService.delete(1L);

        verify(userRepository).delete(existente);
    }

    @Test
    @DisplayName("delete: lanza UserNotFoundException si no existe")
    void deleteNoExiste() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.delete(99L))
                .isInstanceOf(UserNotFoundException.class);
        verify(userRepository, never()).delete(any());
    }
}
