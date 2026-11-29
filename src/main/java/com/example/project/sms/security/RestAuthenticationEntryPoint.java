package com.example.project.sms.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.awt.*;
import java.io.IOException;
import java.util.Map;

//up-5
@Component // spring auto create object and register in container later we can use this component to handle auth failure in spring sec

public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint { //aep is used when user is not authenticated and tries to use protected rwsources
    private final ObjectMapper objectMapper=new ObjectMapper();//om is class of jacksonlibrary used to convert java object to json


    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(
                response.getOutputStream(), Map.of(
                        "status",491,"message","Authentication Required"
                )
        );
    }
}
