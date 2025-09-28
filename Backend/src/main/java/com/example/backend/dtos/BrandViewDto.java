package com.example.backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrandViewDto implements Serializable {
    Integer id;
    @NotNull
    @Size(max = 30)
    String name;


    public void setName(String name) {
        this.name = name != null && !name.trim().isEmpty() ? name.trim() : null;
    }

}