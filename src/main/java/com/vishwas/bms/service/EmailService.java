package com.vishwas.bms.service;

import lombok.RequiredArgsConstructor;

import org.springframework.core.env.Environment;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;
    private final Environment env;


    @Async("mailTaskExecutor")
    public void sendOtpEmail(String toEmail, String otpCode) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(env.getProperty("spring.mail.username"));
        message.setTo(toEmail);
        message.setSubject("Your OTP Code");
        message.setText("Your OTP code is: " + otpCode + "\nThis code will expire in 5 minutes.");

        mailSender.send(message);
    }

    @Async("mailTaskExecutor")
    public void sendOnboardEmail(String toEmail, String token) {

        try {
            String activationLink =
                    "http://localhost:5173/accept-invitation?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(env.getProperty("spring.mail.username"));
            message.setTo(toEmail);
            message.setSubject("Activate your OneSpace CRM account");

            message.setText(
                    "Your account has been created on OneSpace CRM.\n\n" +
                            "Click the link below to set your password:\n\n" +
                            activationLink +
                            "\n\nThis invitation expires in 24 hours."
            );

            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("Failed to send invitation email to {}" + toEmail + e);
        }
    }
}
