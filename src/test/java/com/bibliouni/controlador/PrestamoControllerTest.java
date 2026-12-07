package com.bibliouni.controlador;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PrestamoControllerTest {

    private static final String FECHA_PRESTAMO = "2026-11-03";

    @Autowired
    private MockMvc mockMvc;

    private long crear(String ruta, String cuerpo) throws Exception {
        String respuesta = mockMvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(respuesta, "$.id")).longValue();
    }

    private long crearUsuario() throws Exception {
        return crear("/api/usuarios", """
                {"nombre": "Ana Pérez", "correo": "ana.perez@uniempresarial.edu.co"}
                """);
    }

    private long crearMaterial(int ejemplares) throws Exception {
        return crear("/api/materiales", """
                {"titulo": "Cálculo diferencial", "autor": "Marta Ruiz", "isbn": "978-9-1", "ejemplaresDisponibles": %d}
                """.formatted(ejemplares));
    }

    private String solicitud(long usuarioId, long materialId) {
        return """
                {"usuarioId": %d, "materialId": %d, "fechaPrestamo": "%s"}
                """.formatted(usuarioId, materialId, FECHA_PRESTAMO);
    }

    private long registrarPrestamo(long usuarioId, long materialId) throws Exception {
        return crear("/api/prestamos", solicitud(usuarioId, materialId));
    }

    // ---------- POST /api/prestamos ----------

    @Test
    @DisplayName("POST /api/prestamos crea el préstamo, vence en 7 días y devuelve 201")
    void registrar_cuandoDatosValidos_devuelve201() throws Exception {
        long usuario = crearUsuario();
        long material = crearMaterial(2);

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content(solicitud(usuario, material)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.usuarioId").value(usuario))
                .andExpect(jsonPath("$.materialId").value(material))
                .andExpect(jsonPath("$.fechaPrestamo").value(FECHA_PRESTAMO))
                .andExpect(jsonPath("$.fechaVencimiento").value("2026-11-10"))
                .andExpect(jsonPath("$.fechaDevolucion").doesNotExist());

        mockMvc.perform(get("/api/materiales/{id}", material))
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(1));
    }

    @Test
    @DisplayName("POST con usuario inexistente devuelve 404")
    void registrar_cuandoUsuarioNoExiste_devuelve404() throws Exception {
        long material = crearMaterial(1);

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content(solicitud(999999, material)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", containsString("Usuario no encontrado")));
    }

    @Test
    @DisplayName("POST con material inexistente devuelve 404")
    void registrar_cuandoMaterialNoExiste_devuelve404() throws Exception {
        long usuario = crearUsuario();

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content(solicitud(usuario, 999999)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", containsString("Material no encontrado")));
    }

    @Test
    @DisplayName("POST con material sin ejemplares devuelve 409")
    void registrar_cuandoMaterialSinEjemplares_devuelve409() throws Exception {
        long usuario = crearUsuario();
        long material = crearMaterial(0);

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content(solicitud(usuario, material)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.estado").value(409));
    }

    @Test
    @DisplayName("POST del cuarto préstamo activo devuelve 409")
    void registrar_cuandoSuperaElLimiteDeTresPrestamos_devuelve409() throws Exception {
        long usuario = crearUsuario();
        long material = crearMaterial(10);
        for (int i = 0; i < 3; i++) {
            registrarPrestamo(usuario, material);
        }

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content(solicitud(usuario, material)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", containsString("3 préstamos activos")));
    }

    @Test
    @DisplayName("POST sin usuarioId devuelve 400 por validación")
    void registrar_cuandoFaltaUsuarioId_devuelve400() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"materialId\": 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("usuarioId")));
    }

    // ---------- GET ----------

    @Test
    @DisplayName("GET /api/prestamos devuelve 200 y una lista JSON")
    void listar_cuandoHayPrestamos_devuelveListaJson() throws Exception {
        registrarPrestamo(crearUsuario(), crearMaterial(1));

        mockMvc.perform(get("/api/prestamos"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$[0].fechaVencimiento").isString());
    }

    @Test
    @DisplayName("GET /api/prestamos/{id} devuelve 200 y el préstamo correcto")
    void obtener_cuandoExiste_devuelveElPrestamo() throws Exception {
        long usuario = crearUsuario();
        long material = crearMaterial(1);
        long id = registrarPrestamo(usuario, material);

        mockMvc.perform(get("/api/prestamos/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.usuarioId").value(usuario))
                .andExpect(jsonPath("$.materialId").value(material));
    }

    @Test
    @DisplayName("GET de un préstamo inexistente devuelve 404")
    void obtener_cuandoNoExiste_devuelve404() throws Exception {
        mockMvc.perform(get("/api/prestamos/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estado").value(404));
    }

    // ---------- PUT /api/prestamos/{id}/devolucion ----------

    @ParameterizedTest(name = "Devolución {0} días después del préstamo: multa {1}")
    @CsvSource({
            "0, 0",
            "7, 0",
            "8, 1000",
            "10, 3000",
            "17, 10000"
    })
    void devolver_segunLaFechaDeDevolucion_calculaLaMulta(int diasDespues, long multaEsperada) throws Exception {
        long id = registrarPrestamo(crearUsuario(), crearMaterial(1));
        String fecha = LocalDate.parse(FECHA_PRESTAMO).plusDays(diasDespues).toString();

        mockMvc.perform(put("/api/prestamos/{id}/devolucion", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fechaDevolucion\": \"" + fecha + "\"}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.multa").value(multaEsperada))
                .andExpect(jsonPath("$.prestamo.id").value(id))
                .andExpect(jsonPath("$.prestamo.fechaDevolucion").value(fecha));
    }

    @Test
    @DisplayName("PUT devolución repone el ejemplar del material")
    void devolver_cuandoSeDevuelve_reponeElEjemplar() throws Exception {
        long material = crearMaterial(1);
        long id = registrarPrestamo(crearUsuario(), material);
        mockMvc.perform(get("/api/materiales/{id}", material))
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(0));

        mockMvc.perform(put("/api/prestamos/{id}/devolucion", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fechaDevolucion\": \"2026-11-05\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/materiales/{id}", material))
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(1));
    }

    @Test
    @DisplayName("PUT devolución de un préstamo ya devuelto devuelve 409")
    void devolver_cuandoYaFueDevuelto_devuelve409() throws Exception {
        long id = registrarPrestamo(crearUsuario(), crearMaterial(1));
        String cuerpo = "{\"fechaDevolucion\": \"2026-11-05\"}";
        mockMvc.perform(put("/api/prestamos/{id}/devolucion", id).contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo)).andExpect(status().isOk());

        mockMvc.perform(put("/api/prestamos/{id}/devolucion", id).contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("PUT devolución de un préstamo inexistente devuelve 404")
    void devolver_cuandoNoExiste_devuelve404() throws Exception {
        mockMvc.perform(put("/api/prestamos/{id}/devolucion", 999999).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fechaDevolucion\": \"2026-11-05\"}"))
                .andExpect(status().isNotFound());
    }
}
