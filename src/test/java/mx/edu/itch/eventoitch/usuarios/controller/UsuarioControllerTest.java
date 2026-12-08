package mx.edu.itch.eventoitch.usuarios.controller;

import mx.edu.itch.eventoitch.usuarios.repository.UsuarioRepository;
import mx.edu.itch.eventoitch.usuarios.security.TokensDePrueba;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de integración de la API con la cadena de seguridad real y H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UsuarioControllerTest {

    private static final String URL = "/api/v1/usuarios";
    private static final String USUARIO_JSON = """
            {"nombre":"Ana","apellidos":"López","numeroControl":"21520001",
             "email":"ana@itch.edu.mx","telefono":"7471234567","tipoUsuario":"ESTUDIANTE"}
            """;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UsuarioRepository repository;

    @AfterEach
    void limpiar() {
        repository.deleteAll();
    }

    @Test
    void sinTokenResponde401ConFormatoComun() throws Exception {
        mvc.perform(get(URL))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.ruta").value(URL))
                .andExpect(jsonPath("$.detalles").isArray());
    }

    @Test
    void refreshTokenNoDaAcceso() throws Exception {
        mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + TokensDePrueba.refresh(1, "ADMINISTRADOR")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Token inválido o expirado"));
    }

    @Test
    void healthEsPublico() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void estudianteNoPuedeCrearUsuarios() throws Exception {
        mvc.perform(json(post(URL), "ESTUDIANTE", 1).content(USUARIO_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void adminCreaUsuarioConLocation() throws Exception {
        mvc.perform(json(post(URL), "ADMINISTRADOR", 1).content(USUARIO_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, containsString(URL + "/")))
                .andExpect(jsonPath("$.estado").value(1));
    }

    @Test
    void validacionDevuelveDetallesPorCampo() throws Exception {
        mvc.perform(json(post(URL), "ADMINISTRADOR", 1).content("{\"email\":\"no-es-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles", hasSize(5)));
    }

    @Test
    void listarFiltraPorNombreCompletoYTipo() throws Exception {
        crear("Ana", "López Ramírez", "21520001", "ana@itch.edu.mx", "7471234567", "ESTUDIANTE");
        crear("Luis", "Ana Torres", "21520002", "luis@itch.edu.mx", "7470000000", "DOCENTE");
        crear("Marta", "Ruiz", "21520003", "marta@itch.edu.mx", null, "ESTUDIANTE");

        mvc.perform(get(URL).param("nombre", "ana").header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
        mvc.perform(get(URL).param("nombre", "  ANA LÓPEZ ").header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].numeroControl").value("21520001"));
        mvc.perform(get(URL).param("nombre", "ana").param("tipoUsuario", "DOCENTE")
                        .header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].nombre").value("Luis"));
    }

    @Test
    void listarFiltraPorNumeroControlEmailYTelefono() throws Exception {
        crear("Ana", "López", "21520001", "ana@itch.edu.mx", "7471234567", "ESTUDIANTE");
        crear("Marta", "Ruiz", "21520099", "marta@gmail.com", "7479999999", "ESTUDIANTE");

        mvc.perform(get(URL).param("numeroControl", "0099").header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(jsonPath("$.content[0].nombre").value("Marta"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
        mvc.perform(get(URL).param("email", "ITCH.EDU").header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(jsonPath("$.content[0].nombre").value("Ana"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
        mvc.perform(get(URL).param("telefono", "1234").header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void listarNoTrataComodinesComoComodinesNiMuestraInactivos() throws Exception {
        long id = crear("Ana", "López", "21520001", "ana@itch.edu.mx", null, "ESTUDIANTE");

        mvc.perform(get(URL).param("nombre", "%").header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(jsonPath("$.page.totalElements").value(0));
        mvc.perform(delete(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)));
        mvc.perform(get(URL).param("nombre", "ana").header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    void soloAdministradorYOrganizadorPuedenListarUsuarios() throws Exception {
        for (String rol : new String[]{"ESTUDIANTE", "INVITADO", "DOCENTE"}) {
            mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, bearer(rol, 1)))
                    .andExpect(status().isForbidden());
        }
        for (String rol : new String[]{"ADMINISTRADOR", "ORGANIZADOR"}) {
            mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, bearer(rol, 1)))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void adminDaDeBajaVeLosInactivosYLosReactiva() throws Exception {
        long id = crearUsuario();
        String admin = bearer("ADMINISTRADOR", 1);

        mvc.perform(delete(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isNoContent());
        mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(jsonPath("$.page.totalElements").value(0));
        mvc.perform(get(URL).param("estado", "0").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(jsonPath("$.content[0].id").value(id))
                .andExpect(jsonPath("$.content[0].estado").value(0));

        mvc.perform(post(URL + "/" + id + "/reactivacion").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(1));
        mvc.perform(get(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk());
        mvc.perform(post(URL + "/" + id + "/reactivacion").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isConflict());
    }

    @Test
    void autorregistroNoReactivaPeroElAdministradorSi() throws Exception {
        long id = crearUsuario();
        String admin = bearer("ADMINISTRADOR", 1);
        mvc.perform(delete(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, admin));

        mvc.perform(post("/api/v1/interno/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TokensDePrueba.servicio("ms-autenticacion"))
                        .content(USUARIO_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value(containsString("solo un administrador")));
        mvc.perform(json(post(URL), "ADMINISTRADOR", 1).content(USUARIO_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.fechaBaja").isNotEmpty());
    }

    @Test
    void soloElAdministradorReactiva() throws Exception {
        long id = crearUsuario();
        mvc.perform(delete(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)));

        mvc.perform(post(URL + "/" + id + "/reactivacion").header(HttpHeaders.AUTHORIZATION, bearer("ORGANIZADOR", 2)))
                .andExpect(status().isForbidden());
    }

    @Test
    void listarConEstadoInvalidoResponde400() throws Exception {
        mvc.perform(get(URL).param("estado", "2").header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listarConTipoInvalidoResponde400() throws Exception {
        mvc.perform(get(URL).param("tipoUsuario", "ALUMNO").header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void usuarioConsultaSuPerfilPeroNoElDeOtro() throws Exception {
        long id = crearUsuario();

        mvc.perform(get(URL + "/me").header(HttpHeaders.AUTHORIZATION, bearer("ESTUDIANTE", id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
        mvc.perform(get(URL + "/" + (id + 100)).header(HttpHeaders.AUTHORIZATION, bearer("ESTUDIANTE", id)))
                .andExpect(status().isForbidden());
    }

    @Test
    void elOrganizadorConsultaAOtroUsuarioPeroNoLoModifica() throws Exception {
        long id = crearUsuario();

        mvc.perform(get(URL + "/" + id)).andExpect(status().isUnauthorized());
        mvc.perform(get(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, bearer("ORGANIZADOR", id + 100)))
                .andExpect(status().isOk());
        mvc.perform(get(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, bearer("DOCENTE", id + 100)))
                .andExpect(status().isForbidden());
        mvc.perform(json(put(URL + "/" + id), "ORGANIZADOR", id + 100).content(USUARIO_JSON))
                .andExpect(status().isForbidden());
        mvc.perform(multipart(HttpMethod.PUT, URL + "/" + id + "/fotografia")
                        .file(new MockMultipartFile("archivo", "f.png", "image/png", new byte[]{1}))
                        .header(HttpHeaders.AUTHORIZATION, bearer("ORGANIZADOR", id + 100)))
                .andExpect(status().isForbidden());
    }

    @Test
    void elUsuarioQuitaSuTelefonoConTextoVacioYSinElCampoNoCambia() throws Exception {
        long id = crearUsuario();

        mvc.perform(json(patch(URL + "/me"), "ESTUDIANTE", id).content("{\"nombre\":\"Ana María\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.telefono").value("7471234567"));
        mvc.perform(json(patch(URL + "/me"), "ESTUDIANTE", id).content("{\"telefono\":\"\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.telefono").doesNotExist());
        mvc.perform(json(patch(URL + "/me"), "ESTUDIANTE", id).content("{\"telefono\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles[0].campo").value("telefono"));
    }

    @Test
    void unAdministradorNoSeDaDeBajaNiSeQuitaElRol() throws Exception {
        long admin = crear("Lucía", "Admin", "ADM0001", "admin@itch.edu.mx", null, "ADMINISTRADOR");
        String comoEstudiante = """
                {"nombre":"Lucía","apellidos":"Admin","numeroControl":"ADM0001","email":"admin@itch.edu.mx",
                 "telefono":null,"tipoUsuario":"ESTUDIANTE"}
                """;

        mvc.perform(delete(URL + "/" + admin).header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", admin)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("No puedes darte de baja a ti mismo"));
        mvc.perform(json(put(URL + "/" + admin), "ADMINISTRADOR", admin).content(comoEstudiante))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("No puedes quitarte el rol de administrador"));
        mvc.perform(json(put(URL + "/" + admin), "ADMINISTRADOR", admin)
                        .content(comoEstudiante.replace("ESTUDIANTE", "ADMINISTRADOR").replace("Admin\"", "Admin Pérez\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apellidos").value("Admin Pérez"));
    }

    @Test
    void eliminarYVolverACrearReactivaElMismoRegistro() throws Exception {
        long id = crearUsuario();

        mvc.perform(delete(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(status().isNoContent());
        mvc.perform(get(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(status().isNotFound());
        mvc.perform(json(post(URL), "ADMINISTRADOR", 1).content(USUARIO_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void usuarioSubeYConsultaSuFotografia() throws Exception {
        long id = crearUsuario();
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 1, 2, 3};
        var archivo = new MockMultipartFile("archivo", "foto.png", "image/png", png);

        mvc.perform(multipart(HttpMethod.PUT, URL + "/" + id + "/fotografia").file(archivo)
                        .header(HttpHeaders.AUTHORIZATION, bearer("ESTUDIANTE", id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotografia").value(endsWith(".png")));
        mvc.perform(get(URL + "/" + id + "/fotografia").header(HttpHeaders.AUTHORIZATION, bearer("DOCENTE", 99)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png"))
                .andExpect(content().bytes(png));
    }

    @Test
    void servicioUsaEndpointsInternosPeroNoLosPublicos() throws Exception {
        String servicio = "Bearer " + TokensDePrueba.servicio("ms-autenticacion");

        String respuesta = mvc.perform(post("/api/v1/interno/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.AUTHORIZATION, servicio).content(USUARIO_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(respuesta.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mvc.perform(get("/api/v1/interno/usuarios/" + id).header(HttpHeaders.AUTHORIZATION, servicio))
                .andExpect(status().isOk());
        mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, servicio))
                .andExpect(status().isForbidden());
    }

    @Test
    void servicioBuscaUsuarioActivoPorEmail() throws Exception {
        String servicio = "Bearer " + TokensDePrueba.servicio("ms-autenticacion");
        long id = crearUsuario();

        mvc.perform(get("/api/v1/interno/usuarios").param("email", " ANA@itch.edu.mx ")
                        .header(HttpHeaders.AUTHORIZATION, servicio))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
        mvc.perform(get("/api/v1/interno/usuarios").param("email", "nadie@itch.edu.mx")
                        .header(HttpHeaders.AUTHORIZATION, servicio))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/interno/usuarios").param("email", "ana@itch.edu.mx")
                        .header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(status().isForbidden());
    }

    @Test
    void usuarioNoPuedeUsarEndpointsInternos() throws Exception {
        mvc.perform(get("/api/v1/interno/usuarios/1").header(HttpHeaders.AUTHORIZATION, bearer("ADMINISTRADOR", 1)))
                .andExpect(status().isForbidden());
    }

    private long crearUsuario() throws Exception {
        return crear("Ana", "López", "21520001", "ana@itch.edu.mx", "7471234567", "ESTUDIANTE");
    }

    private long crear(String nombre, String apellidos, String numeroControl, String email, String telefono,
                       String tipoUsuario) throws Exception {
        String cuerpo = """
                {"nombre":"%s","apellidos":"%s","numeroControl":"%s","email":"%s","telefono":%s,"tipoUsuario":"%s"}
                """.formatted(nombre, apellidos, numeroControl, email, telefono == null ? "null" : "\"" + telefono + "\"",
                tipoUsuario);
        String respuesta = mvc.perform(json(post(URL), "ADMINISTRADOR", 1).content(cuerpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(respuesta.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder builder, String rol, long id) {
        return builder.contentType(MediaType.APPLICATION_JSON).header(HttpHeaders.AUTHORIZATION, bearer(rol, id));
    }

    private static String bearer(String rol, long id) {
        return "Bearer " + TokensDePrueba.access(id, rol);
    }
}
