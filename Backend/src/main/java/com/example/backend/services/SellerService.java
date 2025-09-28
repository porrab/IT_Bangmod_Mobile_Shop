package com.example.backend.services;

import com.example.backend.entities.Seller;
import com.example.backend.repositories.SellerRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class SellerService {
    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private  FileStorageService fileStorageService;

    public Seller uploadNationalIdPhotos(Integer sellerId, MultipartFile frontImage, MultipartFile backImage) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(()-> new EntityNotFoundException("Seller not found with id: " + sellerId));

        String frontImageFileName = fileStorageService.storeFile(frontImage);
        String backImageFileName = fileStorageService.storeFile(backImage);

        seller.setIdCardImageFront(frontImageFileName);
        seller.setIdCardImageBack(backImageFileName);

        return sellerRepository.save(seller);
    }
}
