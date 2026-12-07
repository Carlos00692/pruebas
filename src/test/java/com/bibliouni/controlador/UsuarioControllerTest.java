package com.bibliouni.controlador;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /api/usuarios con correo válido devuelve 201 y GET lo recupera")
    void registrar_cuandoCorreoValido_devuelve201() throws Exception {
        String respuesta = mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"Luis Gómez\", \"correo\": \"luis@uniempresarial.edu.co\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.correo").value("luis@uniempresarial.edu.co"))
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(respuesta, "$.id")).longValue();

        mockMvc.perform(get("/api/usuarios/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Luis Gómez"));
    }

    @ParameterizedTest(name = "POST con correo inválido \"{0}\" devuelve 400")
    @ValueSource(strings = {"sin-arroba", "@sin-usuario.com", "usuario@", "usuario@dominio", "a b@dominio.com"})
    void registrar_cuandoCorreoInvalido_devuelve400(String correo) throws Exception {
        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"Prueba\", \"correo\": \"" + correo + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400));
    }

    @Test
    @DisplayName("GET /api/usuarios/{id} inexistente devuelve 404")
    void obtener_cuandoNoExiste_devuelve404() throws Exception {
        mockMvc.perform(get("/api/usuarios/{id}", 999999))
                .andExpect(status().isNotFound());
    }
}
