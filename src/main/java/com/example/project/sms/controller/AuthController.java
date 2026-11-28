package com.example.project.sms.controller;

import com.example.project.sms.dto.LoginRequest;
import com.example.project.sms.dto.LoginResponse;
import com.example.project.sms.entity.RefreshToken;
import com.example.project.sms.security.JwtService;
import com.example.project.sms.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;


//up-6
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request){
        Authentication authentication =authenticationManager.authenticate(// am validating email and pw
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();//after auth success we get user details object of that user
        String accessToken = jwtService.generateToken(userDetails);// we genrate jwt access token with help of existing jwt token
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());//creating refresh token for authenticated user
        return ResponseEntity.ok(new LoginResponse(accessToken,refreshToken.getToken()));//retun both token
    }
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@RequestParam String refreshToken){
        RefreshToken verifyToken = refreshTokenService.verifyRefreshToken(refreshToken);//validating refresh token in db
        UserDetails userDetails = User.builder().username(// we convert student associcated with valid refresh token into user details
                verifyToken.getStudent().getEmail()// setting email,pw,role
        )
                .password(
                        verifyToken.getStudent().getPassword()
                )
                .roles(
                        verifyToken.getStudent().getRole()
                )
                .build();
        String newAccessToken = jwtService.generateToken(userDetails);//new jwt access token genertad with existing jwt service
        RefreshToken newRefreshToken = refreshTokenService.rotateRefreshToken(//old revoke and new generate
                verifyToken
        );
        return ResponseEntity.ok(
                new LoginResponse(
                        newAccessToken,newRefreshToken.getToken()
                )
        );
    }
}
