package mx.edu.itch.eventoitch.usuarios.controller;

import mx.edu.itch.eventoitch.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Con {@code seguridad.jwt.habilitada=false} los endpoints, incluidos los de administrador, responden sin token.
 */
@SpringBootTest(properties = "seguridad.jwt.habilitada=false")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SinSeguridadTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UsuarioRepository repository;

    @AfterEach
    void limpiar() {
        repository.deleteAll();
    }

    @Test
    void permiteCrearYListarSinToken() throws Exception {
        mvc.perform(post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nombre":"Ana","apellidos":"López","numeroControl":"21520001",
                         "email":"ana@itch.edu.mx","telefono":"7471234567","tipoUsuario":"ESTUDIANTE"}
                        """))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/usuarios")).andExpect(status().isOk());
    }
}
