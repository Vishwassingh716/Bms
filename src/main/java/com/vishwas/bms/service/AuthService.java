package com.vishwas.bms.service;

import com.vishwas.bms.dto.LoginResponse;
import com.vishwas.bms.entity.Tenant;
import com.vishwas.bms.entity.User;
import com.vishwas.bms.repository.UserRepository;
import com.vishwas.bms.types.AuthProviderType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UserDetailsService userDetailsService,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.passwordEncoder =  passwordEncoder;

    }

    public void register(String username, String password) {

        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("username already exist");
        }

        User user = new User();

        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        userRepository.save(user);
    }

    public LoginResponse login(String username, String password) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        username,
                        password
                )
        );

//        User user = userRepository.findByUsername(username)
//                .orElseThrow(() ->
//                        new UsernameNotFoundException("User not found")
//                );

        User user = (User) authentication.getPrincipal();





        if (!"ACTIVE".equals(user.getTenantStatus())) {
            return new LoginResponse(
                    false,
                    "OTP_REQUIRED",
                    "Please verify your company email before logging in.",
                    null
            );
        }

        // Generate JWT only after tenant verification


        String token = jwtService.generateToken(user);

        return new LoginResponse(
                true,
                "LOGIN_SUCCESS",
                "Login successful",
                token
        );
    }
}
