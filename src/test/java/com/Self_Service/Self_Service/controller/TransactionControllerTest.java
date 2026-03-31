package com.Self_Service.Self_Service.controller;

import com.Self_Service.Self_Service.config.JwtAuthenticationFilter;
import com.Self_Service.Self_Service.dto.request.Client.TransactionInitiationRequest;
import com.Self_Service.Self_Service.dto.response.Client.TransactionInitiationResponse;
import com.Self_Service.Self_Service.service.AuthenticationService;
import com.Self_Service.Self_Service.service.SmartOtpService;
import com.Self_Service.Self_Service.service.TokenBlacklistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SmartOtpService smartOtpService;

    // Security beans required by @WebMvcTest when Spring Security is on the classpath
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private AuthenticationService authenticationService;

    @MockitoBean
    private TokenBlacklistService tokenBlacklistService;

    // ─── Helper ─────────────────────────────────────────────────────────────────

    private TransactionInitiationRequest validRequest() {
        return new TransactionInitiationRequest(
                1L,              // id
                "Vietcombank",   // nameBank
                "0123456789",    // receivingAccount
                100_000.0,       // money
                "Chuyển tiền",   // content
                "123456"         // digitalOtpCode
        );
    }

    // ─── POST /transactions/execute ─────────────────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("executeTransaction: OTP hợp lệ -> 200 OK trả về biên lai")
    void executeTransaction_validOtp_shouldReturn200() throws Exception {
        when(smartOtpService.verifyOtp(anyString(), anyString())).thenReturn(true);

        mockMvc.perform(post("/transactions/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.money").value(100_000.0))
                .andExpect(jsonPath("$.result.receivingAccount").value("0123456789"))
                .andExpect(jsonPath("$.result.content").value("Chuyển tiền"));
    }

    @Test
    @WithMockUser
    @DisplayName("executeTransaction: OTP sai -> 400/5xx và exception")
    void executeTransaction_invalidOtp_shouldThrowException() throws Exception {
        when(smartOtpService.verifyOtp(anyString(), anyString())).thenReturn(false);

        mockMvc.perform(post("/transactions/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @WithMockUser
    @DisplayName("executeTransaction: thiếu trường bắt buộc (money = null) -> 400 Bad Request")
    void executeTransaction_missingMoney_shouldReturn400() throws Exception {
        // money = null vi phạm @NotNull
        TransactionInitiationRequest badRequest = new TransactionInitiationRequest(
                1L, "Vietcombank", "0123456789", null, "Chuyển tiền", "123456"
        );

        mockMvc.perform(post("/transactions/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    @DisplayName("executeTransaction: money âm -> 400 Bad Request (@Min vi phạm)")
    void executeTransaction_negativeMoney_shouldReturn400() throws Exception {
        TransactionInitiationRequest badRequest = new TransactionInitiationRequest(
                1L, "Vietcombank", "0123456789", -100.0, "Chuyển tiền", "123456"
        );

        mockMvc.perform(post("/transactions/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    @DisplayName("executeTransaction: digitalOtpCode rỗng -> 400 Bad Request (@NotBlank vi phạm)")
    void executeTransaction_blankOtpCode_shouldReturn400() throws Exception {
        TransactionInitiationRequest badRequest = new TransactionInitiationRequest(
                1L, "Vietcombank", "0123456789", 100_000.0, "Chuyển tiền", ""
        );

        mockMvc.perform(post("/transactions/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isBadRequest());
    }
}
