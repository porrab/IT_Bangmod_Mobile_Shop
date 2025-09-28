package com.example.backend.repositories;

import com.example.backend.entities.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

  @Repository
  public interface BrandRepository extends JpaRepository<Brand, Integer> {
    Optional<Brand> findByIdAndDeletedFalse(Integer id);
    List<Brand> findAllByOrderByCreatedOnAscIdAsc();
    boolean existsByNameIgnoreCase(String name);
    List<Brand> findAllByOrderByNameAsc();
    Optional<Brand> findByName(String name);

  }