package com.example.project.sms.service;

//up-6
public interface OtpService {
    void generateAndSendOtp(String email);
    void verifyOtp(String email,String otp);
}
