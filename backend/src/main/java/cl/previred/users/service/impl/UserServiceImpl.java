package cl.previred.users.service.impl;

import cl.previred.users.dto.PageResponse;
import cl.previred.users.dto.UserCreateRequest;
import cl.previred.users.dto.UserResponse;
import cl.previred.users.dto.UserUpdateRequest;
import cl.previred.users.entity.User;
import cl.previred.users.exception.DuplicateFieldException;
import cl.previred.users.exception.UserNotFoundException;
import cl.previred.users.mapper.UserMapper;
import cl.previred.users.repository.UserRepository;
import cl.previred.users.service.UserService;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           UserMapper userMapper,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> findAll(String search, Pageable pageable) {
        String term = search == null ? "" : search.trim();
        String rutTerm = term.replaceAll("[.\\-\\s]", "");
        if (rutTerm.isEmpty()) {
            rutTerm = term;
        }
        return PageResponse.from(userRepository.search(term, rutTerm, pageable).map(userMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return userMapper.toResponse(getUserOrThrow(id));
    }

    @Override
    public UserResponse create(UserCreateRequest request) {
        validateUniqueOnCreate(request.rut(), request.correoElectronico());

        User user = userMapper.toEntity(request);
        user.setContrasena(passwordEncoder.encode(request.contrasena()));

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = getUserOrThrow(id);
        validateUniqueOnUpdate(id, request.rut(), request.correoElectronico());

        userMapper.updateEntity(user, request);
        if (request.contrasena() != null && !request.contrasena().isBlank()) {
            user.setContrasena(passwordEncoder.encode(request.contrasena()));
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public void delete(Long id) {
        User user = getUserOrThrow(id);
        userRepository.delete(user);
    }

    private User getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private void validateUniqueOnCreate(Long rut, String correo) {
        if (userRepository.existsByRut(rut)) {
            throw new DuplicateFieldException("rut", "El RUT ya se encuentra registrado");
        }
        if (userRepository.existsByCorreoElectronicoIgnoreCase(correo)) {
            throw new DuplicateFieldException("correoElectronico", "El correo electrónico ya se encuentra registrado");
        }
    }

    private void validateUniqueOnUpdate(Long id, Long rut, String correo) {
        if (userRepository.existsByRutAndIdNot(rut, id)) {
            throw new DuplicateFieldException("rut", "El RUT ya se encuentra registrado por otro usuario");
        }
        if (userRepository.existsByCorreoElectronicoIgnoreCaseAndIdNot(correo, id)) {
            throw new DuplicateFieldException("correoElectronico", "El correo electrónico ya se encuentra registrado por otro usuario");
        }
    }
}
