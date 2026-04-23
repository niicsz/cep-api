package br.com.niicsz.cepapi.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.wiremock.integrations.testcontainers.WireMockContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class CepEndpointIntegrationTest {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0");

    @Container
    static WireMockContainer wireMockContainer = new WireMockContainer("wiremock/wiremock:3.3.1")
            .withMappingFromResource("cep-sucesso", CepEndpointIntegrationTest.class, "wiremock/cep-sucesso.json")
            .withMappingFromResource("cep-nao-encontrado", CepEndpointIntegrationTest.class, "wiremock/cep-nao-encontrado.json")
            .withMappingFromResource("cep-erro-provider", CepEndpointIntegrationTest.class, "wiremock/cep-erro-provider.json");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
        registry.add("viacep.url", wireMockContainer::getBaseUrl);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnAddressWhenCepIsFound() throws Exception {
        mockMvc.perform(get("/ceps/01001-000")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cep").value("01001-000"))
                .andExpect(jsonPath("$.logradouro").value("Praça da Sé"));
    }

    @Test
    void shouldReturn404WhenCepIsNotFound() throws Exception {
        mockMvc.perform(get("/ceps/99999-999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenCepFormatIsInvalid() throws Exception {
        mockMvc.perform(get("/ceps/1234567")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn500WhenProviderIsUnavailable() throws Exception {
        mockMvc.perform(get("/ceps/00000-000")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }
}
