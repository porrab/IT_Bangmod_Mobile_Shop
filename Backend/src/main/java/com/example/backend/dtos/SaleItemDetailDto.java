package com.example.backend.dtos;

import com.example.backend.entities.Seller;
import com.example.backend.entities.User;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Getter
@Setter
@NoArgsConstructor
@ToString
public class SaleItemDetailDto implements Serializable {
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
    public void setModel(String model) {
        this.model = model != null && !model.trim().isEmpty() ? model.trim() : null;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName != null && !brandName.trim().isEmpty() ? brandName.trim() : null;
    }

    public void setDescription(String description) {
        this.description = description != null && !description.trim().isEmpty() ? description.trim() : null;
    }

    public void setColor(String color) {
        this.color = (color != null && !color.trim().isEmpty()) ? color.trim() : null;
    }
    public void  setQuantity(Integer quantity) {
        this.quantity = (quantity == null || quantity < 0 ) ? 1 : quantity;
    }
}