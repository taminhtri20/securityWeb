package com.example.securityweb.service;

import com.example.securityweb.entity.Products;
import com.example.securityweb.entity.UserPrincipal;
import com.example.securityweb.form.PageData;
import com.example.securityweb.form.ProductForm;
import com.example.securityweb.form.ProductFormResponse;
import com.example.securityweb.form.ProductSearchForm;
import org.springframework.data.domain.Page;

import java.nio.file.AccessDeniedException;

public interface ProductService {
    PageData<ProductForm> search(UserPrincipal userPrincipal, ProductSearchForm productForm);
    ProductFormResponse add(UserPrincipal userPrincipal, ProductForm productForm);

    ProductFormResponse update(UserPrincipal userPrincipal, ProductForm productForm) throws AccessDeniedException;

    ProductFormResponse delete(UserPrincipal userPrincipal, Long id) throws AccessDeniedException;
}
