package com.vishwas.bms.service;


import com.vishwas.bms.context.TenantContext;
import com.vishwas.bms.dto.AcceptInvitationRequest;
import com.vishwas.bms.dto.UserOnboardRequest;
import com.vishwas.bms.dto.UserResponse;
import com.vishwas.bms.entity.*;
import com.vishwas.bms.repository.*;
import com.vishwas.bms.types.AuthProviderType;
import com.vishwas.bms.types.EmployeeStatusType;
import com.vishwas.bms.types.RoleType;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TenantRepository tenantRepository;
    private final EmailService emailService;
    private final UserInvitationRepository invitationRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public void onboardUser(UserOnboardRequest request) {

        String email = request.getEmailId().trim().toLowerCase();

        String tenantCode = TenantContext.getTenant();
        Tenant tenant = tenantRepository.findByCompanyCode(tenantCode);

        if (tenant == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Tenant not found"
            );
        }
        // 1. Validate email isn't already registered
        if (userRepository.existsByUsername(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User email already registered");
        }
        // 2. Validate role belongs to current tenant

        Role employeeRole = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new IllegalStateException("select a valid role"));

        String temporaryPassword = UUID.randomUUID().toString();

        String passwordHash = passwordEncoder.encode(temporaryPassword);
        // 3. Create User in public schema

        User onboarded = new User(
                null,                                   // id (UUID generated)
                tenant,
                email,                             // username
                passwordHash,
                false,                                   // enabled
                null,                                   // createdAt (@CreationTimestamp)
                AuthProviderType.LOCAL,
                new ArrayList<>(),
                new HashSet<>(Set.of(employeeRole)));
        onboarded =  userRepository.save(onboarded);


        Employee employee = new Employee(
                null,
                onboarded.getId(),
                request.getName(),
                email,
                EmployeeStatusType.INVITED,
                employeeRole.getName().name(),
                LocalDate.now()
        );

        employeeRepository.save(employee);


        String token = generateInvitationToken();




        UserInvitation invitation = UserInvitation.builder()
                .userId(onboarded.getId())
                .tokenHash(hashToken(token))
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        invitationRepository.save(invitation);


        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        emailService.sendOnboardEmail(
                                email, token
                        );
                    }
                }
        );




        // 4. Generate temporary password and encode it
        // 5. Set user status to INVITED
        // 6. Create Employee in tenant schema
        // 7. Assign role to employee
        // 8. Create invitation record
        // 9. Send invitation email after transaction commits
    }

    public String generateInvitationToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Transactional
    public void acceptInvitation(AcceptInvitationRequest request) {

        String tokenHash = hashToken(request.getToken());

        UserInvitation invitation = invitationRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid invitation"
                ));

        if (invitation.getAcceptedAt() != null ||
                invitation.getRevokedAt() != null ||
                !invitation.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invitation expired or already used"
            );
        }

        User user = userRepository.findById(invitation.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setEnabled(true);

        invitation.setAcceptedAt(LocalDateTime.now());

        userRepository.save(user);
        invitationRepository.save(invitation);
    }


    @Transactional(readOnly = true)
    public Page<UserResponse> getUsersForAuthenticatedUser(
            UUID userId,
            Pageable pageable
    ) {
        User currentUser = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found")
                );

        UUID tenantId = currentUser.getTenant();

        return userRepository
                .findByTenant_Tenantid(tenantId, pageable)
                .map(this::toUserResponse);
    }

    private UserResponse toUserResponse(User user) {
        UserResponse response = new UserResponse();

        response.setUsername(user.getUsername());
        response.setEnabled(user.isEnabled());
        response.setCreatedAt(user.getCreatedAt());

        response.setRoles(
                user.getRoles()
                        .stream()
                        .map(role -> role.getName().name())
                        .toList()
        );

        return response;
    }

}
