package com.hms;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HospitalApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminWorkflowPagesRender() throws Exception {
        mockMvc.perform(get("/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/appointment/list")).andExpect(status().isOk());
        mockMvc.perform(get("/prescription/list")).andExpect(status().isOk());
        mockMvc.perform(get("/dashboard/viewBills")).andExpect(status().isOk());
        mockMvc.perform(get("/inventory")).andExpect(status().isOk());
        mockMvc.perform(get("/reports")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "PATIENT")
    void patientCannotOpenAdminReports() throws Exception {
        mockMvc.perform(get("/reports")).andExpect(status().isForbidden());
    }
}
