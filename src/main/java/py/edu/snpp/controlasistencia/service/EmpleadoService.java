package py.edu.snpp.controlasistencia.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import py.edu.snpp.controlasistencia.model.Departamento;
import py.edu.snpp.controlasistencia.model.Empleado;
import py.edu.snpp.controlasistencia.model.Marcacion;
import py.edu.snpp.controlasistencia.model.TipoMarcacion;
import py.edu.snpp.controlasistencia.repository.EmpleadoRepository;
import py.edu.snpp.controlasistencia.repository.MarcacionRepository;

@Service
public class EmpleadoService {
    private final EmpleadoRepository empleadoRepository;
    private final MarcacionRepository marcacionRepository;
    private final DepartamentoService departamentoService;

    public EmpleadoService(EmpleadoRepository empleadoRepository,
                           MarcacionRepository marcacionRepository,
                           DepartamentoService departamentoService) {
        this.empleadoRepository = empleadoRepository;
        this.marcacionRepository = marcacionRepository;
        this.departamentoService = departamentoService;
    }

    public List<Empleado> listarTodos() {
        return empleadoRepository.findAll();
    }

    public List<Empleado> listarActivos() {
        return empleadoRepository.findByActivoTrue();
    }

    public Empleado buscarPorId(Long id) {
        return empleadoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el empleado con id " + id));
    }

    @Transactional
    public Empleado registrarEmpleado(Empleado empleado) {
        if (empleadoRepository.existsByCedula(empleado.getCedula())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un empleado con la cédula " + empleado.getCedula());
        }
        asignarDepartamento(empleado);
        empleado.setId(null);
        empleado.setActivo(true);
        return empleadoRepository.save(empleado);
    }

    @Transactional
    public Empleado actualizarEmpleado(Long id, Empleado datos) {
        Empleado actual = buscarPorId(id);
        if (empleadoRepository.existsByCedulaAndIdNot(datos.getCedula(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otro empleado con la cédula " + datos.getCedula());
        }
        actual.setCedula(datos.getCedula());
        actual.setNombre(datos.getNombre());
        actual.setApellido(datos.getApellido());
        actual.setCargo(datos.getCargo());
        asignarDepartamento(datos);
        actual.setDepartamento(datos.getDepartamento());
        return empleadoRepository.save(actual);
    }

    @Transactional
    public Empleado desactivarEmpleado(Long id) {
        Empleado empleado = buscarPorId(id);
        empleado.setActivo(false);
        return empleadoRepository.save(empleado);
    }

    public List<Empleado> listarPresentes() {
        return empleadoRepository.findByActivoTrue().stream()
                .filter(empleado -> {
                    Marcacion ultima = marcacionRepository
                            .findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(empleado.getId())
                            .orElse(null);
                    return ultima != null && ultima.getTipo() == TipoMarcacion.ENTRADA;
                })
                .toList();
    }

    private void asignarDepartamento(Empleado empleado) {
        if (empleado.getDepartamento() != null && empleado.getDepartamento().getId() != null) {
            Departamento departamento = departamentoService.buscarPorId(
                    empleado.getDepartamento().getId());
            empleado.setDepartamento(departamento);
        } else {
            empleado.setDepartamento(null);
        }
    }
}
