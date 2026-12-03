package cl.wim100.evaluaciones.controller;
import cl.wim100.evaluaciones.dto.RankingResponse;
import cl.wim100.evaluaciones.service.EvaluacionService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/resultados")
public class RankingController { private final EvaluacionService service; public RankingController(EvaluacionService s){service=s;} @GetMapping("/ranking") public List<RankingResponse> ranking(){return service.ranking();} }
