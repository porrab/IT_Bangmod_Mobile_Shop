package com.example.backend.dtos;

import com.example.backend.entities.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SellerResponseDto {
    private int id;
    private String email;
    private String fullName;
    private String nickName;
    private String phoneNumber;
    private String bankName;
    private String bankAccount;
    private String idCardNumber;
    private String idCardImageFront;
    private String idCardImageBack;
    private Role userType;

    public SellerResponseDto(SellerResponseDto seller) {
        this.id = seller.getId();
        this.email = seller.getEmail();
        this.fullName = seller.getFullName();
        this.nickName = seller.getNickName();
        this.phoneNumber = seller.getPhoneNumber();
        this.bankName = seller.getBankName();
        this.bankAccount = seller.getBankAccount();
        this.idCardNumber = seller.getIdCardNumber();
        this.idCardImageFront = seller.getIdCardImageFront();
        this.idCardImageBack = seller.getIdCardImageBack();
        this.userType = seller.getUserType();
    }
//    private String mask(String value) {
//        if (value == null || value.length() <= 3) {
//            return value; // Return original value if it's too short to mask
//        }
//        int maskLength = value.length() - 4;
//        StringBuilder masked = new StringBuilder();
//        for (int i = 0; i < maskLength; i++) {
//            masked.append("*");
//        }
//        masked.append(value, maskLength, value.length()-1);
//        masked.append("*");
//        return masked.toString();
//    }
//
//    public String getBankAccount() {
//        return mask(this.bankAccount);
//    }
//
//    public String getIdCardNumber() {
//        return mask(this.idCardNumber);
//    }
//
//    public String getPhoneNumber() {
//        return mask(this.phoneNumber);
//    }

}