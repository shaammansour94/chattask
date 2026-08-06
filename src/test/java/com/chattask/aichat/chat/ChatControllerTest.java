package com.chattask.aichat.chat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "chat.openai.mock-enabled=true")
class ChatControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsMockResponseWhenMockModeIsEnabled() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType("application/json")
                        .content("{\"prompt\":\"Hello\",\"history\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Hello")))
                .andExpect(jsonPath("$.model").value("mock"));
    }

    @Test
    void rejectsEmptyPrompt() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType("application/json")
                        .content("{\"prompt\":\"\",\"history\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed."));
    }
}
