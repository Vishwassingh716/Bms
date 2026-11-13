package com.vishwas.bms.controller;

import com.vishwas.bms.dto.*;
import com.vishwas.bms.service.AuthService;
import com.vishwas.bms.service.JwtService;
import com.vishwas.bms.service.RegisterService;
import com.vishwas.bms.service.UserService;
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

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RegisterService registrationService;
    private final JwtService jwtService;
    private final RegisterService registerService;
    private final UserService userService;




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

        ResponseCookie cookie = ResponseCookie
                .from("access_token", response.getToken())
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(15 * 60)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response.getMessage());
    }


    @PostMapping("/logout")
    public ResponseEntity<String> logout() {

        ResponseCookie cookie = ResponseCookie
                .from("access_token", "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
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

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, Object> user = new HashMap<>();

        user.put("userId", authentication.getName());
        user.put(
                "tenantId",
                authentication.getDetails().toString()
        );
        user.put(
                "roles",
                authentication.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );

        return ResponseEntity.ok(user);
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
