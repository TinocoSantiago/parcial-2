package co.edu.usco.pw.spring_restful_swagger.controller;

import co.edu.usco.pw.spring_restful_swagger.model.VehicleType;
import co.edu.usco.pw.spring_restful_swagger.repository.VehicleTypeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle-types")
@Tag(name = "Vehicle Types", description = "Tipos de vehículo disponibles")
public class VehicleTypeRestController {

    private final VehicleTypeRepository repo;

    public VehicleTypeRestController(VehicleTypeRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    @Operation(summary = "Lista tipos de vehículo")
    public List<VehicleType> list() {
        return repo.findAll();
    }
}
