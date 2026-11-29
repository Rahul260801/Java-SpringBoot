package com.example.project.sms.exception;

//up-1
public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException(String msg){
        super(msg);
    }
}
