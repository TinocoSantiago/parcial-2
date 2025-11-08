package co.edu.usco.pw.spring_restful_swagger.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

import co.edu.usco.pw.spring_restful_swagger.model.Vehicle;
import co.edu.usco.pw.spring_restful_swagger.model.VehicleType;
import co.edu.usco.pw.spring_restful_swagger.repository.VehicleRepository;
import co.edu.usco.pw.spring_restful_swagger.repository.VehicleTypeRepository;

@Service
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleTypeRepository vehicleTypeRepository;

    public VehicleService(VehicleRepository vehicleRepository, VehicleTypeRepository vehicleTypeRepository) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleTypeRepository = vehicleTypeRepository;
    }

    public List<Vehicle> findAll() {
        return vehicleRepository.findAll();
    }

    public Optional<Vehicle> findById(Long id) {
        return vehicleRepository.findById(id);
    }

    public Vehicle save(Vehicle v) {
        if (v.getTipo() != null && v.getTipo().getId() != null) {
            VehicleType t = vehicleTypeRepository.findById(v.getTipo().getId()).orElse(null);
            v.setTipo(t);
        }
        return vehicleRepository.save(v);
    }

    public void deleteById(Long id) {
        vehicleRepository.deleteById(id);
    }

    public Optional<Vehicle> updateUbicacion(Long id, String ubicacion) {
        return vehicleRepository.findById(id).map(v -> {
            v.setUbicacion(ubicacion);
            return vehicleRepository.save(v);
        });
    }
}
