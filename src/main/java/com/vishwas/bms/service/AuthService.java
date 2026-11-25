package com.vishwas.bms.service;

import com.vishwas.bms.dto.LoginResponse;
import com.vishwas.bms.entity.Employee;
import com.vishwas.bms.entity.Tenant;
import com.vishwas.bms.entity.User;
import com.vishwas.bms.repository.EmployeeRepository;
import com.vishwas.bms.repository.UserRepository;
import com.vishwas.bms.types.AuthProviderType;
import com.vishwas.bms.types.EmployeeStatusType;
import com.vishwas.bms.types.RoleType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


@RequiredArgsConstructor
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeRepository employeeRepository;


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
    public ResponseEntity<?> mydetails(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, Object> user = new HashMap<>();

        String userid = authentication.getName();
        String tenantid = authentication.getDetails().toString();

        user.put("userId", userid);
        user.put(
                "tenantId",
                tenantid
        );
        user.put(
                "roles",
                authentication.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );
        UUID userId = UUID.fromString(userid);

        User authuser = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));



            boolean employeeexist = employeeRepository.existsByUserId(userId);
            if(!employeeexist) {
                Employee employee = new Employee(
                        null,
                        authuser.getId(),
                        authuser.getTenantName(),
                        authuser.getUsername(),
                        EmployeeStatusType.ACTIVE,
                        RoleType.COMPANY_ADMIN.name(),
                        LocalDate.now()
                );
                employeeRepository.save(employee);
            }
            else{
                Employee employee = employeeRepository.findByUserId(userId)
                        .orElseThrow(() -> new UsernameNotFoundException("User not found"));

                employee.setStatus(EmployeeStatusType.ACTIVE);
                employeeRepository.save(employee);
            }



        user.put("username" , authuser.getUsername());
        user.put("tenant" , authuser.getTenantName());

        return ResponseEntity.ok(user);
    }
}
