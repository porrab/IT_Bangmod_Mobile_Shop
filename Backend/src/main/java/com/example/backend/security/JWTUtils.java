package com.example.backend.security;

import com.example.backend.dtos.TokenResponse;
import com.example.backend.entities.User;
import com.example.backend.exceptions.JWTExpiredException;
import com.example.backend.exceptions.JWTInvalidException;
import com.example.backend.models.AuthUser;
import com.example.backend.repositories.UserRepository;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Date;
import java.util.Map;


@Service
public class JWTUtils {

    @Value("${app.spring.jwt.key-id}")
    private String keyId;

    @Getter
    private RSAKey rsaPrivateJWK;

    @Getter
    private RSAKey rsaPublicJWK;

    private final long ACCESS_TOKEN_EXPIRATION = 30 * 60 * 1000; // 30 min
    private final long REFRESH_TOKEN_EXPIRATION =  24 * 60 * 60 * 1000; // 1 วัน

    @Autowired
    private UserRepository userRepository;

    @PostConstruct
    public void init() {
        try {
            rsaPrivateJWK = new RSAKeyGenerator(2048).keyID(keyId).generate();
            rsaPublicJWK = rsaPrivateJWK.toPublicJWK();
        } catch (JOSEException e) {
            throw new RuntimeException("Failed to generate JWK keys", e);
        }
    }

    // --- Generate token helper ---
    private String generateToken(AuthUser user, long expirationMillis, String type) {
        try {
            JWSSigner signer = new RSASSASigner(rsaPrivateJWK);
            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .issuer("http://intproj24.sit.kmutt.ac.th/us1/")
                    .subject(user.getUsername())
                    .issueTime(new Date())
                    .expirationTime(new Date(System.currentTimeMillis() + expirationMillis))
                    .claim("nickname", user.getNickName())
                    .claim("id", ((AuthUser) user).getId())
                    .claim("email", user.getUsername())
                    .claim("role", user.getRole())
                    .claim("typ", type)
                    .build();

            SignedJWT signedJWT = new SignedJWT(
                    new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(rsaPrivateJWK.getKeyID()).build(),
                    claimsSet
            );
            signedJWT.sign(signer);
            return signedJWT.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException("Token generation failed", e);
        }
    }

    // --- Public API ---
    public String generateAccessToken(AuthUser user) {
        return generateToken(user, ACCESS_TOKEN_EXPIRATION, "ACCESS_TOKEN");
    }

    public String generateRefreshToken(AuthUser user) {
        return generateToken(user, REFRESH_TOKEN_EXPIRATION, "REFRESH_TOKEN");
    }

    public TokenResponse generateTokenResponse(AuthUser user) {
        return new TokenResponse(generateAccessToken(user), generateRefreshToken(user));
    }

    // --- Validate token ---
    public void validateTokenOrThrow(String token, String expectedType) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWSVerifier verifier = new RSASSAVerifier(rsaPublicJWK);

            if (!signedJWT.verify(verifier)) throw new JWTInvalidException("Invalid JWT signature");

            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            if (claims.getExpirationTime().before(new Date())) throw new JWTExpiredException("JWT expired");

            String type = claims.getStringClaim("typ");
            if (!expectedType.equals(type)) throw new JWTInvalidException("Invalid JWT type");

        } catch (ParseException | JOSEException e) {
            throw new JWTInvalidException("Failed to parse JWT", e);
        }
    }

    // --- Refresh access token using refresh token ---
    public String refreshAccessToken(String refreshToken) {
        validateTokenOrThrow(refreshToken, "REFRESH_TOKEN");
        try {
            SignedJWT signedJWT = SignedJWT.parse(refreshToken);
            String email = signedJWT.getJWTClaimsSet().getSubject();
            User user = userRepository.findByEmail(email);
            if(user == null) throw new JWTExpiredException("JWT expired");
            return generateAccessToken(new AuthUser(user));
        } catch (ParseException e) {
            throw new JWTInvalidException("Failed to parse refresh token", e);
        }
    }

    // --- Get claims (กลับมาแบบเก่า) ---
    public Map<String, Object> getJWTClaims(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            return signedJWT.getJWTClaimsSet().getClaims();
        } catch (ParseException e) {
            throw new JWTInvalidException("Cannot parse JWT claims", e);
        }
    }

    // --- ตรวจสอบ expired จาก claims ---
    public boolean isExpiredClaims(Map<String, Object> claims) {
        Date expDate = (Date) claims.get("exp");
        return expDate != null && expDate.before(new Date());
    }

}