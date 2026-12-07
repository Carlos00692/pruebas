package com.bibliouni.controlador;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MaterialControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Crea un material por la API y devuelve el id asignado. */
    private long crearMaterial(String titulo, String autor, String isbn, int ejemplares) throws Exception {
        String cuerpo = """
                {"titulo": "%s", "autor": "%s", "isbn": "%s", "ejemplaresDisponibles": %d}
                """.formatted(titulo, autor, isbn, ejemplares);
        String respuesta = mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(respuesta, "$.id")).longValue();
    }

    // ---------- GET /api/materiales ----------

    @Test
    @DisplayName("GET /api/materiales devuelve 200 y una lista JSON")
    void listar_cuandoHayMateriales_devuelveListaJson() throws Exception {
        crearMaterial("Ingeniería de software", "Ian Sommerville", "978-0-1", 2);

        mockMvc.perform(get("/api/materiales"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].titulo").isString());
    }

    // ---------- GET /api/materiales/{id} ----------

    @Test
    @DisplayName("GET /api/materiales/{id} devuelve 200 y el material correcto")
    void obtener_cuandoExiste_devuelveElMaterial() throws Exception {
        long id = crearMaterial("Clean Code", "Robert Martin", "978-0-2", 4);

        mockMvc.perform(get("/api/materiales/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titulo").value("Clean Code"))
                .andExpect(jsonPath("$.autor").value("Robert Martin"))
                .andExpect(jsonPath("$.isbn").value("978-0-2"))
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(4));
    }

    @ParameterizedTest(name = "GET con id inexistente {0} devuelve 404")
    @ValueSource(longs = {-1, 0, 999999})
    void obtener_cuandoIdNoExiste_devuelve404(long id) throws Exception {
        mockMvc.perform(get("/api/materiales/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(jsonPath("$.error", containsString("Material no encontrado")));
    }

    @ParameterizedTest(name = "GET /{0} devuelve el material creado")
    @CsvSource({
            "Redes de computadores, Andrew Tanenbaum, 978-1-1, 1",
            "Bases de datos, Silberschatz, 978-1-2, 3",
            "Algoritmos, Thomas Cormen, 978-1-3, 10"
    })
    void obtener_cuandoSeCreaVariosMateriales_cadaUnoSeRecupera(String titulo, String autor, String isbn,
                                                               int ejemplares) throws Exception {
        long id = crearMaterial(titulo, autor, isbn, ejemplares);

        mockMvc.perform(get("/api/materiales/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value(titulo))
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(ejemplares));
    }

    @Test
    @DisplayName("GET con id no numérico devuelve 400")
    void obtener_cuandoIdNoEsNumerico_devuelve400() throws Exception {
        mockMvc.perform(get("/api/materiales/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400));
    }

    // ---------- POST /api/materiales ----------

    @Test
    @DisplayName("POST /api/materiales crea el material y devuelve 201")
    void crear_cuandoDatosValidos_devuelve201() throws Exception {
        String cuerpo = """
                {"titulo": "Refactoring", "autor": "Martin Fowler", "isbn": "978-0-3", "ejemplaresDisponibles": 2}
                """;

        mockMvc.perform(post("/api/materiales").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Refactoring"))
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(2));
    }

    @ParameterizedTest(name = "POST con título \"{0}\" devuelve 400")
    @ValueSource(strings = {"", "   "})
    void crear_cuandoTituloVacio_devuelve400(String titulo) throws Exception {
        String cuerpo = """
                {"titulo": "%s", "autor": "Alguien", "isbn": "978-0-4", "ejemplaresDisponibles": 1}
                """.formatted(titulo);

        mockMvc.perform(post("/api/materiales").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error", containsString("titulo")));
    }

    @Test
    @DisplayName("POST con ejemplares negativos devuelve 400")
    void crear_cuandoEjemplaresNegativos_devuelve400() throws Exception {
        String cuerpo = """
                {"titulo": "Libro", "autor": "Alguien", "isbn": "978-0-5", "ejemplaresDisponibles": -1}
                """;

        mockMvc.perform(post("/api/materiales").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("ejemplaresDisponibles")));
    }

    @Test
    @DisplayName("POST con JSON mal formado devuelve 400")
    void crear_cuandoJsonMalFormado_devuelve400() throws Exception {
        mockMvc.perform(post("/api/materiales").contentType(MediaType.APPLICATION_JSON).content("{titulo:"))
                .andExpect(status().isBadRequest());
    }

    // ---------- PUT /api/materiales/{id} ----------

    @Test
    @DisplayName("PUT /api/materiales/{id} actualiza el material y devuelve 200")
    void actualizar_cuandoExiste_devuelveMaterialActualizado() throws Exception {
        long id = crearMaterial("Titulo viejo", "Autor", "978-0-6", 1);
        String cuerpo = """
                {"titulo": "Titulo nuevo", "autor": "Autor", "isbn": "978-0-6", "ejemplaresDisponibles": 9}
                """;

        mockMvc.perform(put("/api/materiales/{id}", id).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titulo").value("Titulo nuevo"))
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(9));

        mockMvc.perform(get("/api/materiales/{id}", id))
                .andExpect(jsonPath("$.titulo").value("Titulo nuevo"));
    }

    @Test
    @DisplayName("PUT sobre un material inexistente devuelve 404")
    void actualizar_cuandoNoExiste_devuelve404() throws Exception {
        String cuerpo = """
                {"titulo": "X", "autor": "Y", "isbn": "978-0-7", "ejemplaresDisponibles": 1}
                """;

        mockMvc.perform(put("/api/materiales/{id}", 888888).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isNotFound());
    }

    // ---------- DELETE /api/materiales/{id} ----------

    @Test
    @DisplayName("DELETE /api/materiales/{id} elimina y devuelve 204; luego GET devuelve 404")
    void eliminar_cuandoExiste_devuelve204YYaNoSePuedeConsultar() throws Exception {
        long id = crearMaterial("Para borrar", "Autor", "978-0-8", 1);

        mockMvc.perform(delete("/api/materiales/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/materiales/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE sobre un material inexistente devuelve 404")
    void eliminar_cuandoNoExiste_devuelve404() throws Exception {
        mockMvc.perform(delete("/api/materiales/{id}", 777777))
                .andExpect(status().isNotFound());
    }
}
