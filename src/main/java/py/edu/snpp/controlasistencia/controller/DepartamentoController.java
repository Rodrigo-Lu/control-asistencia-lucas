package py.edu.snpp.controlasistencia.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import py.edu.snpp.controlasistencia.model.Departamento;
import py.edu.snpp.controlasistencia.service.DepartamentoService;

@RestController
@RequestMapping("/api/departamentos")
@Tag(name = "Departamentos", description = "Administración de departamentos")
public class DepartamentoController {
    private final DepartamentoService departamentoService;

    public DepartamentoController(DepartamentoService departamentoService) {
        this.departamentoService = departamentoService;
    }

    @GetMapping
    @Operation(summary = "Listar departamentos")
    public List<Departamento> listarTodos() {
        return departamentoService.listarTodos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar departamento por id")
    public Departamento buscarPorId(@PathVariable Long id) {
        return departamentoService.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Crear departamento")
    public ResponseEntity<Departamento> registrar(@Valid @RequestBody Departamento departamento) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(departamentoService.registrar(departamento));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar departamento")
    public Departamento actualizar(@PathVariable Long id,
                                   @Valid @RequestBody Departamento departamento) {
        return departamentoService.actualizar(id, departamento);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar departamento sin empleados asociados")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        departamentoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
