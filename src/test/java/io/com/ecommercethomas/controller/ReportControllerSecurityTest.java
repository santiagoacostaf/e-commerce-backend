package io.com.ecommercethomas.controller;

import io.com.ecommercethomas.model.User;
import io.com.ecommercethomas.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ReportControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportService reportService;

    @Test
    @WithMockUser(roles = "ADMIN")
    public void getActiveProducts_AsAdmin_ShouldAllow() throws Exception {
        mockMvc.perform(get("/api/reports/active-products"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COMPRADOR")
    public void getActiveProducts_AsUser_ShouldDeny() throws Exception {
        mockMvc.perform(get("/api/reports/active-products"))
                .andExpect(status().isForbidden());
    }

    @Test
    public void getActiveProducts_Anonymous_ShouldDeny() throws Exception {
        mockMvc.perform(get("/api/reports/active-products"))
                .andExpect(status().isUnauthorized());
    }
}
