package py.edu.snpp.controlasistencia.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "marcaciones")
public class Marcacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "empleado_id", nullable = false)
    private Empleado empleado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMarcacion tipo;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column(length = 200)
    private String observacion;

    public Marcacion() {}
    public Marcacion(Long id, Empleado empleado, TipoMarcacion tipo,
                     LocalDateTime fechaHora, String observacion) {
        this.id = id;
        this.empleado = empleado;
        this.tipo = tipo;
        this.fechaHora = fechaHora;
        this.observacion = observacion;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }
    public TipoMarcacion getTipo() { return tipo; }
    public void setTipo(TipoMarcacion tipo) { this.tipo = tipo; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
