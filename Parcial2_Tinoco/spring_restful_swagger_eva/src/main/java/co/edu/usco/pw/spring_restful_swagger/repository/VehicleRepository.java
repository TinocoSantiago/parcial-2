package co.edu.usco.pw.spring_restful_swagger.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import co.edu.usco.pw.spring_restful_swagger.model.Vehicle;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByPlaca(String placa);
}
