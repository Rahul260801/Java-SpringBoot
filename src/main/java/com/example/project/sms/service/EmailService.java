package com.example.project.sms.service;

import org.springframework.stereotype.Component;

//up-2
@Component
public interface EmailService {
    void sendOtpEmail(String email,String otp);
}
