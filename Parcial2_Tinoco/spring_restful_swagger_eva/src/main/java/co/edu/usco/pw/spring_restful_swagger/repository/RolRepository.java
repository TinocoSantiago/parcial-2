package co.edu.usco.pw.spring_restful_swagger.repository;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import co.edu.usco.pw.spring_restful_swagger.model.Rol;

public interface RolRepository extends CrudRepository<Rol, Long> {
    Optional<Rol> findByNombre(String nombre);
}
