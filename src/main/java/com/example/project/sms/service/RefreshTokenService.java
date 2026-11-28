package com.example.project.sms.service;

import com.example.project.sms.entity.RefreshToken;
import com.example.project.sms.entity.Student;
import com.example.project.sms.repository.RefreshTokenRepository;
import com.example.project.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

//up-4
@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final StudentRepository studentRepository;// to find student basis on email
    private final RefreshTokenRepository refreshTokenRepository;// is for storing,updating refresh token in db

    @Value("${refresh.expiration-days}")
    private long refreshTokenExpiryDays;

    public RefreshToken createRefreshToken(String email){
        Student student = studentRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("Student not find with email"));
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());//random unique token generate and stored in db

        refreshToken.setStudent(student);// token assoicated with student
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(refreshTokenExpiryDays)); // setting expiry
        refreshToken.setRevoked(false);// initlaly false b/c new token is valid
        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyRefreshToken(String token){
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(()-> new RuntimeException("invalid refresh token"));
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
        oldRefreshToken.setRevoked(true); //this invalidates the old refresh token now old token will not used
        refreshTokenRepository.save(oldRefreshToken);// we're persisting old revoke state in the db
        return createRefreshToken(oldRefreshToken.getStudent().getEmail()); // we take old token its assocaited student email and create new refresh token
    }
}
