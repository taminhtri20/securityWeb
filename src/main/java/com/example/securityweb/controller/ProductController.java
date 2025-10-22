package com.example.securityweb.controller;

import com.example.securityweb.entity.Products;
import com.example.securityweb.entity.UserPrincipal;
import com.example.securityweb.form.*;
import com.example.securityweb.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.awt.print.PageFormat;
import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/search")
    public ResponseEntity<PageData<ProductForm>> search(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                        @RequestParam(value = "title", required = false) String title,
                                                        @RequestParam(value = "description", required = false) String description,
                                                        @RequestParam(value = "pageNo", required = false) String pageNo,
                                                        @RequestParam(value = "pageSize", required = false) String pageSize) {
        ProductSearchForm productForm = ProductSearchForm.builder()
                .title(title)
                .description(description)
                .pageNo(pageNo)
                .pageSize(pageSize)
                .build();
        return ResponseEntity.ok(productService.search(userPrincipal, productForm));
    }

    @PostMapping("/add")
    public ResponseEntity<ProductFormResponse> add(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                   @RequestBody ProductForm productForm) {
        return ResponseEntity.ok(productService.add(userPrincipal, productForm));
    }

    @PutMapping("/update")
    public ResponseEntity<ProductFormResponse> update(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                   @RequestBody ProductForm productForm) throws AccessDeniedException {
        return ResponseEntity.ok(productService.update(userPrincipal, productForm));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ProductFormResponse> delete(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                      @PathVariable Long id) throws AccessDeniedException {
        return ResponseEntity.ok(productService.delete(userPrincipal, id));
    }
}
