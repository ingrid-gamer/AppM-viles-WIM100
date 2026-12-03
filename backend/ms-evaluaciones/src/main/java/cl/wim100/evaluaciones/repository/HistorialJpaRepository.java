package cl.wim100.evaluaciones.repository;
import cl.wim100.evaluaciones.entity.RegistroHistorial;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface HistorialJpaRepository extends JpaRepository<RegistroHistorial,Long> { List<RegistroHistorial> findAllByOrderByFechaDesc(); }
