package com.example.project.sms.service;

import com.example.project.sms.entity.RefreshToken;
import com.example.project.sms.entity.Student;
import com.example.project.sms.exception.InvalidRefreshTokenException;
import com.example.project.sms.repository.RefreshTokenRepository;
import com.example.project.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

//up-2
@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final StudentRepository studentRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${refresh.expiration-days}")
    private long refreshTokenExpiryDays;

    public RefreshToken createRefreshToken(String email){
        Student student = studentRepository.findByEmail(email).orElseThrow(()-> new InvalidRefreshTokenException("Student not find with email"));
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());

        refreshToken.setStudent(student);
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(refreshTokenExpiryDays));
        refreshToken.setRevoked(false);
        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyRefreshToken(String token){
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(()-> new InvalidRefreshTokenException("invalid refresh token"));
        if (refreshToken.isRevoked()){
            throw new RuntimeException("Refresh token revoked");
        }
        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())){
            throw new RuntimeException("refresh token has expired");
        }
        return refreshToken;
    }

    @Transactional
    public RefreshToken rotateRefreshToken(RefreshToken oldRefreshToken){
        oldRefreshToken.setRevoked(true);
        refreshTokenRepository.save(oldRefreshToken);
        return createRefreshToken(oldRefreshToken.getStudent().getEmail());
    }
    @Transactional
    public void revokeRefreshToken(String token){//revoke refresh token so new access token not generate after logout
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(()-> new InvalidRefreshTokenException("Invalid Refresh Token"));
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }
}
