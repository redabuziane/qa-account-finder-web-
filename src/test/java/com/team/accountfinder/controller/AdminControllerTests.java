package com.team.accountfinder.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import accountfinder.QaAccountFinderWebApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {AdminController.class, AccountController.class})
@ContextConfiguration(classes = QaAccountFinderWebApplication.class)
@ActiveProfiles("test")
class AdminControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void adminDashboardRemainsForbiddenUntilAuthenticationIsConfigured()
            throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("admin-access-denied"));
    }

    @Test
    void adminPreviewDisplaysTheReadOnlyDashboard() throws Exception {
        mockMvc.perform(get("/admin/preview"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin"));
    }

    @Test
    void qaDashboardRemainsAvailable() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }
}
