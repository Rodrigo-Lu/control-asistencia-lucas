package py.edu.snpp.controlasistencia.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import py.edu.snpp.controlasistencia.dto.MarcacionRequest;
import py.edu.snpp.controlasistencia.model.Empleado;
import py.edu.snpp.controlasistencia.model.Marcacion;
import py.edu.snpp.controlasistencia.model.TipoMarcacion;
import py.edu.snpp.controlasistencia.repository.MarcacionRepository;

@Service
public class MarcacionService {
    private static final ZoneId ZONA_PARAGUAY = ZoneId.of("America/Asuncion");

    private final MarcacionRepository marcacionRepository;
    private final EmpleadoService empleadoService;

    public MarcacionService(MarcacionRepository marcacionRepository,
                            EmpleadoService empleadoService) {
        this.marcacionRepository = marcacionRepository;
        this.empleadoService = empleadoService;
    }

    public List<Marcacion> listarTodas() {
        return marcacionRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaHora"));
    }

    public List<Marcacion> listarPorEmpleado(Long empleadoId) {
        empleadoService.buscarPorId(empleadoId);
        return marcacionRepository.findByEmpleadoIdOrderByFechaHoraDesc(empleadoId);
    }

    public List<Marcacion> listarPorFecha(LocalDate fecha) {
        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin = fecha.atTime(LocalTime.MAX);
        return marcacionRepository.findByFechaHoraBetweenOrderByFechaHoraAsc(inicio, fin);
    }

    @Transactional
    public Marcacion registrarEntrada(MarcacionRequest request) {
        Empleado empleado = obtenerEmpleadoActivo(request.empleadoId());
        Optional<Marcacion> ultima = marcacionRepository
                .findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(empleado.getId());

        if (ultima.isPresent() && ultima.get().getTipo() == TipoMarcacion.ENTRADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El empleado ya tiene una entrada registrada sin salida");
        }
        return guardarMarcacion(empleado, TipoMarcacion.ENTRADA, request.observacion());
    }

    @Transactional
    public Marcacion registrarSalida(MarcacionRequest request) {
        Empleado empleado = obtenerEmpleadoActivo(request.empleadoId());
        Optional<Marcacion> ultima = marcacionRepository
                .findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(empleado.getId());

        if (ultima.isEmpty() || ultima.get().getTipo() == TipoMarcacion.SALIDA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El empleado no tiene una entrada pendiente de salida");
        }
        return guardarMarcacion(empleado, TipoMarcacion.SALIDA, request.observacion());
    }

    public double calcularHorasTrabajadas(Long empleadoId, LocalDate fecha) {
        empleadoService.buscarPorId(empleadoId);

        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin = fecha.atTime(LocalTime.MAX);
        List<Marcacion> marcaciones = marcacionRepository
                .findByEmpleadoIdAndFechaHoraBetweenOrderByFechaHoraAsc(
                        empleadoId, inicio, fin);

        Duration total = Duration.ZERO;
        LocalDateTime entradaPendiente = null;

        for (Marcacion marcacion : marcaciones) {
            if (marcacion.getTipo() == TipoMarcacion.ENTRADA) {
                entradaPendiente = marcacion.getFechaHora();
            } else if (marcacion.getTipo() == TipoMarcacion.SALIDA
                    && entradaPendiente != null) {
                if (marcacion.getFechaHora().isAfter(entradaPendiente)) {
                    total = total.plus(Duration.between(
                            entradaPendiente, marcacion.getFechaHora()));
                }
                entradaPendiente = null;
            }
        }

        double horas = total.toSeconds() / 3600.0;
        return BigDecimal.valueOf(horas).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private Empleado obtenerEmpleadoActivo(Long empleadoId) {
        Empleado empleado = empleadoService.buscarPorId(empleadoId);
        if (!Boolean.TRUE.equals(empleado.getActivo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El empleado " + empleadoId + " está inactivo y no puede marcar");
        }
        return empleado;
    }

    private Marcacion guardarMarcacion(Empleado empleado, TipoMarcacion tipo,
                                       String observacion) {
        Marcacion marcacion = new Marcacion(
                null, empleado, tipo, LocalDateTime.now(ZONA_PARAGUAY), observacion);
        return marcacionRepository.save(marcacion);
    }
}
