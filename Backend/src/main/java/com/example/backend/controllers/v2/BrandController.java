package com.example.backend.controllers.v2;

import com.example.backend.dtos.BrandDetailDto;
import com.example.backend.services.BrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("v2BrandController")
@RequestMapping("itb-mshop/v2/brands")
public class BrandController {
    @Autowired
    private BrandService brandService;

    @GetMapping("")
    public ResponseEntity<List<BrandDetailDto>> getAllBrands(){
        List<BrandDetailDto> brandDetailDto = brandService.getAllBrandASC();
        return ResponseEntity.ok(brandDetailDto);
    }
}
