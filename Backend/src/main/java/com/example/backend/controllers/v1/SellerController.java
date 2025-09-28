package com.example.backend.controllers.v1;

import com.example.backend.services.SellerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("itb-mshop/v1/seller")
public class SellerController {

    @Autowired
    private SellerService sellerService;

    @PostMapping("/{id}/documents")
    public ResponseEntity<?> uploadDocument(@PathVariable Integer id,
                                            @RequestParam("frontImage") MultipartFile frontImage
                                            , @RequestParam("backImage") MultipartFile backImage
    ) {
        sellerService.uploadNationalIdPhotos(id, frontImage, backImage);
        return ResponseEntity.ok().build();
    }
}
