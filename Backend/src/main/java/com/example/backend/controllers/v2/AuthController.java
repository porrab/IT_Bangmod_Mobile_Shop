package com.example.backend.controllers.v2;

import com.example.backend.dtos.*;
import com.example.backend.entities.User;
import com.example.backend.exceptions.JWTExpiredException;
import com.example.backend.exceptions.JWTInvalidException;
import com.example.backend.exceptions.UserActiveException;
import com.example.backend.models.AuthUser;
import com.example.backend.security.JWTUtils;
import com.example.backend.services.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("itb-mshop/v2/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JWTUtils jwtUtils;

    // -------------------- REGISTER --------------------
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @ModelAttribute UserRegistrationDto userRegistrationDto,
            @RequestParam(value = "idCardImageFront", required = false) MultipartFile idCardImageFront,
            @RequestParam(value = "idCardImageBack", required = false) MultipartFile idCardImageBack) {

        Object result = userService.registerUser(userRegistrationDto, idCardImageFront, idCardImageBack);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // -------------------- VERIFY EMAIL --------------------
    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam("token") String token) {
        Object result = userService.verifyUser(token);
        return ResponseEntity.ok(result);
    }

    // -------------------- LOGIN --------------------
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody @Valid AuthRequest loginRequest,
            HttpServletResponse response) {

        AuthResponse authResponse = userService.loginUser(loginRequest, response);

        User user = userService.findByEmail(loginRequest.getEmail());

        String refreshToken = jwtUtils.generateRefreshToken(new AuthUser(user));

        ResponseCookie cookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .sameSite("Strict")
                .maxAge(7 * 24 * 60 * 60)
                .build();

        response.addHeader("Set-Cookie", cookie.toString());

        return ResponseEntity.ok(authResponse);
    }

    // -------------------- LOGOUT --------------------
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletResponse response,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build(); // 400 no access token
        }

        String accessToken = authHeader.substring("Bearer ".length());

        try {
            jwtUtils.validateTokenOrThrow(accessToken, "ACCESS_TOKEN");

            String email = (String) jwtUtils.getJWTClaims(accessToken).get("sub");
            User user = userService.findByEmail(email);
            if (user == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            if (!Boolean.TRUE.equals(user.getIsActive())) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        } catch (JWTInvalidException | JWTExpiredException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build(); // 400 invalid/expired
        }

        // Remove refresh_token cookie
        ResponseCookie cookie = ResponseCookie.from("refresh_token", "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .sameSite("Strict")
                .maxAge(0) // delete immediately
                .build();
        response.addHeader("Set-Cookie", cookie.toString());

        return ResponseEntity.noContent().build();
    }

    // -------------------- REFRESH TOKEN --------------------
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue(value = "refresh_token", required = false) String refreshToken) {

        if (refreshToken == null || refreshToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No refresh token");
        }

        try {
            String newAccessToken = userService.refreshAccessToken(refreshToken);
            return ResponseEntity.ok(java.util.Map.of("access_token", newAccessToken));

        } catch (JWTInvalidException | JWTExpiredException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Token");

        } catch (org.springframework.data.rest.webmvc.ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");

        } catch (UserActiveException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User is not active");
        }
    }

    // -------------------- CREATE TOKEN --------------------
    @PostMapping("/authentications")
    public ResponseEntity<TokenResponse> createToken(@RequestBody AuthRequest request) {
        TokenResponse tokenResponse = userService.createTokenResponse(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(tokenResponse);
    }
}