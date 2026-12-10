package com.fitness.tracker.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Shared helpers for end-to-end tests that call the real REST API on an H2 database.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class ApiTestSupport {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    protected JsonNode postJson(String url, Object body, HttpStatus expectedStatus) throws Exception {
        MvcResult result = mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is(expectedStatus.value()))
                .andReturn();
        return readBody(result);
    }

    protected JsonNode getJson(String url) throws Exception {
        return getJson(url, HttpStatus.OK);
    }

    protected JsonNode getJson(String url, HttpStatus expectedStatus) throws Exception {
        MvcResult result = mockMvc.perform(get(url))
                .andExpect(status().is(expectedStatus.value()))
                .andReturn();
        return readBody(result);
    }

    protected long createUser(Integer maxHeartRate) throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Map<String, Object> request = new HashMap<>();
        request.put("username", "user_" + suffix);
        request.put("email", "user_" + suffix + "@test.com");
        request.put("bodyWeightKg", 80.0);
        request.put("maxHeartRate", maxHeartRate);
        return postJson("/api/users", request, HttpStatus.CREATED).get("id").asLong();
    }

    private JsonNode readBody(MvcResult result) throws Exception {
        String content = result.getResponse().getContentAsString();
        return content.isBlank() ? objectMapper.nullNode() : objectMapper.readTree(content);
    }
}
