package com.example.backend.services;

import com.example.backend.dtos.ImageDto;
import com.example.backend.entities.SaleItem;
import com.example.backend.entities.SaleItemImage;
import com.example.backend.repositories.SaleItemImageRepository;
import com.example.backend.repositories.SaleItemRepository;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Getter
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDirectory;

    private final SaleItemRepository saleItemRepository;
    private final SaleItemImageRepository saleItemImageRepository;

    private static final int MAX_IMAGES = 4;
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024; // 2MB

    public FileStorageService(
            SaleItemRepository saleItemRepository,
            SaleItemImageRepository saleItemImageRepository
    ) {
        this.saleItemRepository = saleItemRepository;
        this.saleItemImageRepository = saleItemImageRepository;
    }

    /** Store a single file on disk and return unique filename */
    public String storeFile(MultipartFile file) {
        if (file.isEmpty()) throw new IllegalArgumentException("File is empty");

        try {
            Path uploadPath = Paths.get(uploadDirectory);
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

            String originalFilename = Objects.requireNonNull(file.getOriginalFilename());
            String baseName = originalFilename;
            String extension = "";

            int dotIndex = originalFilename.lastIndexOf(".");
            if (dotIndex >= 0) {
                baseName = originalFilename.substring(0, dotIndex);
                extension = originalFilename.substring(dotIndex);
            }

            String uniqueFilename = baseName + extension;
            Path filePath = uploadPath.resolve(uniqueFilename);
            int counter = 1;
            while (Files.exists(filePath)) {
                uniqueFilename = baseName + "_" + counter + extension;
                filePath = uploadPath.resolve(uniqueFilename);
                counter++;
            }

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            return uniqueFilename;

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + file.getOriginalFilename(), e);
        }
    }

    /** Delete single file from disk */
    public void deleteFile(String fileName) {
        try {
            Path filePath = Paths.get(uploadDirectory, fileName);
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {
        }
    }

    /** Add multiple files to a sale item and return list of ImageDto */
    @Transactional
    public List<ImageDto> addFilesToSaleItem(SaleItem saleItem, List<MultipartFile> filesToAdd) {
        if (filesToAdd == null || filesToAdd.isEmpty()) return Collections.emptyList();

        // FIXED: Use the ordered method instead of findBySaleItemId
        int currentCount = saleItemImageRepository.findImagesBySaleItemIdOrdered(saleItem.getId()).size();
        int addCount = (int) filesToAdd.stream().filter(f -> !f.isEmpty()).count();
        if (currentCount + addCount > MAX_IMAGES)
            throw new IllegalArgumentException(String.format("Maximum %d pictures allowed. Current: %d, Adding: %d",
                    MAX_IMAGES, currentCount, addCount));

        int maxOrder = saleItemImageRepository.findMaxOrderBySaleItemId(saleItem.getId()).orElse(0);
        List<ImageDto> addedImages = new ArrayList<>();

        for (MultipartFile file : filesToAdd) {
            if (file.isEmpty()) continue;
            if (file.getSize() > MAX_FILE_SIZE)
                throw new IllegalArgumentException("File '" + file.getOriginalFilename() + "' exceeds 2MB");

            String uniqueFilename = storeFile(file);

            SaleItemImage image = new SaleItemImage();
            image.setSaleItem(saleItem);
            image.setFileName(uniqueFilename);
            image.setImageViewOrder(++maxOrder);
            image.setCreatedOn(Instant.now());
            image.setUpdatedOn(Instant.now());

            saleItemImageRepository.save(image);
            addedImages.add(new ImageDto(uniqueFilename, image.getImageViewOrder()));
        }

        return addedImages;
    }

    /** Delete files from a sale item and disk, then reorder remaining */
    @Transactional
    public List<String> deleteFilesFromSaleItem(SaleItem saleItem, List<String> fileNamesToDelete) {
        if (fileNamesToDelete == null || fileNamesToDelete.isEmpty()) return Collections.emptyList();

        List<String> deletedFiles = new ArrayList<>();
        for (String fileName : fileNamesToDelete) {
            saleItemImageRepository.findBySaleItemIdAndFileName(saleItem.getId(), fileName)
                    .ifPresent(image -> {
                        saleItemImageRepository.delete(image);
                        deleteFile(fileName);
                        deletedFiles.add(fileName);
                    });
        }

        // Reorder remaining images
        List<SaleItemImage> remainingImages = saleItemImageRepository
                .findImagesBySaleItemIdOrdered(saleItem.getId());
        int order = 1;
        for (SaleItemImage img : remainingImages) {
            img.setImageViewOrder(order++);
            img.setUpdatedOn(Instant.now());
            saleItemImageRepository.save(img);
        }

        return deletedFiles;
    }

    /** Get all images for a sale item as List<ImageDto> */
    public List<ImageDto> getImagesForSaleItem(Integer saleItemId) {
        return saleItemImageRepository.findImagesBySaleItemIdOrdered(saleItemId)
                .stream()
                .map(img -> new ImageDto(img.getFileName(), img.getImageViewOrder()))
                .collect(Collectors.toList());
    }

    /** Update images: add, delete, reorder */
    @Transactional
    public List<ImageDto> updateImages(SaleItem saleItem,
                                       List<MultipartFile> filesToAdd,
                                       List<String> filesToDelete,
                                       List<ImageDto> newOrder) {

        if (filesToDelete != null && !filesToDelete.isEmpty())
            deleteFilesFromSaleItem(saleItem, filesToDelete);

        if (filesToAdd != null && !filesToAdd.isEmpty())
            addFilesToSaleItem(saleItem, filesToAdd);

        if (newOrder != null && !newOrder.isEmpty()) {
            Map<String, Integer> orderMap = new HashMap<>();
            for (ImageDto dto : newOrder) orderMap.put(dto.getFileName(), dto.getImageViewOrder());

            List<SaleItemImage> images = saleItemImageRepository
                    .findImagesBySaleItemIdOrdered(saleItem.getId());

            for (SaleItemImage img : images) {
                if (orderMap.containsKey(img.getFileName())) {
                    img.setImageViewOrder(orderMap.get(img.getFileName()));
                    img.setUpdatedOn(Instant.now());
                    saleItemImageRepository.save(img);
                }
            }
        }

        return getImagesForSaleItem(saleItem.getId());
    }
}