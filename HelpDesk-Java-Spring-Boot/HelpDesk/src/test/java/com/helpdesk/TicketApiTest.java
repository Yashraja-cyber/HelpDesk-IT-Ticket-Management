package com.helpdesk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.hasItem;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:helpdesk_test", "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class TicketApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test void healthCheck() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }

    @Test void rejectMissingReporter() throws Exception {
        mvc.perform(post("/api/tickets").contentType("application/json").content("{\"title\":\"Network issue\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.reporter").exists());
    }

    @Test void ticketLifecycleAndOverdueDetection() throws Exception {
        String response = mvc.perform(post("/api/tickets").contentType("application/json")
            .content("{\"title\":\"VPN issue\",\"reporter\":\"Demo user\",\"priority\":\"HIGH\",\"dueDate\":\"2020-01-01T12:00:00\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("OPEN"))
            .andReturn().getResponse().getContentAsString();
        int id = mapper.readTree(response).get("id").asInt();
        mvc.perform(get("/api/tickets/overdue")).andExpect(jsonPath("$[*].id",hasItem(id)));
        mvc.perform(patch("/api/tickets/"+id+"/status").contentType("application/json").content("\"RESOLVED\""))
            .andExpect(status().isOk()).andExpect(jsonPath("$.resolvedAt").isNotEmpty());
        mvc.perform(get("/api/tickets/overdue")).andExpect(jsonPath("$[?(@.id == "+id+")]").isEmpty());
        mvc.perform(delete("/api/tickets/"+id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tickets/"+id)).andExpect(status().isNotFound());
    }

    @Test void rejectInvalidStatus() throws Exception {
        mvc.perform(get("/api/tickets/status/INVALID")).andExpect(status().isBadRequest());
    }
}
