package com.Self_Service.Self_Service.controller;

import com.Self_Service.Self_Service.config.JwtAuthenticationFilter;
import com.Self_Service.Self_Service.dto.response.Client.AccountBalanceResponse;
import com.Self_Service.Self_Service.service.AccountService;
import com.Self_Service.Self_Service.service.AuthenticationService;
import com.Self_Service.Self_Service.service.TokenBlacklistService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    // Security beans required by @WebMvcTest when Spring Security is on the classpath
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private AuthenticationService authenticationService;

    @MockitoBean
    private TokenBlacklistService tokenBlacklistService;

    @Test
    @WithMockUser
    @DisplayName("GET /accounts/{id}: trả về 200 và danh sách tài khoản")
    void getAccountBalances_shouldReturn200WithAccounts() throws Exception {
        AccountBalanceResponse acc = new AccountBalanceResponse();
        acc.setId(1L);
        acc.setBalance(1_000_000.0);

        when(accountService.getAccountBalances(1)).thenReturn(List.of(acc));

        mockMvc.perform(get("/accounts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result[0].id").value(1))
                .andExpect(jsonPath("$.result[0].balance").value(1_000_000.0));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /accounts/{id}: khi không có tài khoản, trả về danh sách rỗng")
    void getAccountBalances_whenEmpty_shouldReturnEmptyResult() throws Exception {
        when(accountService.getAccountBalances(99)).thenReturn(List.of());

        mockMvc.perform(get("/accounts/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").isArray())
                .andExpect(jsonPath("$.result").isEmpty());
    }
}
