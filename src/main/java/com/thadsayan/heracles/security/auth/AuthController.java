package com.thadsayan.heracles.security.auth;

import com.thadsayan.heracles.security.dto.*;
import com.thadsayan.heracles.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping(value = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@SecurityRequirements
@Tag(name = "Authentication", description = "User registration, login and token refresh")
public class AuthController {

    private final AuthenticationService authenticationService;
    private final UserService userService;
    @Value("${heracles.jwt.cookie-secure}")
    private boolean cookieSecure;
    @Value("${heracles.jwt.cookie-same-site}")
    private String cookieSameSite;

    @Operation(
            operationId = "login",
            summary = "Login",
            description = "Authenticates a user and returns an access token. The refresh token is returned as an HttpOnly cookie."
    )
    @ApiResponse(responseCode = "200", description = "Authenticated",
            headers = @Header(name = "Set-Cookie",
                    description = "HttpOnly refreshToken cookie; Path=/api/auth; SameSite as configured; Max-Age=172800 seconds (48 hours)",
                    schema = @Schema(type = "string")))
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletResponse response) {
        AccessTokens accessTokens = authenticationService.generateTokens(
                loginRequest
        );

        ResponseCookie cookie = refreshCookie(accessTokens.getRefreshToken(), Duration.ofMillis(accessTokens.getRefreshExpiresIn()));

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.ok(new AuthResponse(accessTokens.getAccessToken()));
    }

    @Operation(
            operationId = "registerUser",
            summary = "Register user",
            description = "Registers a new user and sets the refresh token cookie."
    )
    @ApiResponse(responseCode = "200", description = "Registered and authenticated",
            headers = @Header(name = "Set-Cookie",
                    description = "HttpOnly refreshToken cookie; Path=/api/auth; SameSite as configured; Max-Age=172800 seconds (48 hours)",
                    schema = @Schema(type = "string")))
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(
            @Valid @RequestBody SignUpRequest signUpRequest,
            HttpServletResponse response) {
        userService.registerUser(signUpRequest);

        return login(new LoginRequest(signUpRequest.getUsername(), signUpRequest.getPassword()), response);
    }

    @Operation(
            operationId = "refreshAccessToken",
            summary = "Refresh access token",
            description = "Refreshes the access token and rotates the refresh token cookie."
    )
    @ApiResponse(responseCode = "200", description = "Access token refreshed",
            headers = @Header(name = "Set-Cookie",
                    description = "Rotated HttpOnly refreshToken cookie; Path=/api/auth; SameSite as configured; Max-Age=172800 seconds (48 hours)",
                    schema = @Schema(type = "string")))
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(
            @CookieValue("refreshToken") String refreshToken,
            HttpServletResponse response) {
        AccessTokens accessTokens = authenticationService.refreshTokens(
                refreshToken
        );

        ResponseCookie cookie = refreshCookie(accessTokens.getRefreshToken(), Duration.ofMillis(accessTokens.getRefreshExpiresIn()));

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.ok(new AuthResponse(accessTokens.getAccessToken()));
    }

    @Operation(
            operationId = "logout",
            summary = "Logout",
            description = "Revokes the refresh token family and clears the refreshToken cookie with Max-Age=0."
    )
    @ApiResponse(responseCode = "204", description = "Logged out and refresh cookie cleared",
            headers = @Header(name = "Set-Cookie",
                    description = "Clears refreshToken; Path=/api/auth; Max-Age=0",
                    schema = @Schema(type = "string")))
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response) {
        authenticationService.logout(refreshToken);

        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO).toString());
        return ResponseEntity.noContent().build();
    }

    private ResponseCookie refreshCookie(String value, Duration maxAge) {
        return ResponseCookie.from("refreshToken", value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSameSite)
                .path("/api/auth")
                .maxAge(maxAge)
                .build();
    }
}
