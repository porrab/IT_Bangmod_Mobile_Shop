package com.example.backend.services;

import com.example.backend.dtos.*;
import com.example.backend.entities.*;
import com.example.backend.exceptions.CreateException;
import com.example.backend.models.AuthUser;
import com.example.backend.repositories.SaleItemImageRepository;
import com.example.backend.repositories.SaleItemRepository;
import com.example.backend.repositories.UserRepository;
import com.example.backend.security.AuthHelpers;
import com.example.backend.utils.Mapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.criteria.Predicate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SellerSaleItemService {

    @Autowired
    private Mapper mapper;
    @Autowired
    private SaleItemRepository saleItemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BrandService brandService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private SaleItemImageRepository saleItemImageRepository;

    // Use AuthHelpers for all authentication checks
    private void validateSeller(Integer sellerId) {
        AuthUser currentUser = AuthHelpers.requireActiveSeller(sellerId);

        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Seller not found"));

        if (seller.getUserType() != Role.SELLER) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not a seller");
        }
    }

    // Paginated list of sale items for a seller
    public PaginatedSaleItemResponse getSellerSaleItems(
            Integer sellerId,
            Integer page,
            Integer size,
            String sortField,
            String sortDirection) {

        validateSeller(sellerId);

        String field = (sortField != null && !sortField.isEmpty()) ? sortField : "id";
        String direction = (sortDirection != null && !sortDirection.isEmpty()) ? sortDirection : "asc";

        Sort.Order primaryOrder = new Sort.Order(Sort.Direction.fromString(direction), field);
        Sort.Order secondaryOrder = new Sort.Order(Sort.Direction.ASC, "id");
        Sort sort = Sort.by(primaryOrder, secondaryOrder);

        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<SaleItem> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("seller").get("id"), sellerId));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<SaleItem> resultPage = saleItemRepository.findAll(spec, pageable);

        List<SaleItemImageDto> content = resultPage.getContent().stream()
                .map(saleItem -> {
                    SaleItemImageDto dto = new SaleItemImageDto();
                    dto.setId(saleItem.getId());
                    dto.setModel(saleItem.getModel());
                    dto.setBrandName(saleItem.getBrand().getName());
                    dto.setDescription(saleItem.getDescription());
                    dto.setPrice(saleItem.getPrice());
                    dto.setRamGb(saleItem.getRamGb());
                    dto.setScreenSizeInch(saleItem.getScreenSizeInch());
                    dto.setStorageGb(saleItem.getStorageGb());
                    dto.setColor(saleItem.getColor());
                    dto.setQuantity(saleItem.getQuantity());
                    dto.setCreatedOn(saleItem.getCreatedOn());
                    dto.setUpdatedOn(saleItem.getUpdatedOn());
                    dto.setSeller((Seller) saleItem.getSeller());
                    dto.setSaleItemImages(getImagesDto(saleItem.getId()));
                    return dto;
                }).collect(Collectors.toList());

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

    // Create a new sale item for the seller
    public SaleItemDetailDto createSellerSaleItem(Integer sellerId, SaleItemCreateDto saleItemCreateDto) {
        validateSeller(sellerId);

        try {
            User seller = userRepository.findById(sellerId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Seller not found"));

            SaleItem saleItem = mapper.map(saleItemCreateDto, SaleItem.class);
            saleItem.setSeller(seller);

            // Set brand if provided
            if (saleItemCreateDto.getBrand() != null && saleItemCreateDto.getBrand().getId() != null) {
                Integer brandId = saleItemCreateDto.getBrand().getId();
                BrandDetailDto brandDto = brandService.getBrandById(brandId);
                if (brandDto == null) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found");
                }
                Brand brand = modelMapper.map(brandDto, Brand.class);
                saleItem.setBrand(brand);
            }

            SaleItem created = saleItemRepository.save(saleItem);
            return mapper.map(created, SaleItemDetailDto.class);

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new CreateException("Sale item create failed: " + e.getMessage());
        }
    }

    // Get images for a sale item
    private List<ImageDto> getImagesDto(Integer saleItemId) {
        return saleItemImageRepository.findImagesBySaleItemIdOrdered(saleItemId)
                .stream()
                .map(img -> new ImageDto(img.getFileName(), img.getImageViewOrder()))
                .collect(Collectors.toList());
    }
}