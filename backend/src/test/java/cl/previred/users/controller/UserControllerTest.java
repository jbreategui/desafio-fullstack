package cl.previred.users.controller;

import cl.previred.users.dto.PageResponse;
import cl.previred.users.dto.UserCreateRequest;
import cl.previred.users.dto.UserResponse;
import cl.previred.users.exception.UserNotFoundException;
import cl.previred.users.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    private UserResponse sampleResponse() {
        return new UserResponse(1L, "María", "Pérez", 12345678L, "5",
                LocalDate.of(1990, 5, 21), "maria@correo.cl",
                LocalDateTime.of(2026, 1, 1, 10, 0), null);
    }

    @Test
    @DisplayName("GET /api/v1/users responde 200 con la página de usuarios")
    void listarUsuarios() throws Exception {
        PageResponse<UserResponse> pageResponse =
                new PageResponse<>(List.of(sampleResponse()), 0, 10, 1, 1, true, true);
        when(userService.findAll(isNull(), any(Pageable.class))).thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].correoElectronico").value("maria@correo.cl"))
                .andExpect(jsonPath("$.content[0].contrasena").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/users con search y paginación responde 200")
    void listarUsuariosConFiltro() throws Exception {
        PageResponse<UserResponse> pageResponse =
                new PageResponse<>(List.of(sampleResponse()), 0, 5, 1, 1, true, true);
        when(userService.findAll(any(String.class), any(Pageable.class))).thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/users")
                        .param("page", "0")
                        .param("size", "5")
                        .param("search", "maría")
                        .param("sort", "nombres,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nombres").value("María"))
                .andExpect(jsonPath("$.size").value(5));
    }

    @Test
    @DisplayName("GET /api/v1/users/{id} responde 404 si no existe")
    void buscarUsuarioNoExiste() throws Exception {
        when(userService.findById(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(get("/api/v1/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("POST /api/v1/users responde 201 con Location")
    void crearUsuario() throws Exception {
        UserCreateRequest request = new UserCreateRequest("María", "Pérez", 12345678L, "5",
                LocalDate.of(1990, 5, 21), "maria@correo.cl", "Secreta123");
        when(userService.create(any(UserCreateRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /api/v1/users responde 400 con errores de validación por campo")
    void crearUsuarioInvalido() throws Exception {
        UserCreateRequest request = new UserCreateRequest("", "Pérez", 12345678L, "9",
                LocalDate.of(1990, 5, 21), "no-es-correo", "corta");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nombres").exists())
                .andExpect(jsonPath("$.fieldErrors.dv").exists())
                .andExpect(jsonPath("$.fieldErrors.correoElectronico").exists())
                .andExpect(jsonPath("$.fieldErrors.contrasena").exists());
    }

    @Test
    @DisplayName("DELETE /api/v1/users/{id} responde 204")
    void eliminarUsuario() throws Exception {
        mockMvc.perform(delete("/api/v1/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/v1/users/{id} responde 404 si no existe")
    void eliminarUsuarioNoExiste() throws Exception {
        doThrow(new UserNotFoundException(99L)).when(userService).delete(99L);

        mockMvc.perform(delete("/api/v1/users/99"))
                .andExpect(status().isNotFound());
    }
}
