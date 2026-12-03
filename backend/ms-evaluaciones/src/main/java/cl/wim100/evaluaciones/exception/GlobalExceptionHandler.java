package cl.wim100.evaluaciones.exception;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
@RestControllerAdvice public class GlobalExceptionHandler {
 @ExceptionHandler(RecursoNoEncontradoException.class) public ResponseEntity<?> notFound(Exception e){return error(HttpStatus.NOT_FOUND,e.getMessage());}
 @ExceptionHandler(EvaluacionDuplicadaException.class) public ResponseEntity<?> conflict(Exception e){return error(HttpStatus.CONFLICT,e.getMessage());}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<?> validation(MethodArgumentNotValidException e){Map<String,String> f=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(x->f.put(x.getField(),x.getDefaultMessage()));Map<String,Object>b=base(HttpStatus.BAD_REQUEST,"Validación fallida");b.put("campos",f);return ResponseEntity.badRequest().body(b);}
 @ExceptionHandler({IllegalArgumentException.class,HttpMessageNotReadableException.class}) public ResponseEntity<?> bad(Exception e){return error(HttpStatus.BAD_REQUEST,e.getMessage());}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<?> integrity(Exception e){return error(HttpStatus.CONFLICT,"La operación viola una restricción de integridad.");}
 @ExceptionHandler(Exception.class) public ResponseEntity<?> unknown(Exception e){return error(HttpStatus.INTERNAL_SERVER_ERROR,"Error interno del microservicio.");}
 private ResponseEntity<?> error(HttpStatus s,String m){return ResponseEntity.status(s).body(base(s,m));}
 private Map<String,Object> base(HttpStatus s,String m){Map<String,Object>b=new LinkedHashMap<>();b.put("timestamp",LocalDateTime.now());b.put("status",s.value());b.put("error",s.getReasonPhrase());b.put("message",m==null?"Solicitud inválida":m);return b;}
}
