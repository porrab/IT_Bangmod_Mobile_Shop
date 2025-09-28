package com.example.backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

@Data
@NoArgsConstructor
public class BrandCreateDto implements Serializable {
    Integer id;

    @NotNull
    @Size(max = 30)
    String name;

    @Size(max = 40)
    String websiteUrl;

    Boolean isActive;

    @Size(max = 80)
    String countryOfOrigin;

    Integer noOfSaleItems;

    public void setName(String name) {
        this.name = name != null && !name.trim().isEmpty() ? name.trim() : null;
    }
}