package com.vishwas.bms.service;


import com.vishwas.bms.entity.Otp;
import com.vishwas.bms.entity.User;
import com.vishwas.bms.repository.OtpRepository;
import com.vishwas.bms.types.OtpType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OtpService {
    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRATION_MINUTES = 5;

    private final OtpRepository otpRepository;

    public String generateOtp() {
        // Generate a 6-digit numeric OTP
        Random random = new Random();
        StringBuilder otp = new StringBuilder();

        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(random.nextInt(10));
        }

        return otp.toString();
    }

    public Otp createOtp(User user, OtpType type) {
        // Clean up expired OTPs for this user
        cleanUpExpiredOtps(user.getId());

        // Generate and save new OTP
        String code = generateOtp();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(OTP_EXPIRATION_MINUTES);

        Otp otp = Otp.builder()
                .code(code)
                .createdAt(now)
                .expiresAt(expiresAt)
                .verified(false)
                .type(type)
                .user(user)
                .build();
        return otpRepository.save(otp);
    }

    public boolean validateOtp(User user, String code, OtpType type) {
        LocalDateTime now = LocalDateTime.now();

        Optional<Otp> otpOptional = otpRepository.findByCodeAndUser_IdAndTypeAndVerifiedIsFalseAndExpiresAtAfter(
                code, user.getId(), type, now);

        if (otpOptional.isPresent()) {
            Otp otp = otpOptional.get();
            otp.setVerified(true);
            otpRepository.save(otp);
            return true;
        }

        return false;
    }

    private void cleanUpExpiredOtps(UUID userId) {
        LocalDateTime now = LocalDateTime.now();
        List<Otp> expiredOtps = otpRepository.findByUser_IdAndVerifiedIsFalseAndExpiresAtBefore(userId, now);
        otpRepository.deleteAll(expiredOtps);
    }
}
