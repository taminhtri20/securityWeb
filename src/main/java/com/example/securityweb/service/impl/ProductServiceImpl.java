package com.example.securityweb.service.impl;

import com.example.securityweb.entity.Products;
import com.example.securityweb.entity.UserPrincipal;
import com.example.securityweb.entity.Users;
import com.example.securityweb.exception.ForbiddenOperationException;
import com.example.securityweb.exception.ResourceNotFoundException;
import com.example.securityweb.form.*;
import com.example.securityweb.repository.ProductRepository;
import com.example.securityweb.service.AuditLogService;
import com.example.securityweb.service.ProductService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.query.internal.QueryHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;

import java.nio.file.AccessDeniedException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    private final AuditLogService auditLogService;

    @Override
    public PageData<ProductForm> search(UserPrincipal userPrincipal, ProductSearchForm productForm) {
        int pageNo = productForm.getPageNo() != null ? Integer.parseInt(productForm.getPageNo()) : 0;
        int pageSize = productForm.getPageSize() != null ? Integer.parseInt(productForm.getPageSize()) : 10;

        Pageable pageable = PageRequest.of(pageNo, pageSize);

        String title = productForm.getTitle() != null ? productForm.getTitle() : "";
        String description = productForm.getDescription() != null ? productForm.getDescription() : "";

        Page<Products> page = productRepository.findAllByTitleContainingIgnoreCaseAndDescriptionContainingIgnoreCase(
                title,
                description,
                pageable
        );

        List<ProductForm> items = page.getContent().stream().map(entity -> {
            ProductForm dto = new ProductForm();
            BeanUtils.copyProperties(entity, dto);
            return dto;
        }).toList();

        return new PageData<>(
                items,
                page.getTotalElements(),
                page.getTotalPages(),
                pageNo,
                pageSize
        );
    }

    @Override
    @Transactional
    public ProductFormResponse add(UserPrincipal userPrincipal, ProductForm productForm) {
        Products products = new Products();
        BeanUtils.copyProperties(productForm, products);
        products.setCreatedAt(new Date());
        products.setOwnerId(userPrincipal.getUser().getId());
        productRepository.saveAndFlush(products);

        ProductFormResponse dto = new ProductFormResponse();
        BeanUtils.copyProperties(products, dto);
        auditLogService.log(
                userPrincipal,
                "CREATE",
                "Product",
                String.valueOf(dto.getId()),
                "Create product " + dto.getTitle(),
                null
        );

        return dto;
    }

    @Override
    public ProductFormResponse update(UserPrincipal userPrincipal, ProductForm productForm) throws AccessDeniedException {
        Products products = productRepository.findById(productForm.getId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!isAdmin(userPrincipal) && !Objects.equals(products.getOwnerId(), userPrincipal.getUser().getId())) {
            throw new ForbiddenOperationException(
                    new MessageForm(MessageCode.E0050, "You cannot modify other user's product")
            );
        }

        BeanUtils.copyProperties(productForm, products, "id", "createdAt", "ownerId");
        products.setUpdatedAt(new Date());
        productRepository.saveAndFlush(products);

        ProductFormResponse dto = new ProductFormResponse();
        BeanUtils.copyProperties(products, dto);
        auditLogService.log(
                userPrincipal,
                "UPDATE",
                "Product",
                String.valueOf(dto.getId()),
                "Update product " + dto.getTitle(),
                null
        );
        return dto;
    }

    @Override
    public ProductFormResponse delete(UserPrincipal userPrincipal, Long id) throws AccessDeniedException {
        Products products = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        productRepository.delete(products);

        ProductFormResponse form = new ProductFormResponse();
        BeanUtils.copyProperties(products, form);
        return form;
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
