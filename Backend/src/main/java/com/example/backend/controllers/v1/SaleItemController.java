package com.example.backend.controllers.v1;

import com.example.backend.dtos.SaleItemCreateDto;
import com.example.backend.dtos.SaleItemDetailDto;
import com.example.backend.dtos.SaleItemViewDto;
import com.example.backend.services.FileStorageService;
import com.example.backend.services.SaleItemImageService;
import com.example.backend.services.SaleItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/itb-mshop/v1/sale-items")
public class SaleItemController {

    @Autowired
    private SaleItemService saleitemService;
    @Autowired
    private FileStorageService fileService;
    @Autowired
    SaleItemImageService saleItemImageService;

    @GetMapping("")
    public ResponseEntity<List<SaleItemViewDto>> getAllSaleItems() {
        List<SaleItemViewDto> saleItems = saleitemService.findAll();
        return ResponseEntity.ok(saleItems);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleItemDetailDto> getSaleItemById(@PathVariable int id) {
        SaleItemDetailDto saleItem = saleitemService.findSaleItemById(id);
        return ResponseEntity.ok(saleItem);
    }

    @PostMapping("")
    public ResponseEntity<SaleItemDetailDto> createSaleItem(
            @RequestBody SaleItemCreateDto saleItemCreateDto) {
        SaleItemDetailDto saleItem = saleitemService.createSaleItem(saleItemCreateDto);
        return ResponseEntity.status(201).body(saleItem);
    }

//    @PutMapping("/{id}")
//    public ResponseEntity<SaleItemDetailDto> updateSaleItem(
//            @PathVariable int id, @RequestBody SaleItemCreateDto saleItemUpdateDto
//    ){
//
//        SaleItemDetailDto saleItem = saleitemService.updateSaleItems(id, saleItemUpdateDto);
//        return ResponseEntity.status(200).body(saleItem);
//    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSaleItem(@PathVariable int id) {
        saleitemService.deleteSaleItems(id);
        saleItemImageService.deleteImages(id);
        return ResponseEntity.noContent().build();
    }

}

