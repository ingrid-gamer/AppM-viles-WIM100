package cl.wim100.candidatas.controller;

import cl.wim100.candidatas.dto.*;
import cl.wim100.candidatas.entity.Candidata;
import cl.wim100.candidatas.service.CandidataService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/candidatas")
public class CandidataController {
    private final CandidataService service;
    public CandidataController(CandidataService service) { this.service=service; }
    @GetMapping public List<CandidataResponse> listar() { return service.listar().stream().map(CandidataResponse::from).toList(); }
    @GetMapping("/{id}") public CandidataResponse obtener(@PathVariable Long id) { return CandidataResponse.from(service.obtener(id)); }
    @PostMapping public ResponseEntity<CandidataResponse> crear(@Valid @RequestBody CandidataRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(CandidataResponse.from(service.crear(request))); }
    @PutMapping("/{id}") public CandidataResponse actualizar(@PathVariable Long id, @Valid @RequestBody CandidataRequest request) { return CandidataResponse.from(service.actualizar(id, request)); }
    @PatchMapping("/{id}/estado") public CandidataResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoCandidataRequest request) { return CandidataResponse.from(service.cambiarEstado(id, request.estado())); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
