package com.example.backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@Entity
@Table(name = "sellers")
public class Seller extends User {

    @Size(max = 15)
    @Column(name = "mobile_number", length = 15)
    private String phoneNumber;

    @Size(max = 20)
    @Column(name = "bank_account", length = 20)
    private String bankAccount;

    @Size(max = 50)
    @Column(name = "bank_name", length = 50)
    private String bankName;

    @Size(max = 50)
    @Column(name = "id_card_number")
    private String idCardNumber;

    @Size(max = 255)
    @Column(name = "national_id_photo_url_front")
    private String idCardImageFront;

    @Size(max = 255)
    @Column(name = "national_id_photo_url_back")
    private String idCardImageBack;

}