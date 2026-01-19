package com.example.selffit.handler;

public class EmailValidator {

    public static void validateEmail(String email) throws EmailException {
        if (email == null || email.isEmpty()) {
            throw new EmailException("Email cannot be empty");
        }

        // Check if email ends with @gmail.com (case insensitive)
        if (!email.toLowerCase().endsWith("@gmail.com")) {
            throw new EmailException("Email must end with '@gmail.com'");
        }

        // Additional validation
        int atIndex = email.indexOf("@");
        if (atIndex == -1 || atIndex == 0 || atIndex == email.length() - 1) {
            throw new EmailException("Invalid email format");
        }

        // Check for valid characters before @
        String localPart = email.substring(0, atIndex);
        if (localPart.isEmpty()) {
            throw new EmailException("Email must have characters before '@gmail.com'");
        }
    }
}