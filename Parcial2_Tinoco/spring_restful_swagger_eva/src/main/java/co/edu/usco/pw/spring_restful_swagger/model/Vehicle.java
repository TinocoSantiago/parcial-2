package co.edu.usco.pw.spring_restful_swagger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 6, nullable = false)
    @Size(max = 6)
    @NotBlank
    private String placa;

    @NotNull
    private Integer horaEntrada;

    private Integer horaSalida;

    private String ubicacion;

    @ManyToOne
    private VehicleType tipo;

    public Vehicle() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public Integer getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(Integer horaEntrada) { this.horaEntrada = horaEntrada; }

    public Integer getHoraSalida() { return horaSalida; }
    public void setHoraSalida(Integer horaSalida) { this.horaSalida = horaSalida; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public VehicleType getTipo() { return tipo; }
    public void setTipo(VehicleType tipo) { this.tipo = tipo; }
}
