package cl.wim100.candidatas.repository;
import cl.wim100.candidatas.entity.Candidata;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CandidataJpaRepository extends JpaRepository<Candidata, Long> {
    boolean existsByCorreoIgnoreCase(String correo);
    Optional<Candidata> findByCorreoIgnoreCase(String correo);
}
