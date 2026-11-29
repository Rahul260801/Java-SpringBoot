package com.example.project.sms.exception;


public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException(String msg){
        super(msg);
    }
}
