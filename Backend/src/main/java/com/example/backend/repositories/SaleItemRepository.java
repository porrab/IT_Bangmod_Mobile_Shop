package com.example.backend.repositories;

import com.example.backend.entities.Brand;
import com.example.backend.entities.SaleItem;
import com.example.backend.entities.SaleItemImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Integer>, JpaSpecificationExecutor<SaleItem> {


    List<SaleItem> findByBrandAndDeletedFalse(Brand brand);
    int countByBrandId(Integer brandId);

    @Query("SELECT s FROM SaleItem s WHERE " +
            "(:brands IS NULL OR s.brand.name IN :brands) AND " +
            "(:minPrice IS NULL OR s.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR s.price <= :maxPrice) AND " +
            "(" +
            "(:storageGbList IS NULL OR " +
            "  s.storageGb IN :storageGbList OR " +
            "  (s.storageGb IS NULL AND -1 IN :storageGbList))) AND" +
            "(:searchText IS NULL OR " +
            "s.description LIKE CONCAT('%', :searchText, '%') OR " +
            "s.model LIKE CONCAT('%', :searchText, '%') OR " +
            "s.color LIKE CONCAT('%', :searchText, '%'))")
    Page<SaleItem> findByAllFiltersAndSearch(
            @Param("brands") List<String> brands,
            @Param("minPrice") Integer minPrice,
            @Param("maxPrice") Integer maxPrice,
            @Param("storageGbList") List<Integer> storageGbList,
            @Param("searchText") String searchText,
            Pageable pageable);

    @Query("SELECT COUNT(s) > 0 FROM SaleItem s WHERE s.storageGb IS NULL")
    boolean existsWithNullStorageGb();


  }




