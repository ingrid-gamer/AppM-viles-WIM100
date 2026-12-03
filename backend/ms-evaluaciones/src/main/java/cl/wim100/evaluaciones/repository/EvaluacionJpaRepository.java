package cl.wim100.evaluaciones.repository;
import cl.wim100.evaluaciones.entity.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface EvaluacionJpaRepository extends JpaRepository<Evaluacion,Long> {
 Optional<Evaluacion> findByCandidataIdAndEvaluadoraClaveIgnoreCase(Long candidataId,String evaluadoraClave);
 List<Evaluacion> findByCandidataIdOrderByFechaDesc(Long candidataId);
 List<Evaluacion> findAllByOrderByPuntajeTotalDescFechaAsc();
}
