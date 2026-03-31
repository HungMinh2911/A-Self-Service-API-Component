package com.Self_Service.Self_Service.dto.response.Client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountBalanceResponse {
    private Long id;
    private String accountNo;
    private String productName;
    private Double balance;
}

