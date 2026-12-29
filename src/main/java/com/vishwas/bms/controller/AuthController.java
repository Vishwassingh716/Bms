package com.vishwas.bms.controller;

import com.vishwas.bms.dto.*;
import com.vishwas.bms.entity.RefreshToken;
import com.vishwas.bms.entity.User;
import com.vishwas.bms.service.*;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RegisterService registrationService;
    private final JwtService jwtService;
    private final RegisterService registerService;
    private final UserService userService;

    private final EmployeeService employeeService;

    private final RefreshTokenService refreshTokenService;




//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
//        LoginResponse response = authService.login(
//                request.getUsername(),
//                request.getPassword()
//        );
//
//        if (!response.isSuccess()) {
//            return ResponseEntity
//                    .status(HttpStatus.FORBIDDEN)
//                    .body(response.getCode());
//        }
//
//        ResponseCookie cookie = ResponseCookie
//                .from("access_token", response.getToken())
//                .httpOnly(true)
//                .secure(false)
//                .sameSite("Lax")
//                .path("/")
//                .maxAge(15 * 60)
//                .build();
//
//        return   ResponseEntity.ok()
//                .header(HttpHeaders.SET_COOKIE, cookie.toString())
//                .body(response.getMessage());
//
//    }



    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        LoginResponse response = authService.login(
                request.getUsername(),
                request.getPassword()
        );

        if (!response.isSuccess()) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(response.getCode());
        }

        UUID userId = UUID.fromString(
                jwtService.extractusername(response.getToken())
        );

        String refreshToken = refreshTokenService.createRefreshToken(userId);

        ResponseCookie accessCookie = ResponseCookie
                .from("access_token", response.getToken())
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .path("/")
                .maxAge(15 * 60)
                .build();

        ResponseCookie refreshCookie = ResponseCookie
                .from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(response.getMessage());
    }


    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue(name = "refresh_token", required = false) String refreshToken
    ) {

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Refresh token missing");
        }

        try {

            // 1. Validate old refresh token
            RefreshToken oldToken =
                    refreshTokenService.validateRefreshToken(refreshToken);

            // 2. Get user from the old refresh token
            User user = oldToken.getUser();

            // 3. Revoke old refresh token
            refreshTokenService.revokeToken(oldToken);

            // 4. Generate new access token
            String newAccessToken = jwtService.generateToken(user);

            // 5. Generate new refresh token
            String newRefreshToken =
                    refreshTokenService.createRefreshToken(user.getId());

            // 6. Create access cookie
            ResponseCookie accessCookie = ResponseCookie
                    .from("access_token", newAccessToken)
                    .httpOnly(true)
                    .secure(true)
                    .sameSite("None")
                    .path("/")
                    .maxAge(15 * 60)
                    .build();

            // 7. Create refresh cookie
            ResponseCookie refreshCookie = ResponseCookie
                    .from("refresh_token", newRefreshToken)
                    .httpOnly(true)
                    .secure(true)
                    .sameSite("None")
                    .path("/")
                    .maxAge(7 * 24 * 60 * 60)
                    .build();

            // 8. Return both new cookies
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
                    .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                    .body("Token refreshed successfully");

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired refresh token");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @CookieValue(name = "refresh_token", required = false) String refreshToken
    ) {

        // Revoke refresh token in DB if it exists and is valid
        if (refreshToken != null && !refreshToken.isBlank()) {
            try {
                RefreshToken token =
                        refreshTokenService.validateRefreshToken(refreshToken);

                refreshTokenService.revokeToken(token);

            } catch (RuntimeException ignored) {
                // Logout should still proceed even if token is invalid/expired
            }
        }

        // Clear access token cookie
        ResponseCookie accessCookie = ResponseCookie
                .from("access_token", "")
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .path("/")
                .maxAge(0)
                .build();

        // Clear refresh token cookie
        ResponseCookie refreshCookie = ResponseCookie
                .from("refresh_token", "")
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .path("/")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body("Logged out successfully");
    }



    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegisterRequest request) {

        authService.register(
                request.getUsername(),
                request.getPassword()
        );

        return ResponseEntity.ok("User registered successfully");
    }


    @PostMapping("/registertenant")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterTenantRequest body) {
        registrationService.register(body);
             // includes tid + role
        return ResponseEntity.ok("Tenant registered successfully");
    }


    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {



        return authService.mydetails(authentication);
    }


    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(
            @Valid @RequestBody OtpVerificationRequest request) {

        boolean verified = registerService.verifyEmailOtp(
                request.getEmail(),
                request.getCode()
        );

        if (!verified) {
            return ResponseEntity.badRequest()
                    .body("Invalid or expired OTP");
        }

        return ResponseEntity.ok("Email verified successfully. Workspace activated.");
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(
            @Valid @RequestBody ResendOtpRequest request) {

        registerService.resendEmailOtp(request.getEmail());

        return ResponseEntity.ok("OTP resent successfully");
    }


    @PostMapping("/onboarduser")
    public ResponseEntity<String> onboard(
            @RequestBody UserOnboardRequest request) {

        userService.onboardUser(request);

        return ResponseEntity.ok("Account activation request send");
    }

    @PostMapping("/accept-invitation")
    public ResponseEntity<?> acceptInvitation(
            @Valid @RequestBody AcceptInvitationRequest request
    ) {
        userService.acceptInvitation(request);

        return ResponseEntity.ok(
                Map.of("message", "Account activated successfully")
        );
    }
}
