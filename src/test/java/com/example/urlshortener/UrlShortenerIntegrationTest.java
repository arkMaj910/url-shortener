package com.example.urlshortener;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class UrlShortenerIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private String json(String url, String alias) {
        return alias == null
                ? "{\"url\":\"" + url + "\"}"
                : "{\"url\":\"" + url + "\",\"customAlias\":\"" + alias + "\"}";
    }

    @Test
    void shortenRedirectAndCountClicks() throws Exception {
        String body = mvc.perform(post("/api/urls").contentType(MediaType.APPLICATION_JSON)
                        .content(json("https://example.com/hello", null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortUrl", startsWith("http://localhost:8080/")))
                .andReturn().getResponse().getContentAsString();

        JsonNode node = mapper.readTree(body);
        String code = node.get("shortCode").asText();

        mvc.perform(get("/" + code))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com/hello"));
        mvc.perform(get("/" + code)).andExpect(status().isFound());

        mvc.perform(get("/api/urls/" + code))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clickCount").value(2));
    }

    @Test
    void customAliasConflictReturns409() throws Exception {
        mvc.perform(post("/api/urls").contentType(MediaType.APPLICATION_JSON)
                        .content(json("https://example.com/a", "my-alias")))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/urls").contentType(MediaType.APPLICATION_JSON)
                        .content(json("https://example.com/b", "my-alias")))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsNonHttpUrls() throws Exception {
        mvc.perform(post("/api/urls").contentType(MediaType.APPLICATION_JSON)
                        .content(json("ftp://example.com/file", null)))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/urls").contentType(MediaType.APPLICATION_JSON)
                        .content(json("javascript:alert(1)", null)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownCodeReturns404() throws Exception {
        mvc.perform(get("/doesNotExist")).andExpect(status().isNotFound());
    }

    @Test
    void deleteRemovesLink() throws Exception {
        mvc.perform(post("/api/urls").contentType(MediaType.APPLICATION_JSON)
                .content(json("https://example.com/del", "to-delete"))).andExpect(status().isCreated());
        mvc.perform(delete("/api/urls/to-delete")).andExpect(status().isNoContent());
        mvc.perform(get("/to-delete")).andExpect(status().isNotFound());
    }
}
