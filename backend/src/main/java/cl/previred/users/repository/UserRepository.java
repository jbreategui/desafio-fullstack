package cl.previred.users.repository;

import cl.previred.users.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByRut(Long rut);

    boolean existsByCorreoElectronicoIgnoreCase(String correoElectronico);

    boolean existsByRutAndIdNot(Long rut, Long id);

    boolean existsByCorreoElectronicoIgnoreCaseAndIdNot(String correoElectronico, Long id);

    @Query("""
            SELECT u FROM User u
            WHERE :search IS NULL OR :search = ''
               OR LOWER(u.nombres) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(u.apellidos) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(u.correoElectronico) LIKE LOWER(CONCAT('%', :search, '%'))
               OR CAST(u.rut AS string) LIKE CONCAT('%', :rutSearch, '%')
               OR LOWER(CONCAT(CAST(u.rut AS string), u.dv)) LIKE LOWER(CONCAT('%', :rutSearch, '%'))
            """)
    Page<User> search(@Param("search") String search,
                      @Param("rutSearch") String rutSearch,
                      Pageable pageable);
}
