package cl.wim100.evaluaciones.service;

import cl.wim100.evaluaciones.dto.*;
import cl.wim100.evaluaciones.entity.*;
import cl.wim100.evaluaciones.exception.*;
import cl.wim100.evaluaciones.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EvaluacionService {
 private final EvaluacionJpaRepository evaluaciones; private final CriterioJpaRepository criterios; private final HistorialService historial;
 public EvaluacionService(EvaluacionJpaRepository e,CriterioJpaRepository c,HistorialService h){evaluaciones=e;criterios=c;historial=h;}
 @Transactional public Evaluacion crear(EvaluacionRequest r){
  String clave=r.evaluadoraClave().trim().toLowerCase(Locale.ROOT);
  if(evaluaciones.findByCandidataIdAndEvaluadoraClaveIgnoreCase(r.candidataId(),clave).isPresent()) throw new EvaluacionDuplicadaException("Esta evaluadora ya tiene una evaluación para esa candidata. Edite la existente.");
  Evaluacion e=new Evaluacion(); e.setCandidataId(r.candidataId());e.setEvaluadoraClave(clave);e.setEvaluadoraNombre(r.evaluadoraNombre().trim());e.setObservacionGeneral(r.observacionGeneral().trim());
  aplicarPuntajes(e,r.puntajes()); recalcular(e);
  try { Evaluacion saved=evaluaciones.saveAndFlush(e); historial.registrar(new HistorialRequest(e.getEvaluadoraNombre(),"EVALUACION_CREADA","Evaluación #"+saved.getId()+" creada para candidata #"+saved.getCandidataId()+".")); return saved; }
  catch(DataIntegrityViolationException ex){throw new EvaluacionDuplicadaException("La restricción única bloqueó una evaluación duplicada.");}
 }
 @Transactional(readOnly=true) public Evaluacion obtener(Long id){return evaluaciones.findById(id).orElseThrow(()->new RecursoNoEncontradoException("No existe la evaluación "+id));}
 @Transactional(readOnly=true) public List<Evaluacion> listarPorCandidata(Long candidataId){return evaluaciones.findByCandidataIdOrderByFechaDesc(candidataId);}
 @Transactional public Evaluacion actualizar(Long id,EvaluacionRequest r){
  Evaluacion e=obtener(id);
  if(!e.getCandidataId().equals(r.candidataId()) || !e.getEvaluadoraClave().equalsIgnoreCase(r.evaluadoraClave().trim())) throw new IllegalArgumentException("No se puede cambiar la candidata ni la evaluadora de una evaluación existente.");
  e.setEvaluadoraNombre(r.evaluadoraNombre().trim());e.setObservacionGeneral(r.observacionGeneral().trim());e.setUltimoEditorNombre(r.evaluadoraNombre().trim());
  aplicarPuntajes(e,r.puntajes());recalcular(e);
  Evaluacion saved=evaluaciones.save(e);
  historial.registrar(new HistorialRequest(r.evaluadoraNombre(),"EVALUACION_MODIFICADA","Evaluación #"+id+" actualizada sin generar un registro duplicado."));
  return saved;
 }
 @Transactional(readOnly=true) public List<RankingResponse> ranking(){
  Map<Long,List<Evaluacion>> grupos=evaluaciones.findAll().stream().collect(Collectors.groupingBy(Evaluacion::getCandidataId));
  return grupos.entrySet().stream().map(entry->{List<Evaluacion> lista=entry.getValue();double promedio=lista.stream().mapToDouble(Evaluacion::getPuntajeTotal).average().orElse(0);String cat=categoria(promedio);return new RankingResponse(entry.getKey(),"Candidata #"+entry.getKey(),Math.round(promedio*100.0)/100.0,lista.size(),cat);}).sorted(Comparator.comparing(RankingResponse::promedio).reversed()).toList();
 }
 private void aplicarPuntajes(Evaluacion e,List<PuntajeRequest> requests){
  if(requests.stream().map(PuntajeRequest::criterioId).distinct().count()!=5) throw new IllegalArgumentException("Se requieren cinco criterios distintos.");
  List<PuntajeCriterio> values=requests.stream().map(r->{Criterio c=criterios.findById(r.criterioId()).orElseThrow(()->new IllegalArgumentException("Criterio inexistente: "+r.criterioId()));return new PuntajeCriterio(c,r.puntaje(),r.observacion().trim());}).toList();
  Set<Long> provided=values.stream().map(v->v.getCriterio().getId()).collect(Collectors.toSet());
  if(!provided.equals(criterios.findAll().stream().map(Criterio::getId).collect(Collectors.toSet()))) throw new IllegalArgumentException("La evaluación debe contener todos los criterios configurados.");
  e.reemplazarPuntajes(values);
 }
 private void recalcular(Evaluacion e){double total=e.getPuntajes().stream().mapToDouble(p->((p.getPuntaje()-1)/4.0*100.0)*p.getCriterio().getPeso()/100.0).sum();e.setPuntajeTotal(Math.round(total*100.0)/100.0);e.setCategoria(categoria(total));}
 private String categoria(double n){if(n>=85)return "Sobresaliente";if(n>=70)return "Sólida";if(n>=50)return "En desarrollo";return "Bajo el umbral";}
}
