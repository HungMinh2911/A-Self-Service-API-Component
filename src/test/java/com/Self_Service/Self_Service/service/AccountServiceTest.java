package com.Self_Service.Self_Service.service;

import com.Self_Service.Self_Service.client.FineractClient;
import com.Self_Service.Self_Service.dto.response.Client.AccountBalanceResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private FineractClient fineractClient;

    @InjectMocks
    private AccountService accountService;

    private List<AccountBalanceResponse> mockAccounts;

    @BeforeEach
    void setUp() {
        AccountBalanceResponse acc = new AccountBalanceResponse();
        acc.setId(1L);
        acc.setBalance(500_000.0);
        mockAccounts = List.of(acc);
    }

    @Test
    @DisplayName("getAccountBalances: phải ủy quyền đúng cho FineractClient")
    void getAccountBalances_shouldDelegateToFineractClient() {
        when(fineractClient.getAccountBalances(1)).thenReturn(mockAccounts);

        List<AccountBalanceResponse> result = accountService.getAccountBalances(1);

        assertThat(result).isEqualTo(mockAccounts);
        verify(fineractClient, times(1)).getAccountBalances(1);
    }

    @Test
    @DisplayName("getAccountBalances: khi Fineract trả về danh sách rỗng, service cũng trả về rỗng")
    void getAccountBalances_whenEmpty_shouldReturnEmptyList() {
        when(fineractClient.getAccountBalances(99)).thenReturn(List.of());

        List<AccountBalanceResponse> result = accountService.getAccountBalances(99);

        assertThat(result).isEmpty();
    }
}
