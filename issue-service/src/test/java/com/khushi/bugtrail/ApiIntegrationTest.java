package com.khushi.bugtrail;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:test", "eureka.client.enabled=false"})
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mvc.perform(get("/api/issues")).andExpect(status().isUnauthorized());
    }

    @Test
    void registerLoginAndCreateIssue() throws Exception {
        String user = "{\"email\":\"a@test.com\",\"password\":\"password123\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(user))
                .andExpect(status().isCreated());
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(user))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = json.readTree(body).get("token").asText();

        String issue = "{\"title\":\"Crash\",\"description\":\"App crashes\",\"priority\":\"HIGH\"}";
        mvc.perform(post("/api/issues").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(issue))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"));
        mvc.perform(get("/api/issues?q=cra").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1));
        mvc.perform(patch("/api/issues/1/assignee").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"developerId\":1}"))
                .andExpect(status().isForbidden());
    }
}
