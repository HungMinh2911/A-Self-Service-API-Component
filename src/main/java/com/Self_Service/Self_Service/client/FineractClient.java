package com.Self_Service.Self_Service.client;

import com.Self_Service.Self_Service.dto.request.Auth.AuthentiacationRequest;
import com.Self_Service.Self_Service.dto.request.Client.TransactionInitiationRequest;
import com.Self_Service.Self_Service.dto.response.Client.AccountBalanceResponse;
import com.Self_Service.Self_Service.dto.response.Client.TransactionInitiationResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FineractClient {


    RestTemplate restTemplate;


    @NonFinal
    @Value("${fineract.base-url}")
    String baseUrl;

    @NonFinal
    @Value("${fineract.tenant}")
    String tenant;


    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Fineract-Platform-TenantId", tenant); // (4) đúng tên header Fineract
        return headers;
    }

    // verify user
    public boolean authenticate(AuthentiacationRequest request) {
        String url = baseUrl + "/authentication?username="
                + request.getUserName() + "&password=" + request.getPassword();

        HttpEntity<String> entity = new HttpEntity<>(buildHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class
            );
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            return false;
        }
    }

    // get Acount Balance
    public List<AccountBalanceResponse> getAccountBalances(int id) {
        String url = baseUrl + "/clients/" + id + "/accounts";

        HttpEntity<String> entity = new HttpEntity<>(buildHeaders());

        ResponseEntity<List<AccountBalanceResponse>> response = restTemplate.exchange(
                url, HttpMethod.GET, entity,
                new ParameterizedTypeReference<>() {
                }
        );

        return response.getBody();
    }

    // post Transaction Initiation
    public TransactionInitiationResponse createTransactionInitiation(int id, TransactionInitiationRequest request) {

        List<AccountBalanceResponse> accountBalanceResponseList =  getAccountBalances(id);
        boolean accountFound = false;

        for (var x : accountBalanceResponseList){
            if (x.getId() != null && x.getId().equals(request.getId())){
                accountFound = true;
                if(x.getBalance() == null || request.getMoney() > x.getBalance()) {
                    throw new RuntimeException("Not enough money in the account");
                }
                break;
            }
        }

        if (!accountFound) {
            throw new RuntimeException("Account with ID " + request.getId() + " not found for client " + id);
        }


        String url = baseUrl + "/clients/" + id + "/transactions";

        HttpEntity<TransactionInitiationRequest> entity = new HttpEntity<>(request, buildHeaders());

        ResponseEntity<TransactionInitiationResponse> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, TransactionInitiationResponse.class
        );
        
        return response.getBody();
    }



}








