package co.edu.usco.pw.spring_restful_swagger.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.usco.pw.spring_restful_swagger.model.VehicleType;
import java.util.Optional;

public interface VehicleTypeRepository extends JpaRepository<VehicleType, Long> {
    Optional<VehicleType> findByNombre(String nombre);
}
