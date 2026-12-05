package com.khushi.notification;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:notes", "eureka.client.enabled=false",
        "app.jwt.secret=test-only-secret-test-only-secret-123", "app.internal-key=test-key"})
@AutoConfigureMockMvc
class NotificationTest {

    private static final String BODY = "{\"issueId\":1,\"message\":\"Created\"}";

    @Autowired MockMvc mvc;

    @Test
    void wrongKeyIsRejected() throws Exception {
        mvc.perform(post("/internal/notifications").header("X-Internal-Key", "wrong")
                .contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isForbidden());
    }

    @Test
    void correctKeyIsAccepted() throws Exception {
        mvc.perform(post("/internal/notifications").header("X-Internal-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isCreated());
    }
}
