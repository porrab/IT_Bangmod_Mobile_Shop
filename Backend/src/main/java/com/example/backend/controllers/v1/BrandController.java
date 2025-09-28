package com.example.backend.controllers.v1;

import com.example.backend.dtos.BrandCreateDto;
import com.example.backend.dtos.BrandDetailDto;
import com.example.backend.services.BrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("itb-mshop/v1/brands")
public class BrandController {
    @Autowired
    private BrandService brandService;

    @GetMapping("")
    public ResponseEntity<List<BrandDetailDto>> getAllBrands(){
        List<BrandDetailDto> brandDetailDto = brandService.getAllBrands();
        return ResponseEntity.ok(brandDetailDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BrandDetailDto> getBrandById(@PathVariable int id){
        BrandDetailDto brandDetailDto = brandService.getBrandById(id);
        return ResponseEntity.ok(brandDetailDto);
    }
    @PostMapping("")
    public ResponseEntity<BrandCreateDto> createBrand(@RequestBody BrandCreateDto brand){
        BrandCreateDto brandCreateDto =  brandService.createBrand(brand);
        return ResponseEntity.status(HttpStatus.CREATED).body(brandCreateDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BrandDetailDto> updateBrand(
            @PathVariable int id, @RequestBody BrandCreateDto brand)
    {
        BrandDetailDto brandDetailDto = brandService.updateBrand(id,brand);
        return ResponseEntity.ok(brandDetailDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BrandDetailDto> deleteBrand(@PathVariable int id){
        brandService.deleteBrand(id);
        return ResponseEntity.noContent().build();
    }
}

