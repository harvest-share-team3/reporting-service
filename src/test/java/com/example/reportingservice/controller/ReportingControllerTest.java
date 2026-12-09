package com.example.reportingservice.controller;

import com.example.reportingservice.config.SecurityConfig;
import com.example.reportingservice.model.MonthlyReport;
import com.example.reportingservice.service.ReportingService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReportingController.class)
@Import(SecurityConfig.class)
class ReportingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportingService reportingService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void donorCanAccessReport() throws Exception {

        when(reportingService.generateReport(
                eq("david"), eq(2026), eq(12), anyString()))
                .thenReturn(new MonthlyReport(
                        "david", 2026, 12, 0, 0, List.of()));

        mockMvc.perform(get("/reports/monthly")
                .param("year", "2026")
                .param("month", "12")
                .with(jwt()
                    .jwt(token -> token.claim(
                        "preferred_username", "david"))
                    .authorities(
                        new SimpleGrantedAuthority("ROLE_donor"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.restaurant").value("david"))
                .andExpect(jsonPath("$.totalDonations").value(0));
    }

    @Test
    void volunteerCannotAccessReport() throws Exception {

        mockMvc.perform(get("/reports/monthly")
                .param("year", "2026")
                .param("month", "12")
                .with(jwt().authorities(
                    new SimpleGrantedAuthority("ROLE_volunteer"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(reportingService);
    }

    @Test
    void unauthenticatedUserCannotAccessReport() throws Exception {

        mockMvc.perform(get("/reports/monthly")
                .param("year", "2026")
                .param("month", "12"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(reportingService);
    }

    @Test
    void invalidMonthIsRejected() throws Exception {

        mockMvc.perform(get("/reports/monthly")
                .param("year", "2026")
                .param("month", "13")
                .with(jwt().authorities(
                    new SimpleGrantedAuthority("ROLE_donor"))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reportingService);
    }
}
