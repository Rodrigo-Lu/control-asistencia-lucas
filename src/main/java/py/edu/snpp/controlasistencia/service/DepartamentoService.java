package py.edu.snpp.controlasistencia.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import py.edu.snpp.controlasistencia.model.Departamento;
import py.edu.snpp.controlasistencia.repository.DepartamentoRepository;

@Service
public class DepartamentoService {
    private final DepartamentoRepository departamentoRepository;

    public DepartamentoService(DepartamentoRepository departamentoRepository) {
        this.departamentoRepository = departamentoRepository;
    }

    public List<Departamento> listarTodos() {
        return departamentoRepository.findAll();
    }

    public Departamento buscarPorId(Long id) {
        return departamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el departamento con id " + id));
    }

    public Departamento registrar(Departamento departamento) {
        if (departamentoRepository.existsByNombreIgnoreCase(departamento.getNombre())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un departamento con ese nombre");
        }
        departamento.setId(null);
        return departamentoRepository.save(departamento);
    }

    public Departamento actualizar(Long id, Departamento datos) {
        Departamento actual = buscarPorId(id);
        if (departamentoRepository.existsByNombreIgnoreCaseAndIdNot(datos.getNombre(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otro departamento con ese nombre");
        }
        actual.setNombre(datos.getNombre());
        return departamentoRepository.save(actual);
    }

    @Transactional
    public void eliminar(Long id) {
        Departamento departamento = buscarPorId(id);
        if (!departamento.getEmpleados().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar un departamento que tiene empleados");
        }
        departamentoRepository.delete(departamento);
    }
}
