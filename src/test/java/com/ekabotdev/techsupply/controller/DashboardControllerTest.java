package com.ekabotdev.techsupply.controller;


import com.ekabotdev.techsupply.dashboard.controller.DashboardController;
import com.ekabotdev.techsupply.dashboard.dto.DashboardResponse;
import com.ekabotdev.techsupply.dashboard.service.DashboardService;
import com.ekabotdev.techsupply.user.auth.JwtAuthenticationFilter;
import com.ekabotdev.techsupply.user.config.SecurityConfig;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
@Import(SecurityConfig.class)
 class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() throws Exception {
        doAnswer(inv -> {
            ServletRequest req = inv.getArgument(0);
            ServletResponse res = inv.getArgument(1);
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }



    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnDashboardOverviewSuccessfully() throws Exception {

        DashboardResponse response = new DashboardResponse(
                12L,
                4L,
                85L,
                3L,
                1L,
                List.of()
        );

        when(dashboardService.getOverview()).thenReturn(response);
        mockMvc.perform(get("/api/v1/dashboard/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").value(12L))
                .andExpect(jsonPath("$.totalCategories").value(4L))
                .andExpect(jsonPath("$.totalInventoryUnits").value(85L))
                .andExpect(jsonPath("$.lowStockProducts").value(3L))
                .andExpect(jsonPath("$.outOfStockProducts").value(1L))
                .andExpect(jsonPath("$.recentStockMovements").isArray());

        verify(dashboardService).getOverview();

    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void shouldRejectCustomerAccessToDashboard() throws Exception {

        mockMvc.perform(get("/api/v1/dashboard/overview"))
                .andExpect(status().isForbidden());

        verify(dashboardService, never()).getOverview();
    }
}
