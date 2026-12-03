package py.edu.snpp.controlasistencia.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import py.edu.snpp.controlasistencia.model.Marcacion;

public interface MarcacionRepository extends JpaRepository<Marcacion, Long> {
    Optional<Marcacion> findTopByEmpleadoIdOrderByFechaHoraDescIdDesc(Long empleadoId);
    List<Marcacion> findByEmpleadoIdOrderByFechaHoraDesc(Long empleadoId);
    List<Marcacion> findByEmpleadoIdAndFechaHoraBetweenOrderByFechaHoraAsc(
            Long empleadoId, LocalDateTime inicio, LocalDateTime fin);
    List<Marcacion> findByFechaHoraBetweenOrderByFechaHoraAsc(
            LocalDateTime inicio, LocalDateTime fin);
}
