package cl.wim100.evaluaciones.controller;
import cl.wim100.evaluaciones.dto.*;
import cl.wim100.evaluaciones.service.HistorialService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/historial")
public class HistorialController { private final HistorialService service; public HistorialController(HistorialService s){service=s;}
 @GetMapping public List<HistorialResponse> listar(){return service.listar().stream().map(HistorialResponse::from).toList();}
 @PostMapping public ResponseEntity<HistorialResponse> registrar(@Valid @RequestBody HistorialRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(HistorialResponse.from(service.registrar(r)));}
}
