package py.edu.snpp.controlasistencia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import py.edu.snpp.controlasistencia.dto.MarcacionRequest;
import py.edu.snpp.controlasistencia.model.Empleado;
import py.edu.snpp.controlasistencia.model.Marcacion;
import py.edu.snpp.controlasistencia.model.TipoMarcacion;
import py.edu.snpp.controlasistencia.repository.MarcacionRepository;

@ExtendWith(MockitoExtension.class)
class MarcacionServiceTest {
    @Mock
    private MarcacionRepository marcacionRepository;

    @Mock
    private EmpleadoService empleadoService;

    @InjectMocks
    private MarcacionService marcacionService;

    @Test
    void registraEntradaCuandoLaUltimaMarcacionEsSalida() {
        Empleado empleado = empleadoActivo(1L);
        when(empleadoService.buscarPorId(1L)).thenReturn(empleado);
        when(marcacionRepository.findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(1L))
                .thenReturn(Optional.of(marcacion(TipoMarcacion.SALIDA, "2026-12-03T08:00:00")));
        when(marcacionRepository.save(any(Marcacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Marcacion resultado = marcacionService.registrarEntrada(
                new MarcacionRequest(1L, null));

        assertEquals(TipoMarcacion.ENTRADA, resultado.getTipo());
        verify(marcacionRepository).save(any(Marcacion.class));
    }

    @Test
    void rechazaDobleEntrada() {
        Empleado empleado = empleadoActivo(1L);
        when(empleadoService.buscarPorId(1L)).thenReturn(empleado);
        when(marcacionRepository.findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(1L))
                .thenReturn(Optional.of(marcacion(TipoMarcacion.ENTRADA, "2026-12-03T08:00:00")));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> marcacionService.registrarEntrada(new MarcacionRequest(1L, null)));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void rechazaSalidaSinEntradaPendiente() {
        when(empleadoService.buscarPorId(1L)).thenReturn(empleadoActivo(1L));
        when(marcacionRepository.findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> marcacionService.registrarSalida(new MarcacionRequest(1L, null)));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(marcacionRepository).findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(1L);
        verifyNoMoreInteractions(marcacionRepository);
    }

    @Test
    void rechazaMarcacionDeEmpleadoInactivo() {
        Empleado empleado = empleadoActivo(1L);
        empleado.setActivo(false);
        when(empleadoService.buscarPorId(1L)).thenReturn(empleado);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> marcacionService.registrarEntrada(new MarcacionRequest(1L, null)));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verifyNoInteractions(marcacionRepository);
    }

    @Test
    void calculaYRedondeaHorasDeVariosParesCompletos() {
        Empleado empleado = empleadoActivo(1L);
        when(empleadoService.buscarPorId(1L)).thenReturn(empleado);
        when(marcacionRepository
                .findByEmpleadoIdAndFechaHoraBetweenOrderByFechaHoraAsc(
                        any(Long.class), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        marcacion(TipoMarcacion.ENTRADA, "2026-12-03T08:00:00"),
                        marcacion(TipoMarcacion.SALIDA, "2026-12-03T12:00:00"),
                        marcacion(TipoMarcacion.ENTRADA, "2026-12-03T13:00:00"),
                        marcacion(TipoMarcacion.SALIDA, "2026-12-03T16:15:00"),
                        marcacion(TipoMarcacion.ENTRADA, "2026-12-03T17:00:00")));

        double horas = marcacionService.calcularHorasTrabajadas(
                1L, LocalDate.of(2026, 12, 3));

        assertEquals(7.25, horas);
    }

    private Empleado empleadoActivo(Long id) {
        Empleado empleado = new Empleado();
        empleado.setId(id);
        empleado.setActivo(true);
        return empleado;
    }

    private Marcacion marcacion(TipoMarcacion tipo, String fechaHora) {
        return new Marcacion(null, null, tipo, LocalDateTime.parse(fechaHora), null);
    }

}
