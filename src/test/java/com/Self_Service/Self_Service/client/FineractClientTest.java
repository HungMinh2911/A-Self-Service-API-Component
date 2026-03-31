package com.Self_Service.Self_Service.client;

import com.Self_Service.Self_Service.dto.request.Auth.AuthentiacationRequest;
import com.Self_Service.Self_Service.dto.request.Client.TransactionInitiationRequest;
import com.Self_Service.Self_Service.dto.response.Client.AccountBalanceResponse;
import com.Self_Service.Self_Service.dto.response.Client.TransactionInitiationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FineractClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private FineractClient fineractClient;

    @BeforeEach
    void setUp() {
        // Inject @Value fields
        ReflectionTestUtils.setField(fineractClient, "baseUrl", "http://localhost:8080/fineract-provider/api/v1");
        ReflectionTestUtils.setField(fineractClient, "tenant", "default");
    }

    // ─── authenticate ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("authenticate: server trả về 200 -> true")
    void authenticate_whenOk_shouldReturnTrue() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok("token"));

        boolean result = fineractClient.authenticate(new AuthentiacationRequest("admin", "password"));

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("authenticate: server ném exception -> false")
    void authenticate_whenException_shouldReturnFalse() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenThrow(new RuntimeException("Connection refused"));

        boolean result = fineractClient.authenticate(new AuthentiacationRequest("admin", "wrong"));

        assertThat(result).isFalse();
    }

    // ─── getAccountBalances ──────────────────────────────────────────────────────

    @Test
    @DisplayName("getAccountBalances: trả về danh sách tài khoản từ Fineract")
    @SuppressWarnings("unchecked")
    void getAccountBalances_shouldReturnListFromFineract() {
        // AccountBalanceResponse(Long id, String accountNo, String productName, Double balance)
        AccountBalanceResponse acc = new AccountBalanceResponse(1L, "ACC001", "Savings", 200_000.0);

        ResponseEntity<List<AccountBalanceResponse>> responseEntity =
                ResponseEntity.ok(List.of(acc));

        when(restTemplate.exchange(
                anyString(), eq(HttpMethod.GET), any(HttpEntity.class),
                any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        List<AccountBalanceResponse> result = fineractClient.getAccountBalances(1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getBalance()).isEqualTo(200_000.0);
        assertThat(result.get(0).getAccountNo()).isEqualTo("ACC001");
    }

    // ─── createTransactionInitiation ────────────────────────────────────────────

    @Test
    @DisplayName("createTransactionInitiation: số dư đủ -> gọi POST và trả về response")
    @SuppressWarnings("unchecked")
    void createTransactionInitiation_sufficientBalance_shouldCallPostAndReturnResponse() {
        // Stub getAccountBalances
        AccountBalanceResponse acc = new AccountBalanceResponse(10L, "ACC010", "Savings", 500_000.0);
        ResponseEntity<List<AccountBalanceResponse>> listResp = ResponseEntity.ok(List.of(acc));

        when(restTemplate.exchange(
                contains("/accounts"), eq(HttpMethod.GET), any(HttpEntity.class),
                any(ParameterizedTypeReference.class)))
                .thenReturn(listResp);

        // Stub POST transaction
        TransactionInitiationResponse txResp =
                new TransactionInitiationResponse(100_000.0, "Nguyen Van A", "0123456789", "Tien phong"); // money, recipient_Name, AccountNo, content
        when(restTemplate.exchange(
                contains("/transactions"), eq(HttpMethod.POST), any(HttpEntity.class),
                eq(TransactionInitiationResponse.class)))
                .thenReturn(ResponseEntity.ok(txResp));

        TransactionInitiationRequest request =
                new TransactionInitiationRequest(10L, "VCB", "0123456789", 100_000.0, "Tien phong", "123456");

        TransactionInitiationResponse result = fineractClient.createTransactionInitiation(1, request);

        assertThat(result.getMoney()).isEqualTo(100_000.0);
        assertThat(result.getAccountNo()).isEqualTo("0123456789");
    }

    @Test
    @DisplayName("createTransactionInitiation: số dư không đủ -> ném RuntimeException")
    @SuppressWarnings("unchecked")
    void createTransactionInitiation_insufficientBalance_shouldThrowException() {
        // balance = 50_000 < 100_000 (số tiền cần chuyển) -> phải ném exception
        AccountBalanceResponse acc = new AccountBalanceResponse(10L, "ACC010", "Savings", 50_000.0);
        ResponseEntity<List<AccountBalanceResponse>> listResp = ResponseEntity.ok(List.of(acc));

        when(restTemplate.exchange(
                contains("/accounts"), eq(HttpMethod.GET), any(HttpEntity.class),
                any(ParameterizedTypeReference.class)))
                .thenReturn(listResp);

        TransactionInitiationRequest request =
                new TransactionInitiationRequest(10L, "VCB", "0123456789", 100_000.0, "Tien phong", "123456");

        assertThatThrownBy(() -> fineractClient.createTransactionInitiation(1, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Not enough money");
    }

    @Test
    @DisplayName("createTransactionInitiation: không tìm thấy tài khoản -> ném RuntimeException")
    @SuppressWarnings("unchecked")
    void createTransactionInitiation_accountNotFound_shouldThrowException() {
        // ID = 99, nhưng request dùng id = 10 -> không tìm thấy account
        AccountBalanceResponse acc = new AccountBalanceResponse(99L, "ACC099", "Savings", 500_000.0);
        ResponseEntity<List<AccountBalanceResponse>> listResp = ResponseEntity.ok(List.of(acc));

        when(restTemplate.exchange(
                contains("/accounts"), eq(HttpMethod.GET), any(HttpEntity.class),
                any(ParameterizedTypeReference.class)))
                .thenReturn(listResp);

        // request có id = 10, nhưng account list chỉ có id = 99
        TransactionInitiationRequest request =
                new TransactionInitiationRequest(10L, "VCB", "0123456789", 100_000.0, "Tien phong", "123456");

        assertThatThrownBy(() -> fineractClient.createTransactionInitiation(1, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("not found");
    }
}
