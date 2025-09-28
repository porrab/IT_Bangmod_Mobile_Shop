package com.example.backend.controllers.v2;

import com.example.backend.dtos.PaginatedSaleItemResponse;
import com.example.backend.dtos.SaleItemCreateDto;
import com.example.backend.dtos.SaleItemDetailDto;
import com.example.backend.dtos.SaleItemImageDto;
import com.example.backend.services.SaleItemImageService;
import com.example.backend.services.SellerSaleItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController("v2SellerController")
@RequestMapping("itb-mshop/v2/sellers")
public class SellerController {

    @Autowired
    private SellerSaleItemService sellerSaleItemService;

    @Autowired
    private SaleItemImageService saleItemImageService;

    @GetMapping("/{id}/sale-items")
    public ResponseEntity<PaginatedSaleItemResponse> getSellerSaleItems(
            @PathVariable Integer id,
            @RequestParam Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String sortField,
            @RequestParam(defaultValue = "asc") String sortDirection) {

        PaginatedSaleItemResponse response = sellerSaleItemService.getSellerSaleItems(
                id, page, size, sortField, sortDirection
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/sale-items")
    public ResponseEntity<SaleItemImageDto> createSellerSaleItem(
            @PathVariable Integer id,
            @ModelAttribute SaleItemCreateDto saleItemCreateDto,
            @RequestParam(required = false) List<MultipartFile> images) {


        SaleItemDetailDto saleItemDetail = sellerSaleItemService.createSellerSaleItem(id, saleItemCreateDto);
        SaleItemImageDto fullDto = saleItemImageService.store(images, saleItemDetail.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(fullDto);
    }
}