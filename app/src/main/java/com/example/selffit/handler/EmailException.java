package com.example.selffit.handler;
public class EmailException extends Exception {

    public EmailException() {
        super("Invalid email format. Email must contain '@gmail.com'");
    }

    public EmailException(String message) {
        super(message);
    }

    public EmailException(String message, Throwable cause) {
        super(message, cause);
    }
}