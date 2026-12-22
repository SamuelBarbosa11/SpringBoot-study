package com.example.foxrescue.fox.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;

import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FoxControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registersAndReadsARescuedFox() throws Exception {
        mockMvc.perform(post("/api/foxes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "  Luna  ",
                                  "species": "RED",
                                  "ageMonths": 12
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/foxes/")))
                .andExpect(jsonPath("$.name").value("Luna"))
                .andExpect(jsonPath("$.status").value("IN_CARE"));

        mockMvc.perform(get("/api/foxes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].species").value("RED"));
    }

    @Test
    void returnsConsistentDetailsWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/foxes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " ",
                                  "species": "ARCTIC",
                                  "ageMonths": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors", hasKey("name")))
                .andExpect(jsonPath("$.fieldErrors", hasKey("ageMonths")));
    }

    @Test
    void returnsNotFoundForAnUnknownFox() throws Exception {
        mockMvc.perform(get("/api/foxes/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/api/foxes/99999"));
    }

    @Test
    void updatesAndDeletesARescuedFox() throws Exception {
        String location = mockMvc.perform(post("/api/foxes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Luna",
                                  "species": "RED",
                                  "ageMonths": 12
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");
        String id = URI.create(location).getPath().substring("/api/foxes/".length());

        mockMvc.perform(put("/api/foxes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "  Aurora  ",
                                  "species": "ARCTIC",
                                  "ageMonths": 18
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aurora"))
                .andExpect(jsonPath("$.species").value("ARCTIC"))
                .andExpect(jsonPath("$.ageMonths").value(18));

        mockMvc.perform(delete("/api/foxes/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/foxes/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void exposesOpenApiDocumentationAndSwaggerUiAtConfiguredPaths() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/foxes'].post").exists())
                .andExpect(jsonPath("$.paths['/api/foxes'].get").exists())
                .andExpect(jsonPath("$.paths['/api/foxes/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/foxes/{id}'].put").exists())
                .andExpect(jsonPath("$.paths['/api/foxes/{id}'].delete").exists())
                .andExpect(jsonPath("$.paths['/api/foxes'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/foxes/{id}'].delete.responses['204']").exists());

        mockMvc.perform(get("/docs"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("/swagger-ui/index.html")));
    }

    @Test
    void exposesTheActuatorHealthCheck() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
