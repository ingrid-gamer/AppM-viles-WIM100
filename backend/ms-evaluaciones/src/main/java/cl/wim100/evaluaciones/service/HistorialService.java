package cl.wim100.evaluaciones.service;
import cl.wim100.evaluaciones.dto.HistorialRequest;
import cl.wim100.evaluaciones.entity.RegistroHistorial;
import cl.wim100.evaluaciones.repository.HistorialJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service public class HistorialService {
 private final HistorialJpaRepository repository;
 public HistorialService(HistorialJpaRepository repository){this.repository=repository;}
 @Transactional(readOnly=true) public List<RegistroHistorial> listar(){return repository.findAllByOrderByFechaDesc();}
 @Transactional public RegistroHistorial registrar(HistorialRequest r){return repository.save(new RegistroHistorial(r.usuario().trim(),r.accion().trim(),r.detalle().trim()));}
}
