package py.edu.snpp.controlasistencia.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import py.edu.snpp.controlasistencia.dto.MarcacionRequest;
import py.edu.snpp.controlasistencia.model.Marcacion;
import py.edu.snpp.controlasistencia.service.MarcacionService;

@RestController
@RequestMapping("/api/marcaciones")
@Tag(name = "Marcaciones", description = "Registro de entradas y salidas")
public class MarcacionController {
    private final MarcacionService marcacionService;

    public MarcacionController(MarcacionService marcacionService) {
        this.marcacionService = marcacionService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las marcaciones")
    public List<Marcacion> listarTodas() {
        return marcacionService.listarTodas();
    }

    @GetMapping("/empleado/{empleadoId}")
    @Operation(summary = "Listar marcaciones de un empleado")
    public List<Marcacion> listarPorEmpleado(@PathVariable Long empleadoId) {
        return marcacionService.listarPorEmpleado(empleadoId);
    }

    @GetMapping("/empleado/{empleadoId}/horas")
    @Operation(summary = "Calcular horas trabajadas por empleado en una fecha")
    public double calcularHoras(
            @PathVariable Long empleadoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return marcacionService.calcularHorasTrabajadas(empleadoId, fecha);
    }

    @GetMapping("/fecha")
    @Operation(summary = "Listar marcaciones de una fecha (AAAA-MM-DD)")
    public List<Marcacion> listarPorFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return marcacionService.listarPorFecha(fecha);
    }

    @PostMapping("/entrada")
    @Operation(summary = "Registrar entrada")
    public ResponseEntity<Marcacion> registrarEntrada(
            @Valid @RequestBody MarcacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(marcacionService.registrarEntrada(request));
    }

    @PostMapping("/salida")
    @Operation(summary = "Registrar salida")
    public ResponseEntity<Marcacion> registrarSalida(
            @Valid @RequestBody MarcacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(marcacionService.registrarSalida(request));
    }
}
