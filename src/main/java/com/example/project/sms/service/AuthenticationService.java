package com.example.project.sms.service;

import com.example.project.sms.dto.LoginRequest;
import com.example.project.sms.dto.LoginResponse;
import com.example.project.sms.entity.RefreshToken;
import com.example.project.sms.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

//up-8

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;


    public LoginResponse login(LoginRequest request){
        Authentication authentication =authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String accessToken = jwtService.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());
        return new LoginResponse(accessToken,refreshToken.getToken());
    }

    public LoginResponse refreshToken(String refreshToken){
        RefreshToken verifyToken = refreshTokenService.verifyRefreshToken(refreshToken);
        UserDetails userDetails = User.builder().username(
                        verifyToken.getStudent().getEmail()
                )
                .password(
                        verifyToken.getStudent().getPassword()
                )
                .roles(
                        verifyToken.getStudent().getRole()
                )
                .build();
        String newAccessToken = jwtService.generateToken(userDetails);
        RefreshToken newRefreshToken = refreshTokenService.rotateRefreshToken(
                verifyToken
        );
        return
                new LoginResponse(
                        newAccessToken,newRefreshToken.getToken()
        );
    }

    public void logout(String refreshToken){//if user logout will we delete JWT from db ? jwt is stateless so our access token is not stored in db so we not delete jwt in server side so at logout we revoke it
        refreshTokenService.revokeRefreshToken(refreshToken);
    }
}
