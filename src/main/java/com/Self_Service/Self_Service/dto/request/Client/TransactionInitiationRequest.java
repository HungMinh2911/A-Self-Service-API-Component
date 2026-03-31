package com.Self_Service.Self_Service.dto.request.Client;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransactionInitiationRequest {

    // Must not be null
    @NotNull(message = "Source ID cannot be empty")
    Long id;

    @NotBlank(message = "Name Bank not Null")
    String nameBank;

    @NotBlank(message = "Receiving Account not Null")
    String receivingAccount;

    @NotNull(message = "Money must not be null")
    @Min(value = 1, message = "Money must be > 0")
    Double money;

    @NotBlank(message = "Content not Null")
    String content;

    @NotBlank(message = "Digital OTP code is required")
    String digitalOtpCode;

}
