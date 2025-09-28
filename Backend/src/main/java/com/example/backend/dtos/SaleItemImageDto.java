package com.example.backend.dtos;

import com.example.backend.entities.Seller;
import com.example.backend.entities.User;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaleItemImageDto {
    Integer id;
    @NotNull
    @Size(max = 60)
    String model;
    @NotNull
    String brandName;
    @NotNull
    String description;
    @NotNull
    Integer price;
    Integer ramGb;
    BigDecimal screenSizeInch;
    Integer storageGb;
    @Size(max = 30)
    String color;
    @NotNull
    Integer quantity;
    Instant createdOn;
    Instant updatedOn;
    User seller;
    List<ImageDto> saleItemImages;
}
