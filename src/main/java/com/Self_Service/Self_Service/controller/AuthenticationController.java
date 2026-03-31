package com.Self_Service.Self_Service.controller;

import com.Self_Service.Self_Service.dto.request.Auth.AuthentiacationRequest;
import com.Self_Service.Self_Service.dto.request.Auth.IntrospectRequest;
import com.Self_Service.Self_Service.dto.response.APIResponse;
import com.Self_Service.Self_Service.dto.response.Auth.AuthenticationResponse;
import com.Self_Service.Self_Service.dto.response.Auth.IntrospectResponse;
import com.Self_Service.Self_Service.service.AuthenticationService;
import com.Self_Service.Self_Service.service.TokenBlacklistService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.KeyLengthException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {

    AuthenticationService authenticationService;
    TokenBlacklistService tokenBlacklistService;

    // ─── POST /auth/log-in ───────────────────────────────────────────────────────

    @PostMapping("/log-in")
    APIResponse<AuthenticationResponse> login(@RequestBody AuthentiacationRequest request)
            throws KeyLengthException {
        var result = authenticationService.authenticationResponse(request);
        return APIResponse.<AuthenticationResponse>builder()
                .result(result)
                .build();
    }

    // ─── POST /auth/introspect ───────────────────────────────────────────────────

    @PostMapping("/introspect")
    APIResponse<IntrospectResponse> introspect(@RequestBody IntrospectRequest request)
            throws ParseException, JOSEException {
        var result = authenticationService.introspectResponse(request);
        return APIResponse.<IntrospectResponse>builder()
                .result(result)
                .build();
    }

    // ─── POST /auth/log-out ──────────────────────────────────────────────────────

    /**
     * Invalidates the caller's JWT by blacklisting its jti.
     * The client must send the token in the Authorization header: Bearer <token>.
     * After this call the token is rejected by every protected endpoint.
     */
    @PostMapping("/log-out")
    APIResponse<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader)
            throws ParseException {
        String token = authHeader.startsWith("Bearer ")
                ? authHeader.substring(7)
                : authHeader;

        String jti = authenticationService.extractJti(token);
        tokenBlacklistService.blacklist(jti);

        return APIResponse.<Void>builder()
                .code(200)
                .message("Logged out successfully")
                .build();
    }
}
