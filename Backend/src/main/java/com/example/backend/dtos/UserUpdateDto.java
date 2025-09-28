package com.example.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserUpdateDto {
    @NotBlank
    private String nickName;

    @NotBlank
    private String fullName;
}
