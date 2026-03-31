package com.Self_Service.Self_Service.service;

import com.Self_Service.Self_Service.client.FineractClient;
import com.Self_Service.Self_Service.dto.request.Auth.AuthentiacationRequest;
import com.Self_Service.Self_Service.dto.request.Auth.IntrospectRequest;
import com.Self_Service.Self_Service.dto.response.Auth.AuthenticationResponse;
import com.Self_Service.Self_Service.dto.response.Auth.IntrospectResponse;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
@Builder
@Data
@AllArgsConstructor
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.duration:3600}")
    protected long DURATION_SECONDS;

    FineractClient fineractClient;
    TokenBlacklistService tokenBlacklistService;

    // ─── Introspect ──────────────────────────────────────────────────────────────

    public IntrospectResponse introspectResponse(IntrospectRequest request)
            throws JOSEException, ParseException {

        var token = request.getToken();
        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);

        Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        String jti = signedJWT.getJWTClaimsSet().getJWTID();

        boolean verified = signedJWT.verify(verifier);
        boolean notExpired = expiryTime != null && expiryTime.after(new Date());
        boolean notBlacklisted = jti == null || !tokenBlacklistService.isBlacklisted(jti);

        return IntrospectResponse.builder()
                .valid(verified && notExpired && notBlacklisted)
                .build();
    }

    // ─── Login ───────────────────────────────────────────────────────────────────

    public AuthenticationResponse authenticationResponse(AuthentiacationRequest request)
            throws KeyLengthException {

        boolean authenticated = fineractClient.authenticate(request);

        if (!authenticated) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = generateToken(request.getUserName());

        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(true)
                .build();
    }

    // ─── Logout ──────────────────────────────────────────────────────────────────

    /**
     * Parses the given Bearer token string and returns its jti.
     * Called by AuthenticationController to blacklist the token on logout.
     */
    public String extractJti(String token) throws ParseException {
        SignedJWT signedJWT = SignedJWT.parse(token);
        return signedJWT.getJWTClaimsSet().getJWTID();
    }

    // ─── Token generation ─────────────────────────────────────────────────────────

    private String generateToken(String username) throws KeyLengthException {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(username)
                .issuer("FINERACT.com")
                .issueTime(new Date())
                .expirationTime(
                        Date.from(Instant.now().plus(DURATION_SECONDS, ChronoUnit.SECONDS))
                )
                .jwtID(UUID.randomUUID().toString())   // unique identifier for blacklisting
                .claim("username", username)
                .build();

        Payload payload = new Payload(claims.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
    }
}
