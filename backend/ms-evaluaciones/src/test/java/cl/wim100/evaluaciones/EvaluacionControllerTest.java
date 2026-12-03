package cl.wim100.evaluaciones;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:evaluaciones;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","spring.flyway.enabled=false"})
@AutoConfigureMockMvc
class EvaluacionControllerTest {
 @Autowired MockMvc mvc; @Autowired JdbcTemplate jdbc; @Autowired ObjectMapper mapper;
 @BeforeEach void seed() {
  jdbc.update("DELETE FROM puntajes_criterio"); jdbc.update("DELETE FROM evaluaciones"); jdbc.update("DELETE FROM registro_historial"); jdbc.update("DELETE FROM criterios");
  jdbc.update("INSERT INTO criterios(id,nombre,descripcion,peso,orden) VALUES(1,'Experiencia técnica','Técnica',25,1)");
  jdbc.update("INSERT INTO criterios(id,nombre,descripcion,peso,orden) VALUES(2,'Liderazgo','Liderazgo',25,2)");
  jdbc.update("INSERT INTO criterios(id,nombre,descripcion,peso,orden) VALUES(3,'Impacto','Impacto',20,3)");
  jdbc.update("INSERT INTO criterios(id,nombre,descripcion,peso,orden) VALUES(4,'Innovación','Innovación',15,4)");
  jdbc.update("INSERT INTO criterios(id,nombre,descripcion,peso,orden) VALUES(5,'Proyección','Proyección',15,5)");
 }
 @Test void creaConsultaActualizaSinDuplicar() throws Exception {
  String body="{\"candidataId\":10,\"evaluadoraClave\":\"eva1\",\"evaluadoraNombre\":\"Evaluadora 1\",\"observacionGeneral\":\"La candidata demuestra experiencia y potencial para el cargo.\",\"puntajes\":[{\"criterioId\":1,\"puntaje\":4,\"observacion\":\"Buen dominio técnico\"},{\"criterioId\":2,\"puntaje\":4,\"observacion\":\"Lidera iniciativas\"},{\"criterioId\":3,\"puntaje\":3,\"observacion\":\"Impacto positivo\"},{\"criterioId\":4,\"puntaje\":4,\"observacion\":\"Propone mejoras\"},{\"criterioId\":5,\"puntaje\":5,\"observacion\":\"Alto potencial\"}]}";
  String created=mvc.perform(post("/api/evaluaciones").contentType(MediaType.APPLICATION_JSON).content(body))
      .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long id=mapper.readTree(created).get("id").asLong();
  mvc.perform(post("/api/evaluaciones").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
  mvc.perform(get("/api/evaluaciones").param("candidataId","10")).andExpect(status().isOk()).andExpect(jsonPath("$[0].puntajes.length()").value(5));
  String edit=body.replace("Evaluadora 1","Ingrid Araya");
  mvc.perform(put("/api/evaluaciones/{id}",id).contentType(MediaType.APPLICATION_JSON).content(edit)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
  mvc.perform(get("/api/resultados/ranking")).andExpect(status().isOk()).andExpect(jsonPath("$[0].candidataId").value(10));
 }
 @Test void registraYListaHistorial() throws Exception {
  mvc.perform(post("/api/historial").contentType(MediaType.APPLICATION_JSON).content("{\"usuario\":\"Ingrid\",\"accion\":\"LOGIN\",\"detalle\":\"Inicio de sesión\"}")).andExpect(status().isCreated());
  mvc.perform(get("/api/historial")).andExpect(status().isOk()).andExpect(jsonPath("$[0].accion").value("LOGIN"));
 }
}
