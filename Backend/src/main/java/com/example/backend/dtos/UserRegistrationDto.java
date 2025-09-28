package com.example.backend.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRegistrationDto {
    @NotBlank(message = "Nickname cannot be blank")
    @Size(max = 50)
    private String nickName;

    @NotBlank(message = "Email cannot be blank")
    @Email
    private String email;

    @NotBlank(message = "Full name cannot be blank")
    @Size(min = 4, max = 40)
    private String fullName;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 8)
    private String password;

    private String phoneNumber;
    private String bankName;
    private String bankAccount;
    private String idCardNumber;

    @NotBlank(message = "Role must be specified")
    private String userTypeString;
}