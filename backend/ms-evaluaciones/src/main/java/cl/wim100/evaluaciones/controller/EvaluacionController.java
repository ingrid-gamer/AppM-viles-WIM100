package cl.wim100.evaluaciones.controller;
import cl.wim100.evaluaciones.dto.*;
import cl.wim100.evaluaciones.service.EvaluacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/evaluaciones")
public class EvaluacionController {
 private final EvaluacionService service; public EvaluacionController(EvaluacionService s){service=s;}
 @PostMapping public ResponseEntity<EvaluacionResponse> crear(@Valid @RequestBody EvaluacionRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(EvaluacionResponse.from(service.crear(r)));}
 @GetMapping("/{id}") public EvaluacionResponse obtener(@PathVariable Long id){return EvaluacionResponse.from(service.obtener(id));}
 @GetMapping public List<EvaluacionResponse> listar(@RequestParam Long candidataId){return service.listarPorCandidata(candidataId).stream().map(EvaluacionResponse::from).toList();}
 @PutMapping("/{id}") public EvaluacionResponse actualizar(@PathVariable Long id,@Valid @RequestBody EvaluacionRequest r){return EvaluacionResponse.from(service.actualizar(id,r));}
}
