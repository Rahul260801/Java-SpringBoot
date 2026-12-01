package com.example.project.sms.service;


import com.example.project.sms.entity.OtpVerfication;
import com.example.project.sms.repository.OtpVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

//up-7
@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {
    private final EmailService emailService;
    private final OtpVerificationRepository otpRepository;
    private final SecureRandom secureRandom= new SecureRandom();

    @Override
    public void generateAndSendOtp(String email) {

        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        OtpVerfication verification = new OtpVerfication();

        verification.setEmail(email);
        verification.setOtp(otp);
        verification.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        verification.setVerified(false);

        otpRepository.save(verification);

        // Send OTP to email
        emailService.sendOtpEmail(email, otp);
    }


    @Override
    public void verifyOtp(String email, String otp) {

        OtpVerfication verification = otpRepository
                .findTopByEmailOrderByIdDesc(email)
                .orElseThrow(() -> new RuntimeException("Otp not found"));

        if (verification.isVerified()) {
            throw new RuntimeException("Otp already verified");
        }

        if (LocalDateTime.now().isAfter(verification.getExpiresAt())) {
            throw new RuntimeException("Otp expired");
        }

        if (!verification.getOtp().equals(otp)) {
            throw new RuntimeException("Invalid otp");
        }

        verification.setVerified(true);
        otpRepository.save(verification);
    }
}