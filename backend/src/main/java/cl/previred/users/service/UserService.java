package cl.previred.users.service;

import cl.previred.users.dto.PageResponse;
import cl.previred.users.dto.UserCreateRequest;
import cl.previred.users.dto.UserResponse;
import cl.previred.users.dto.UserUpdateRequest;
import org.springframework.data.domain.Pageable;

public interface UserService {

    PageResponse<UserResponse> findAll(String search, Pageable pageable);

    UserResponse findById(Long id);

    UserResponse create(UserCreateRequest request);

    UserResponse update(Long id, UserUpdateRequest request);

    void delete(Long id);
}
