package com.example.backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.io.Serializable;
import java.time.Instant;

/**
 * DTO for {@link com.example.backend.entities.Brand}
 */
@Data
@NoArgsConstructor
public class BrandDetailDto implements Serializable {
    Integer id;
    @NotNull
    @Size(max = 30)
    String name;
    @Size(max = 40)
    String websiteUrl;
    Boolean isActive;
    @Size(max = 80)
    String countryOfOrigin;
    @NotNull
    Instant createdOn;
    Instant updatedOn;
    Integer noOfSaleItems;
}