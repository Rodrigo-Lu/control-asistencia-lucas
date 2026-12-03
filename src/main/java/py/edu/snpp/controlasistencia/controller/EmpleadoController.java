package py.edu.snpp.controlasistencia.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import py.edu.snpp.controlasistencia.model.Empleado;
import py.edu.snpp.controlasistencia.service.EmpleadoService;

@RestController
@RequestMapping("/api/empleados")
@Tag(name = "Empleados", description = "Registro y consulta del personal")
public class EmpleadoController {
    private final EmpleadoService empleadoService;

    public EmpleadoController(EmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los empleados")
    public List<Empleado> listarTodos() {
        return empleadoService.listarTodos();
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar empleados activos")
    public List<Empleado> listarActivos() {
        return empleadoService.listarActivos();
    }

    @GetMapping("/presentes")
    @Operation(summary = "Listar empleados activos cuya última marcación es ENTRADA")
    public List<Empleado> listarPresentes() {
        return empleadoService.listarPresentes();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar empleado por id")
    public Empleado buscarPorId(@PathVariable Long id) {
        return empleadoService.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Registrar empleado")
    public ResponseEntity<Empleado> registrar(@Valid @RequestBody Empleado empleado) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(empleadoService.registrarEmpleado(empleado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar empleado")
    public Empleado actualizar(@PathVariable Long id, @Valid @RequestBody Empleado empleado) {
        return empleadoService.actualizarEmpleado(id, empleado);
    }

    @PatchMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar empleado")
    public Empleado desactivar(@PathVariable Long id) {
        return empleadoService.desactivarEmpleado(id);
    }
}
