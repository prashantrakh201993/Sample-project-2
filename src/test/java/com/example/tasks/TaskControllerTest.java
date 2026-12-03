package com.example.tasks;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void taskLifecycle() throws Exception {
        String location = mvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Write tests\",\"completed\":false}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Write tests"))
            .andExpect(jsonPath("$.completed").value(false))
            .andReturn().getResponse().getHeader("Location");

        mvc.perform(get(location))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Write tests"));
        mvc.perform(get("/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.title == 'Write tests')]").isNotEmpty());
        mvc.perform(put(location)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Tests written\",\"completed\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.completed").value(true));
        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
        mvc.perform(delete(location)).andExpect(status().isNotFound());
        mvc.perform(put(location)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Missing\",\"completed\":false}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidRequests() throws Exception {
        mvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\" \",\"completed\":false}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Missing completion state\"}"))
            .andExpect(status().isBadRequest());
    }
}
