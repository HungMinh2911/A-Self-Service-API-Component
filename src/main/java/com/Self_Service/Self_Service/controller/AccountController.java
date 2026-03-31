package com.Self_Service.Self_Service.controller;

import com.Self_Service.Self_Service.dto.response.APIResponse;
import com.Self_Service.Self_Service.dto.response.Client.AccountBalanceResponse;
import com.Self_Service.Self_Service.service.AccountService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountController {

    AccountService accountService;

    @GetMapping("/{id}")
    APIResponse<List<AccountBalanceResponse>> getAccountBalances(@PathVariable int id) {
        var result = accountService.getAccountBalances(id);
        return APIResponse.<List<AccountBalanceResponse>>builder()
                .result(result)
                .build();
    }
}
