package com.example.backend.dtos;

import com.example.backend.entities.SaleItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaginatedSaleItemResponse {
    private List<SaleItemImageDto> content;
    private boolean last;
    private boolean first;
    private int totalPages;
    private long totalElements;
    private int size;
    private String sort;
    private int page;

    public <E> PaginatedSaleItemResponse(List<E> es, Page<SaleItem> resultPage) {
    }
}
