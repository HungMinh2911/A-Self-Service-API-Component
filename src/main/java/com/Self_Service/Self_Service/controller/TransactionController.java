package com.Self_Service.Self_Service.controller;

import com.Self_Service.Self_Service.dto.request.Client.TransactionInitiationRequest;
import com.Self_Service.Self_Service.dto.response.APIResponse;
import com.Self_Service.Self_Service.dto.response.Client.TransactionInitiationResponse;
import com.Self_Service.Self_Service.service.SmartOtpService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransactionController {

    SmartOtpService smartOtpService;

    @PostMapping("/execute")
    public APIResponse<TransactionInitiationResponse> executeTransaction(
            @Valid @RequestBody TransactionInitiationRequest request) {
        

        String userSecretKey = "4B5JG6H7CHUYENNHAN"; 


        String otpCodeFromApp = request.getDigitalOtpCode();
        boolean isValidOtp = smartOtpService.verifyOtp(userSecretKey, otpCodeFromApp);


        if (!isValidOtp) {
            throw new RuntimeException("Invalid or expired Smart OTP code!");
        }




        TransactionInitiationResponse responseData = new TransactionInitiationResponse(
                request.getMoney(),
                "Tên Người Nhận (Lấy từ DB)",
                request.getReceivingAccount(),
                request.getContent()
        );

        return APIResponse.<TransactionInitiationResponse>builder()
                .result(responseData)
                .build();
    }
}
