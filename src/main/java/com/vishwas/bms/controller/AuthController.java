package com.vishwas.bms.controller;

import com.vishwas.bms.dto.LoginRequest;
import com.vishwas.bms.dto.LoginResponse;
import com.vishwas.bms.dto.RegisterRequest;
import com.vishwas.bms.dto.RegisterTenantRequest;
import com.vishwas.bms.service.AuthService;
import com.vishwas.bms.service.JwtService;
import com.vishwas.bms.service.RegisterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final RegisterService registrationService;
    private final JwtService jwtService;


    public AuthController(
            AuthService authService,
            RegisterService registrationService,
            JwtService jwtService){
        this.authService=authService;
        this.jwtService=jwtService;
        this.registrationService = registrationService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        String token = authService.login(request.getUsername() , request.getPassword());

        ResponseCookie cookie = ResponseCookie
                .from("access_token", token)
                .httpOnly(true)
                .secure(false) // Local HTTP development only
                .sameSite("Lax")
                .path("/")
                .maxAge(15 * 60)
                .build();


        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        cookie.toString()
                )
                .body("Login successful");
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
}
