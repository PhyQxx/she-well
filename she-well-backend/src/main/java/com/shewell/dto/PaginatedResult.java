package com.shewell.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class PaginatedResult<T> {
    private List<T> records;
    private long total;
    private int page;
    private int size;
}
