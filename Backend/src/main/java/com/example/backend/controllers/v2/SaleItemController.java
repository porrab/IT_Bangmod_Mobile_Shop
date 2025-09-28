package com.example.backend.controllers.v2;

import com.example.backend.dtos.*;
import com.example.backend.entities.SaleItemImage;
import com.example.backend.entities.StoragegbView;
import com.example.backend.services.SaleItemImageService;
import com.example.backend.services.SaleItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController("v2SaleItemController")
@RequestMapping("/itb-mshop/v2/sale-items")
public class SaleItemController {

    @Autowired
    private SaleItemService saleItemService;

    @Autowired
    private SaleItemImageService saleItemImageService;

    @GetMapping
    public ResponseEntity<PaginatedSaleItemResponse> getSaleItems(
            @RequestParam(required = false) List<String> filterBrands,
            @RequestParam(required = false) List<Integer> filterStorages,
            @RequestParam(required = false) Integer filterPriceLower,
            @RequestParam(required = false) Integer filterPriceUpper,
            @RequestParam(required = false) String searchKeyWord,
            @RequestParam Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String sortField,
            @RequestParam(defaultValue = "asc") String sortDirection) {

        PaginatedSaleItemResponse response = saleItemService.findAllPaginationFilterSorting(
                filterBrands, filterStorages, filterPriceLower, filterPriceUpper,
                searchKeyWord,
                page, size, sortField, sortDirection
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/storageSize/all")
    public ResponseEntity<List<StoragegbView>> getAllStorageSizes() {
        return ResponseEntity.ok(saleItemService.getAllStorageGb());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleItemImageDto> getSaleItemById(@PathVariable Integer id) {
        SaleItemImageDto saleItemImageDto = saleItemImageService.getSaleItemImages(id);
        return ResponseEntity.ok(saleItemImageDto);
    }

    // -------------------- CREATE SALE ITEM + IMAGES --------------------
    @PostMapping
    public ResponseEntity<SaleItemImageDto> createSaleItem(
            @ModelAttribute SaleItemCreateDto saleItemCreateDto,
            @RequestParam(required = false) List<MultipartFile> images) {

        SaleItemDetailDto saleItemDetail = saleItemService.createSaleItem(saleItemCreateDto);
        SaleItemImageDto fullDto = saleItemImageService.store(images, saleItemDetail.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(fullDto);
    }

    // -------------------- UPDATE IMAGES --------------------
    @PutMapping("/{id}")
    public ResponseEntity<SaleItemImageDto> updateSaleItemAndImages(
            @PathVariable Integer id,
            @ModelAttribute SaleItemUpdateDto saleItemUpdateDto ) {

            saleItemService.updateSaleItems(id, saleItemUpdateDto);


            saleItemImageService.updateImages(id,saleItemUpdateDto);


        SaleItemImageDto updatedDto = saleItemImageService.getSaleItemImages(id);
        return ResponseEntity.ok(updatedDto);
    }

    // -------------------- DELETE SPECIFIC IMAGES --------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSaleItemImages(
            @PathVariable Integer id) {

        saleItemImageService.deleteImages(id);
        return ResponseEntity.noContent().build();
    }
}