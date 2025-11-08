package co.edu.usco.pw.spring_restful_swagger.controller;

import co.edu.usco.pw.spring_restful_swagger.model.Vehicle;
import co.edu.usco.pw.spring_restful_swagger.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@Tag(name = "Vehicles", description = "Operaciones para gestionar entradas y salidas de vehículos en el parqueadero")
public class VehicleRestController {

    private final VehicleService vehicleService;

    public VehicleRestController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    @Operation(summary = "Lista todos los vehículos", description = "Devuelve la lista de registros de entradas/salidas")
    public List<Vehicle> listAll() {
        return vehicleService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un vehículo por id")
    public ResponseEntity<Vehicle> getById(@PathVariable Long id) {
        return vehicleService.findById(id)
                .map(v -> ResponseEntity.ok(v))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crea un nuevo registro de entrada de vehículo")
    public ResponseEntity<Vehicle> create(@RequestBody Vehicle vehicle) {
        Vehicle saved = vehicleService.save(vehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza completamente un registro de vehículo")
    public ResponseEntity<Vehicle> update(@PathVariable Long id, @RequestBody Vehicle vehicle) {
        return vehicleService.findById(id).map(existing -> {
            vehicle.setId(existing.getId());
            Vehicle updated = vehicleService.save(vehicle);
            return ResponseEntity.ok(updated);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un registro de vehículo")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return vehicleService.findById(id).map(v -> {
            vehicleService.deleteById(id);
            return ResponseEntity.noContent().<Void>build();
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/ubicacion")
    @Operation(summary = "Actualiza solo la ubicación del vehículo", description = "Permite a un acomodador actualizar la ubicación asignada al vehículo")
    public ResponseEntity<Vehicle> patchUbicacion(@PathVariable Long id, @RequestBody String ubicacion) {
        return vehicleService.updateUbicacion(id, ubicacion).map(v -> ResponseEntity.ok(v)).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
