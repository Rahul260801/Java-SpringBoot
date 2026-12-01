package com.example.project.sms.repository;

import com.example.project.sms.entity.OtpVerfication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

//up-5
public interface OtpVerificationRepository extends JpaRepository<OtpVerfication,Long> {
    Optional<OtpVerfication> findTopByEmailOrderByIdDesc(String email);
}
