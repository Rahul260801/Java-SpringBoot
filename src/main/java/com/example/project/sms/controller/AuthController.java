package com.example.project.sms.controller;

import com.example.project.sms.dto.LoginRequest;
import com.example.project.sms.dto.LoginResponse;
import com.example.project.sms.entity.RefreshToken;
import com.example.project.sms.security.JwtService;
import com.example.project.sms.service.AuthenticationService;
import com.example.project.sms.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;


//up-3,9
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request){
        return ResponseEntity.ok(
                authenticationService.login(request)
        );
    }
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@RequestParam String refreshToken){
        return ResponseEntity.ok(
                authenticationService.refreshToken(refreshToken)
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestParam String refreshToken){//if user logout will we delete JWT from db ? jwt is stateless so our access token is not stored in db so we not delete jwt in server side so at logout we revoke it
       authenticationService.logout(refreshToken);
        return ResponseEntity.ok(
                "Logout successfull"
        );
    }
}
