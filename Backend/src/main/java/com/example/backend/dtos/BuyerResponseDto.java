package com.example.backend.dtos;

import com.example.backend.entities.Role;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BuyerResponseDto {
    private int id;
    private String email;
    private String fullName;
    private Role userType;
    private String nickName;

    public BuyerResponseDto(BuyerResponseDto buyer) {
        this.id = buyer.getId();
        this.email = buyer.getEmail();
        this.fullName = buyer.getFullName();
        this.nickName = buyer.getNickName();
        this.userType = buyer.getUserType();
    }
}
