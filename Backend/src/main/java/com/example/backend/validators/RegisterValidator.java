package com.example.backend.validators;

import com.example.backend.dtos.UserRegistrationDto;
import com.example.backend.entities.Role;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class RegisterValidator {

    private final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!*_ /])(?=\\S+$).{8,}$";
    private final Pattern passwordPattern = Pattern.compile(PASSWORD_PATTERN);

    public boolean validateSellerRegistration(UserRegistrationDto userRegistrationDto) {
        // แปลง String → Enum ก่อน
        Role role = Role.valueOf(userRegistrationDto.getUserTypeString().toUpperCase());

        if (role == Role.SELLER) {
            if (isEmpty(userRegistrationDto.getPhoneNumber())) {
                throw new IllegalArgumentException("Mobile number cannot be empty");
            }
            if (isEmpty(userRegistrationDto.getBankName())) {
                throw new IllegalArgumentException("Bank name cannot be empty");
            }
            if (isEmpty(userRegistrationDto.getBankAccount())) {
                throw new IllegalArgumentException("Bank account cannot be empty");
            }
            if (isEmpty(userRegistrationDto.getIdCardNumber())) {
                throw new IllegalArgumentException("National id number cannot be empty");
            }
        }
        return true;
    }

    public void checkPassword(UserRegistrationDto userRegistrationDto) {
        if (userRegistrationDto.getPassword() == null) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        Matcher matcher = passwordPattern.matcher(userRegistrationDto.getPassword());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Password must be at least 8 characters and contain at least one uppercase letter, one lowercase letter, one number, and one special character.");
        }
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}