package com.example.backend.services;

import com.example.backend.dtos.*;
import com.example.backend.entities.Brand;
import com.example.backend.entities.SaleItem;
import com.example.backend.entities.SaleItemImage;
import com.example.backend.entities.Seller;
import com.example.backend.exceptions.UpdateException;
import com.example.backend.repositories.BrandRepository;
import com.example.backend.repositories.SaleItemImageRepository;
import com.example.backend.repositories.SaleItemRepository;
import com.example.backend.utils.Mapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SaleItemImageService {

    private static final int MAX_IMAGES = 4;

    @Autowired
    private final SaleItemRepository saleItemRepository;
    @Autowired
    private final SaleItemImageRepository saleItemImageRepository;
    @Autowired
    private final FileStorageService fileStorageService;
    @Autowired
    private final SaleItemService saleItemService;
    @Autowired
    private final Mapper mapper;
    @Autowired
    private final ObjectMapper objectMapper;
    @Qualifier("modelMapper")
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private BrandRepository brandRepository;


    public SaleItemImageService(SaleItemRepository saleItemRepository,
                                SaleItemImageRepository saleItemImageRepository,
                                FileStorageService fileStorageService,
                                SaleItemService saleItemService,
                                Mapper mapper,
                                ObjectMapper objectMapper) {
        this.saleItemRepository = saleItemRepository;
        this.saleItemImageRepository = saleItemImageRepository;
        this.fileStorageService = fileStorageService;
        this.saleItemService = saleItemService;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    // -------------------- GET IMAGES --------------------
    @Transactional
    public SaleItemImageDto getSaleItemImages(Integer saleItemId) {
        SaleItem saleItem = saleItemRepository.findById(saleItemId)
                .orElseThrow(() -> new RuntimeException("Sale item not found"));
        return buildSaleItemImageDto(saleItem);
    }


    // -------------------- CREATE IMAGES --------------------
    @Transactional
    public SaleItemImageDto store(List<MultipartFile> files, Integer saleItemId) {
        if (saleItemId == null) throw new IllegalArgumentException("Sale item ID cannot be null");

        SaleItem saleItem = saleItemRepository.findById(saleItemId)
                .orElseThrow(() -> new RuntimeException("Sale item not found"));

        // Use the safe count method
        int currentCount = saleItemImageRepository.countBySaleItemId(saleItemId);
        int newFilesCount = files != null ? (int) files.stream().filter(f -> !f.isEmpty()).count() : 0;

        if (currentCount + newFilesCount > MAX_IMAGES) {
            throw new IllegalArgumentException(
                    String.format("Maximum %d pictures allowed. Current: %d, Adding: %d",
                            MAX_IMAGES, currentCount, newFilesCount)
            );
        }

        int maxOrder = saleItemImageRepository.findMaxOrderBySaleItemId(saleItemId).orElse(0);

        if (files != null) {
            for (MultipartFile file : files) {
                if (file.isEmpty()) continue;

                String uniqueFilename = fileStorageService.storeFile(file);

                SaleItemImage image = new SaleItemImage();
                image.setSaleItem(saleItem);
                image.setFileName(uniqueFilename);
                image.setImageViewOrder(++maxOrder);
                image.setCreatedOn(Instant.now());
                image.setUpdatedOn(Instant.now());

                saleItemImageRepository.save(image);
            }
        }

        return buildSaleItemImageDto(saleItem);
    }

//    TODO UPdate Image
@Transactional
public void updateImages(Integer saleItemId, SaleItemUpdateDto saleItemUpdateDto) {
    List<SaleItemImageRequest> imageInfos = saleItemUpdateDto.getImages();

    SaleItem saleItem = saleItemRepository.findById(saleItemId)
            .orElseThrow(() -> new RuntimeException("Sale item not found: " + saleItemId));

    if (imageInfos == null || imageInfos.isEmpty()) return;

    // Map existing images by file name
    Map<String, SaleItemImage> existingImageMap = saleItemImageRepository
            .findImagesBySaleItemIdOrdered(saleItemId)
            .stream()
            .collect(Collectors.toMap(SaleItemImage::getFileName, Function.identity()));

    List<SaleItemImage> imagesToSave = new ArrayList<>();
    List<SaleItemImage> imagesToDelete = new ArrayList<>();

    for (SaleItemImageRequest imageInfo : imageInfos) {
        if (imageInfo.getStatus() == null) continue;

        switch (imageInfo.getStatus()) {
            case NEW:
                if (imageInfo.getImageFile() != null && !imageInfo.getImageFile().isEmpty()) {
                    String newFileName = fileStorageService.storeFile(imageInfo.getImageFile());
                    SaleItemImage newImage = new SaleItemImage();
                    newImage.setSaleItem(saleItem);
                    newImage.setFileName(newFileName);
                    newImage.setImageViewOrder(imageInfo.getOrder());
                    newImage.setCreatedOn(Instant.now());
                    newImage.setUpdatedOn(Instant.now());
                    imagesToSave.add(newImage);
                }
                break;

            case DELETE:
                SaleItemImage imageToDelete = existingImageMap.get(imageInfo.getFileName());
                if (imageToDelete != null) {
                    fileStorageService.deleteFile(imageToDelete.getFileName());
                    imagesToDelete.add(imageToDelete);
                }
                break;

            case MOVE:
            case ONLINE:
                SaleItemImage imageToUpdate = existingImageMap.get(imageInfo.getFileName());
                if (imageToUpdate != null) {
                    imageToUpdate.setImageViewOrder(imageInfo.getOrder());
                    imageToUpdate.setUpdatedOn(Instant.now());
                    imagesToSave.add(imageToUpdate);
                }
                break;
        }
    }

    if (!imagesToDelete.isEmpty()) {
        saleItemImageRepository.deleteAll(imagesToDelete);
    }

    if (!imagesToSave.isEmpty()) {
        saleItemImageRepository.saveAll(imagesToSave);
    }
}

    // -------------------- DELETE ONLY IMAGES --------------------
    @Transactional
    public void deleteImages(Integer saleItemId) {
        List<SaleItemImage> images = saleItemImageRepository.findImagesBySaleItemIdOrdered(saleItemId);

        for (SaleItemImage img : images) {
            fileStorageService.deleteFile(img.getFileName());
        }

        saleItemImageRepository.deleteAll(images);
    }
    public List<SaleItemImage> findImagesBySaleItemIds(List<Integer> saleItemIds) {
        return saleItemImageRepository.findBySaleItemIdIn(saleItemIds);
    }

    // -------------------- HELPER METHODS --------------------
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
        dto.setSeller( saleItem.getSeller());
        dto.setCreatedOn(saleItem.getCreatedOn());
        dto.setUpdatedOn(saleItem.getUpdatedOn());

        // Map images
        List<ImageDto> images = saleItem.getSaleItemImages() != null
                ? saleItem.getSaleItemImages().stream()
                .map(img -> {
                    ImageDto imageDto = new ImageDto();
                    imageDto.setFileName(img.getFileName());
                    imageDto.setImageViewOrder(img.getImageViewOrder());
                    return imageDto;
                })
                .toList()
                : List.of();

        dto.setSaleItemImages(images);

        return dto;
    }

    private List<ImageDto> getImagesDto(Integer saleItemId) {
        return saleItemImageRepository.findImagesBySaleItemIdOrdered(saleItemId)
                .stream()
                .map(img -> new ImageDto(img.getFileName(), img.getImageViewOrder()))
                .collect(Collectors.toList());
    }

    // -------------------- REORDER IMAGES --------------------
    private void reorderImages(Integer saleItemId) {
        List<SaleItemImage> images = saleItemImageRepository
                .findImagesBySaleItemIdOrdered(saleItemId);
        int order = 1;
        for (SaleItemImage img : images) {
            img.setImageViewOrder(order++);
            img.setUpdatedOn(Instant.now());
        }
        saleItemImageRepository.saveAll(images);
    }

}