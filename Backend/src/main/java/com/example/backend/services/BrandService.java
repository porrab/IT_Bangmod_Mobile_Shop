package com.example.backend.services;

import com.example.backend.dtos.BrandCreateDto;
import com.example.backend.dtos.BrandDetailDto;
import com.example.backend.dtos.BrandViewDto;
import com.example.backend.entities.Brand;
import com.example.backend.entities.SaleItem;
import com.example.backend.exceptions.CreateException;
import com.example.backend.exceptions.DeleteException;
import com.example.backend.exceptions.UpdateException;
import com.example.backend.repositories.BrandRepository;
import com.example.backend.repositories.SaleItemRepository;
import com.example.backend.utils.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BrandService {
    @Autowired
    private Mapper mapper;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private SaleItemRepository saleItemRepository;

    public List<BrandDetailDto> getAllBrands() {
        List<Brand> existingBrands = brandRepository.findAllByOrderByCreatedOnAscIdAsc();
        return mapper.mapList(existingBrands, BrandDetailDto.class);
    }

    public List<BrandDetailDto> getAllBrandASC() {
        List<Brand> existingBrands = brandRepository.findAllByOrderByNameAsc();
        return mapper.mapList(existingBrands, BrandDetailDto.class);
    }

    public BrandDetailDto getBrandById(int id) {
        Brand existingBrand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found for this id : " + id));

        BrandDetailDto dto = mapper.map(existingBrand, BrandDetailDto.class);
        int noSaleItem = saleItemRepository.countByBrandId(existingBrand.getId());
        dto.setNoOfSaleItems(noSaleItem);
        return dto;
    }

    public BrandCreateDto createBrand(BrandCreateDto brandCreateDto) {
        try {
            if (brandCreateDto.getIsActive() == null) {
                brandCreateDto.setIsActive(true);
            }

            brandCreateDto.setId(null);

            String normalizedName = brandCreateDto.getName().trim().toLowerCase();
            boolean exists = brandRepository.existsByNameIgnoreCase(normalizedName);
            if (exists) {
                throw new CreateException("Brand name already exists");
            }

            Brand newBrand = mapper.map(brandCreateDto, Brand.class);
            return mapper.map(brandRepository.save(newBrand), BrandCreateDto.class);
        } catch (CreateException e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        } catch (Exception e) {
            throw new CreateException("Fail to create Brand: " + e.getMessage());
        }
    }

    public BrandDetailDto updateBrand(int id, BrandCreateDto brandCreateDto) {
        Brand updateBrand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found for this id : " + id));

        // Normalize new name for duplicate check
        String newName = brandCreateDto.getName() != null ? brandCreateDto.getName().trim() : null;
        if (newName != null) {
            boolean isDuplicate = brandRepository.findAll().stream()
                    .anyMatch(b -> b.getId() != id && b.getName() != null && b.getName().trim().equalsIgnoreCase(newName));
            if (isDuplicate) {
                throw new UpdateException("Brand name already exists: " + newName);
            }
        }

        try {
            if (newName != null) {
                updateBrand.setName(newName);
            }
            updateBrand.setWebsiteUrl(brandCreateDto.getWebsiteUrl());
            if (brandCreateDto.getIsActive() != null) {
                updateBrand.setIsActive(brandCreateDto.getIsActive());
            }
            updateBrand.setCountryOfOrigin(brandCreateDto.getCountryOfOrigin());


            Brand savedBrand = brandRepository.save(updateBrand);
            BrandDetailDto dto = mapper.map(savedBrand, BrandDetailDto.class);
            int noSaleItem = saleItemRepository.countByBrandId(savedBrand.getId());
            dto.setNoOfSaleItems(noSaleItem);
            return dto;
        } catch (Exception e) {
            throw new UpdateException("Fail to update Brand: " + e.getMessage());
        }
    }


    @Transactional
    public void deleteBrand(int id) {
        if (!brandRepository.existsById(id)) {
            throw new ResourceNotFoundException("Brand not found for this id: " + id);
        }
        Optional<Brand> optionalBrand = brandRepository.findByIdAndDeletedFalse(id);

        if (optionalBrand.isEmpty()) {
            throw new DeleteException("The requested brand does not exist or has already been deleted.");
        }

        Brand brandToDelete = optionalBrand.get();

        List<SaleItem> saleItemsUsingBrand = saleItemRepository.findByBrandAndDeletedFalse(brandToDelete);

        if (!saleItemsUsingBrand.isEmpty()) {
            throw new DeleteException("Cannot delete brand because there are still sale items using this brand.");
        }

        brandToDelete.setDeleted(true);
        brandToDelete.setDeletedAt(Instant.from(LocalDateTime.now()));
        brandRepository.save(brandToDelete);
    }
}

