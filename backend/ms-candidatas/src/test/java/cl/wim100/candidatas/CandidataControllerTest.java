package cl.wim100.candidatas;
import cl.wim100.candidatas.dto.CandidataRequest;
import cl.wim100.candidatas.entity.EstadoCandidata;
import cl.wim100.candidatas.repository.CandidataJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:candidatas;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","spring.flyway.enabled=false"})
@AutoConfigureMockMvc
class CandidataControllerTest {
 @Autowired MockMvc mvc; @Autowired CandidataJpaRepository repository; @Autowired ObjectMapper mapper;
 @BeforeEach void clear(){repository.deleteAll();}
 @Test void crudBasico() throws Exception {
  String json="{\"nombre\":\"Ana Pérez\",\"correo\":\"ana@example.com\",\"telefono\":\"+56912345678\",\"area\":\"Tecnología\",\"aniosExperiencia\":4,\"resumen\":\"Experiencia profesional en desarrollo y coordinación de equipos.\",\"linkedin\":\"https://linkedin.com/in/ana\",\"estado\":\"Postulada\",\"registradaPor\":\"Evaluadora\"}";
  String created=mvc.perform(post("/api/candidatas").contentType(MediaType.APPLICATION_JSON).content(json))
      .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long id=mapper.readTree(created).get("id").asLong();
  mvc.perform(get("/api/candidatas/{id}",id)).andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Ana Pérez"));
  mvc.perform(get("/api/candidatas")).andExpect(status().isOk()).andExpect(jsonPath("$[0].correo").value("ana@example.com"));
  mvc.perform(put("/api/candidatas/{id}",id).contentType(MediaType.APPLICATION_JSON).content(json.replace("Ana Pérez","Ana Pérez Actualizada"))).andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Ana Pérez Actualizada"));
  mvc.perform(patch("/api/candidatas/{id}/estado",id).contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"Seleccionada\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("Seleccionada"));
  mvc.perform(delete("/api/candidatas/{id}",id)).andExpect(status().isNoContent());
 }
 @Test void correoDuplicadoDevuelve409() throws Exception {
  String json="{\"nombre\":\"Ana Pérez\",\"correo\":\"ana@example.com\",\"telefono\":\"+56912345678\",\"area\":\"Tecnología\",\"aniosExperiencia\":4,\"resumen\":\"Experiencia profesional en desarrollo y coordinación de equipos.\",\"linkedin\":\"https://linkedin.com/in/ana\",\"estado\":\"Postulada\",\"registradaPor\":\"Evaluadora\"}";
  mvc.perform(post("/api/candidatas").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isCreated());
  mvc.perform(post("/api/candidatas").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isConflict());
 }

 @Test void correoDuplicadoIgnoraMayusculas() throws Exception {
  String json="{\"nombre\":\"Ana Pérez\",\"correo\":\"ana@example.com\",\"telefono\":\"+56912345678\",\"area\":\"Tecnología\",\"aniosExperiencia\":4,\"resumen\":\"Experiencia profesional en desarrollo y coordinación de equipos.\",\"linkedin\":\"https://linkedin.com/in/ana\",\"estado\":\"Postulada\",\"registradaPor\":\"Evaluadora\"}";
  mvc.perform(post("/api/candidatas").contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isCreated());
  mvc.perform(post("/api/candidatas").contentType(MediaType.APPLICATION_JSON).content(json.replace("ana@example.com","ANA@EXAMPLE.COM")))
      .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("Ya existe una candidata con ese correo."));
 }
 @Test void actualizarConservandoCorreoPropioNoDevuelve409() throws Exception {
  String json="{\"nombre\":\"Ana Pérez\",\"correo\":\"ana@example.com\",\"telefono\":\"+56912345678\",\"area\":\"Tecnología\",\"aniosExperiencia\":4,\"resumen\":\"Experiencia profesional en desarrollo y coordinación de equipos.\",\"linkedin\":\"https://linkedin.com/in/ana\",\"estado\":\"Postulada\",\"registradaPor\":\"Evaluadora\"}";
  String created=mvc.perform(post("/api/candidatas").contentType(MediaType.APPLICATION_JSON).content(json))
      .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long id=mapper.readTree(created).get("id").asLong();
  mvc.perform(put("/api/candidatas/{id}",id).contentType(MediaType.APPLICATION_JSON).content(json))
      .andExpect(status().isOk()).andExpect(jsonPath("$.correo").value("ana@example.com"));
 }
 @Test void actualizarConCorreoDeOtraCandidataDevuelve409() throws Exception {
  String ana="{\"nombre\":\"Ana Pérez\",\"correo\":\"ana@example.com\",\"telefono\":\"+56912345678\",\"area\":\"Tecnología\",\"aniosExperiencia\":4,\"resumen\":\"Experiencia profesional en desarrollo y coordinación de equipos.\",\"linkedin\":\"https://linkedin.com/in/ana\",\"estado\":\"Postulada\",\"registradaPor\":\"Evaluadora\"}";
  String beatriz=ana.replace("Ana Pérez","Beatriz Soto").replace("ana@example.com","beatriz@example.com");
  mvc.perform(post("/api/candidatas").contentType(MediaType.APPLICATION_JSON).content(ana))
      .andExpect(status().isCreated());
  String createdBeatriz=mvc.perform(post("/api/candidatas").contentType(MediaType.APPLICATION_JSON).content(beatriz))
      .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long idBeatriz=mapper.readTree(createdBeatriz).get("id").asLong();
  String cambio=beatriz.replace("beatriz@example.com","ana@example.com");
  mvc.perform(put("/api/candidatas/{id}",idBeatriz).contentType(MediaType.APPLICATION_JSON).content(cambio))
      .andExpect(status().isConflict());
 }
}
