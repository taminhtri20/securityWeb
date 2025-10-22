package com.example.securityweb.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageData<T> {
    private List<T> content;
    private long totalElements;
    private int totalPages;
    private int pageNo;
    private int pageSize;
}
