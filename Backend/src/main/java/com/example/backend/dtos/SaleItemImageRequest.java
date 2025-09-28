package com.example.backend.dtos;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;



import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleItemImageRequest {
    private Integer order;
    private String fileName;
    @Setter
    private ImageUpdateStatus status;
    @Setter
    private MultipartFile imageFile;

    public void setOrder(Integer order) {
        this.order = order != null ? order : 0;
    }

    public void setFileName(String fileName) {
        this.fileName = (fileName != null && !fileName.trim().isEmpty()) ? fileName.trim() : null;
    }

    public static List<SaleItemImageRequest> filterValidImages(List<SaleItemImageRequest> imageInfos) {
        if (imageInfos == null) return List.of();
        return imageInfos.stream()
                .filter(img -> (img.getFileName() != null && !img.getFileName().isEmpty())
                        || (img.getImageFile() != null && !img.getImageFile().isEmpty()))
                .collect(Collectors.toList());
    }

}