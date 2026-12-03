
package cl.wim100.candidatas.service;

import cl.wim100.candidatas.dto.CandidataRequest;
import cl.wim100.candidatas.entity.Candidata;
import cl.wim100.candidatas.entity.EstadoCandidata;
import cl.wim100.candidatas.exception.CorreoDuplicadoException;
import cl.wim100.candidatas.exception.RecursoNoEncontradoException;
import cl.wim100.candidatas.repository.CandidataJpaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class CandidataService {

    private final CandidataJpaRepository repository;

    public CandidataService(CandidataJpaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Candidata> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Candidata obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la candidata " + id
                ));
    }

    @Transactional
    public Candidata crear(CandidataRequest r) {
        String correo = r.correo().trim().toLowerCase(Locale.ROOT);

        if (repository.existsByCorreoIgnoreCase(correo)) {
            throw new CorreoDuplicadoException(
                    "Ya existe una candidata con ese correo."
            );
        }

        Candidata c = new Candidata();
        aplicar(c, r);
        c.setEstado(
                r.estado() == null
                        ? EstadoCandidata.Postulada
                        : r.estado()
        );

        return guardar(c);
    }

    @Transactional
    public Candidata actualizar(Long id, CandidataRequest r) {
        Candidata c = obtener(id);
        String correo = r.correo().trim().toLowerCase(Locale.ROOT);

        repository.findByCorreoIgnoreCase(correo)
                .filter(x -> !x.getId().equals(id))
                .ifPresent(x -> {
                    throw new CorreoDuplicadoException(
                            "El correo ya pertenece a otra candidata."
                    );
                });

        aplicar(c, r);

        if (r.estado() != null) {
            c.setEstado(r.estado());
        }

        return guardar(c);
    }

    @Transactional
    public Candidata cambiarEstado(Long id, EstadoCandidata estado) {
        Candidata c = obtener(id);
        c.setEstado(estado);
        return guardar(c);
    }

    @Transactional
    public void eliminar(Long id) {
        Candidata c = obtener(id);
        repository.delete(c);
    }

    private void aplicar(Candidata c, CandidataRequest r) {
        c.setNombre(r.nombre().trim());
        c.setCorreo(r.correo().trim().toLowerCase(Locale.ROOT));
        c.setTelefono(r.telefono().trim());
        c.setArea(r.area().trim());
        c.setAniosExperiencia(r.aniosExperiencia());
        c.setResumen(r.resumen().trim());
        c.setLinkedin(r.linkedin().trim());
        c.setRegistradaPor(r.registradaPor().trim());
    }

    private Candidata guardar(Candidata c) {
        try {
            return repository.saveAndFlush(c);
        } catch (DataIntegrityViolationException ex) {
            if (esRestriccionCorreo(ex)) {
                throw new CorreoDuplicadoException("El correo ya está registrado.");
            }
            // No etiquetar como correo duplicado una FK, NOT NULL u otra restricción.
            throw ex;
        }
    }

    private boolean esRestriccionCorreo(DataIntegrityViolationException error) {
        Throwable causa = error;
        while (causa != null) {
            String detalle = causa.getMessage();
            if (detalle != null && detalle.toLowerCase(Locale.ROOT).contains("uk_candidatas_correo")) {
                return true;
            }
            causa = causa.getCause();
        }
        return false;
    }
}