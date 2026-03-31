package com.Self_Service.Self_Service.dto.response.Client;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@FieldDefaults (level =  AccessLevel.PRIVATE)
public class TransactionInitiationResponse {

    Double money;
    String recipient_Name;
    String AccountNo; // Recipient's account number
    String content;
}
