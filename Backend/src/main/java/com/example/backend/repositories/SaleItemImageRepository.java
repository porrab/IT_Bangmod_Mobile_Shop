package com.example.backend.repositories;

import com.example.backend.entities.SaleItemImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SaleItemImageRepository extends JpaRepository<SaleItemImage, Integer> {

    // REMOVED the problematic findBySaleItemId method completely

    // Safe method for getting images without ordering (if needed)
    @Query("SELECT s FROM SaleItemImage s WHERE s.saleItem.id = :saleItemId")
    List<SaleItemImage> findBySaleItem_Id(@Param("saleItemId") Integer saleItemId);

    @Query("SELECT COALESCE(MAX(s.imageViewOrder), 0) FROM SaleItemImage s WHERE s.saleItem.id = :saleItemId")
    Optional<Integer> findMaxOrderBySaleItemId(@Param("saleItemId") Integer saleItemId);

    @Query("SELECT s FROM SaleItemImage s WHERE s.saleItem.id = :saleItemId ORDER BY s.imageViewOrder ASC")
    List<SaleItemImage> findImagesBySaleItemIdOrdered(@Param("saleItemId") Integer saleItemId);

    @Query("SELECT s FROM SaleItemImage s WHERE s.saleItem.id = :saleItemId AND s.fileName = :fileName")
    Optional<SaleItemImage> findBySaleItemIdAndFileName(@Param("saleItemId") Integer saleItemId, @Param("fileName") String fileName);

    // Count method for checking current image count
    @Query("SELECT COUNT(s) FROM SaleItemImage s WHERE s.saleItem.id = :saleItemId")
    int countBySaleItemId(@Param("saleItemId") Integer saleItemId);

    List<SaleItemImage> findBySaleItemIdIn(List<Integer> saleItemIds);
}