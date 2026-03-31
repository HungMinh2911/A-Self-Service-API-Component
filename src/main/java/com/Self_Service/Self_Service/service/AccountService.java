package com.Self_Service.Self_Service.service;

import com.Self_Service.Self_Service.client.FineractClient;
import com.Self_Service.Self_Service.dto.response.Client.AccountBalanceResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountService {


    FineractClient fineractClient;


    public List<AccountBalanceResponse> getAccountBalances(int id) {
        return fineractClient.getAccountBalances(id);
    }
}
