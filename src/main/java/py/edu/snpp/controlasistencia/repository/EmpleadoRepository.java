package py.edu.snpp.controlasistencia.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import py.edu.snpp.controlasistencia.model.Empleado;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    boolean existsByCedula(String cedula);
    boolean existsByCedulaAndIdNot(String cedula, Long id);
    List<Empleado> findByActivoTrue();
}
