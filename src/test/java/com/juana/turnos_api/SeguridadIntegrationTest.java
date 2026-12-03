package com.juana.turnos_api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
public class SeguridadIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @Test
        void deberiaDevolver401SinToken() throws Exception {
            mockMvc.perform(get("/turnos"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void deberiaDejarVerProfesionalesSinToken() throws Exception {
            mockMvc.perform(get("/profesionales"))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        void deberiaDejarVerTurnosAUnCliente() throws Exception {
            mockMvc.perform(get("/turnos"))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "CLIENTE")
        void deberiaRechazarQueUnClienteVeaClientes() throws Exception {
            mockMvc.perform(get("/clientes"))
                    .andExpect(status().isForbidden());
        }

        @Test
        void deberiaRegistrarLoguearYUsarElToken() throws Exception {
            String credenciales = """
                {
                  "email": "test.seguridad@gmail.com",
                  "password": "Clave2026!"
                }
                """;

            mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(credenciales))
                    .andExpect(status().isCreated());

            MvcResult resultado = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(credenciales))
                    .andExpect(status().isOk())
                    .andReturn();
            String token = JsonPath.read(resultado.getResponse().getContentAsString(), "$.token");

            mockMvc.perform(get("/turnos").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
        }
}
