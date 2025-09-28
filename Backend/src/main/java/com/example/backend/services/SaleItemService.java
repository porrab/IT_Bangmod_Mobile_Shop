package com.example.backend.services;

import com.example.backend.dtos.*;
import com.example.backend.entities.*;

import com.example.backend.exceptions.CreateException;
import com.example.backend.exceptions.DeleteException;
import com.example.backend.exceptions.UpdateException;
import com.example.backend.repositories.*;
import com.example.backend.utils.Mapper;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
import jakarta.persistence.criteria.Predicate;
import java.util.stream.Collectors;

@Service
public class SaleItemService {

    @Autowired
    private Mapper mapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SaleItemRepository saleItemRepository;
    @Autowired
    private BrandService brandService;
    @Autowired
    private StoragegbViewRepository storagegbViewRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private SaleItemImageRepository saleItemImageRepository;

    @Autowired
    private BrandRepository brandRepository;

    public List<SaleItemViewDto> findAll() {
        List<SaleItem> existingSaleItems = saleItemRepository.findAll();
        return mapper.mapList(existingSaleItems, SaleItemViewDto.class);
    }
//    Pagible
public PaginatedSaleItemResponse findAllPaginationFilterSorting(
        List<String> filterBrands,
        List<Integer> filterStorages,
        Integer priceLower,
        Integer priceUpper,
        String searchKeyWord,
        Integer page,
        Integer size,
        String sortField,
        String sortDirection
) {
    // Default sorting
    String field = (sortField != null && !sortField.isEmpty()) ? sortField : "id";
    String direction = (sortDirection != null && !sortDirection.isEmpty()) ? sortDirection : "asc";

    Sort.Order primaryOrder = new Sort.Order(Sort.Direction.fromString(direction), field);
    Sort.Order secondaryOrder = new Sort.Order(Sort.Direction.ASC, "id"); // stable secondary sort
    Sort sort = Sort.by(primaryOrder, secondaryOrder);

    Pageable pageable = PageRequest.of(page, size, sort);

    // Build dynamic specification
    Specification<SaleItem> spec = (root, query, cb) -> {
        List<Predicate> predicates = new ArrayList<>();

        if (filterBrands != null && !filterBrands.isEmpty()) {
            predicates.add(root.get("brand").get("name").in(filterBrands));
        }

        if (filterStorages != null && !filterStorages.isEmpty()) {
            predicates.add(root.get("storageGb").in(filterStorages));
        }

        if (priceLower != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("price"), priceLower));
        }

        if (priceUpper != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("price"), priceUpper));
        }

        if (searchKeyWord != null && !searchKeyWord.isBlank()) {
            String likePattern = "%" + searchKeyWord.toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("model")), likePattern),
                    cb.like(cb.lower(root.get("description")), likePattern)
            ));
        }

        return cb.and(predicates.toArray(new Predicate[0]));
    };

    // Execute query
    Page<SaleItem> resultPage = saleItemRepository.findAll(spec, pageable);

    // Map SaleItem to SaleItemImageDto
    List<SaleItemImageDto> content = resultPage.getContent().stream()
            .map(this::buildSaleItemImageDto)
            .collect(Collectors.toList());

    String sortString = resultPage.getSort().stream()
            .map(order -> order.getProperty() + ": " + order.getDirection())
            .collect(Collectors.joining(", "));

    return new PaginatedSaleItemResponse(
            content,
            resultPage.isLast(),
            resultPage.isFirst(),
            resultPage.getTotalPages(),
            resultPage.getTotalElements(),
            resultPage.getSize(),
            sortString,
            resultPage.getNumber()
    );
}

//    Find by Id
    public SaleItemDetailDto findSaleItemById(int id) {
        SaleItem saleItem = saleItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SaleItem not found for this id S: " + id));
        return mapper.map(saleItem, SaleItemDetailDto.class);
    }

    public List<StoragegbView> getAllStorageGb() {
        return storagegbViewRepository.findAll();
    }

    public SaleItemDetailDto createSaleItem(SaleItemCreateDto saleItemCreateDto) {
        try {
            SaleItem saleItem = mapper.map(saleItemCreateDto, SaleItem.class);
            Integer brandId = saleItem.getBrand().getId();
            Brand brand = modelMapper.map(brandService.getBrandById(brandId), Brand.class);
            saleItem.setBrand(brand);
            SaleItem created = saleItemRepository.save(saleItem);
            return mapper.map(created, SaleItemDetailDto.class);
        } catch (Exception e) {
            throw new CreateException("Sale item create fail" + e.getMessage());
        }

    }

    public SaleItemDetailDto updateSaleItems(int id, SaleItemUpdateDto saleItemUpdateDto) {
        if (saleItemUpdateDto == null) {
            throw new UpdateException("Sale item update failed: input data is null");
        }

        // Ensure the SaleItem exists
        SaleItem existing = saleItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SaleItem not found for this id: " + id));

        // Skip nulls for partial update
        modelMapper.getConfiguration().setSkipNullEnabled(true);
        modelMapper.map(saleItemUpdateDto, existing);

        // Handle Brand if provided
        if (saleItemUpdateDto.getBrandName() != null && !saleItemUpdateDto.getBrandName().isBlank()) {
            Brand brand = brandRepository.findByName(saleItemUpdateDto.getBrandName())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Brand not found for name: " + saleItemUpdateDto.getBrandName()));
            existing.setBrand(brand);
        }

        // Handle images if provided
        if (saleItemUpdateDto.getImages() != null) {
            List<SaleItemImage> mappedImages = saleItemUpdateDto.getImages().stream()
                    .map(img -> modelMapper.map(img, SaleItemImage.class))
                    .toList();
            existing.setSaleItemImages(mappedImages);
        }

        // Save and return updated entity
        SaleItem updated = saleItemRepository.save(existing);
        return modelMapper.map(updated, SaleItemDetailDto.class);
    }

    public void deleteSaleItems(int id) {
        if (!saleItemRepository.existsById(id)) {
            throw new ResourceNotFoundException("SaleItem not found for this id: " + id);
        }

        try {
            saleItemRepository.deleteById(id);
        } catch (Exception e) {
            throw new DeleteException("Failed to delete sale item: " + e.getMessage());
        }
    }


    private List<ImageDto> getImagesDto(Integer saleItemId) {
        return saleItemImageRepository.findImagesBySaleItemIdOrdered(saleItemId)
                .stream()
                .map(img -> new ImageDto(img.getFileName(), img.getImageViewOrder()))
                .collect(Collectors.toList());
    }

    public SaleItemImageDto buildSaleItemImageDto(SaleItem saleItem) {
        if (saleItem == null) return null;

        SaleItemImageDto dto = new SaleItemImageDto();
        dto.setId(saleItem.getId());
        dto.setModel(saleItem.getModel());
        dto.setBrandName(saleItem.getBrand() != null ? saleItem.getBrand().getName() : null);
        dto.setDescription(saleItem.getDescription());
        dto.setPrice(saleItem.getPrice());
        dto.setRamGb(saleItem.getRamGb());
        dto.setScreenSizeInch(saleItem.getScreenSizeInch());
        dto.setStorageGb(saleItem.getStorageGb());
        dto.setColor(saleItem.getColor());
        dto.setQuantity(saleItem.getQuantity());
        dto.setCreatedOn(saleItem.getCreatedOn());
        dto.setUpdatedOn(saleItem.getUpdatedOn());

        // Map images
        List<ImageDto> images = saleItem.getSaleItemImages() != null
                ? saleItem.getSaleItemImages().stream()
                .map(img -> new ImageDto(img.getFileName(), img.getImageViewOrder()))
                .toList()
                : List.of();

        dto.setSaleItemImages(images);

        return dto;
    }

}