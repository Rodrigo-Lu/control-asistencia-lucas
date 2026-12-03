package py.edu.snpp.controlasistencia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import py.edu.snpp.controlasistencia.model.Empleado;
import py.edu.snpp.controlasistencia.model.Marcacion;
import py.edu.snpp.controlasistencia.model.TipoMarcacion;
import py.edu.snpp.controlasistencia.repository.EmpleadoRepository;
import py.edu.snpp.controlasistencia.repository.MarcacionRepository;

@ExtendWith(MockitoExtension.class)
class EmpleadoServiceTest {
    @Mock
    private EmpleadoRepository empleadoRepository;

    @Mock
    private MarcacionRepository marcacionRepository;

    @Mock
    private DepartamentoService departamentoService;

    @InjectMocks
    private EmpleadoService empleadoService;

    @Test
    void listaSoloEmpleadosActivosCuyaUltimaMarcacionEsEntrada() {
        Empleado presente = empleado(1L);
        Empleado fuera = empleado(2L);
        Empleado sinMarcaciones = empleado(3L);
        when(empleadoRepository.findByActivoTrue())
                .thenReturn(List.of(presente, fuera, sinMarcaciones));
        when(marcacionRepository.findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(1L))
                .thenReturn(Optional.of(marcacion(TipoMarcacion.ENTRADA)));
        when(marcacionRepository.findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(2L))
                .thenReturn(Optional.of(marcacion(TipoMarcacion.SALIDA)));
        when(marcacionRepository.findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(3L))
                .thenReturn(Optional.empty());

        assertEquals(List.of(presente), empleadoService.listarPresentes());
    }

    private Empleado empleado(Long id) {
        Empleado empleado = new Empleado();
        empleado.setId(id);
        empleado.setActivo(true);
        return empleado;
    }

    private Marcacion marcacion(TipoMarcacion tipo) {
        return new Marcacion(null, null, tipo, LocalDateTime.now(), null);
    }
}
