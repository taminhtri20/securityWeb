package com.example.securityweb.service.impl;

import com.example.securityweb.entity.Products;
import com.example.securityweb.entity.Role;
import com.example.securityweb.entity.Users;
import com.example.securityweb.exception.ResourceNotFoundException;
import com.example.securityweb.form.PageData;
import com.example.securityweb.form.ProductForm;
import com.example.securityweb.form.UserRegisterForm;
import com.example.securityweb.form.UserSearchForm;
import com.example.securityweb.repository.RoleRepository;
import com.example.securityweb.repository.UserRepository;
import com.example.securityweb.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    public PageData<Users> search(UserSearchForm userSearchForm) {
        int pageNo = userSearchForm.getPageNo() != null ? Integer.parseInt(userSearchForm.getPageNo()) : 0;
        int pageSize = userSearchForm.getPageSize() != null ? Integer.parseInt(userSearchForm.getPageSize()) : 10;

        Pageable pageable = PageRequest.of(pageNo, pageSize);

        String email = userSearchForm.getEmail() != null ? userSearchForm.getEmail() : "";
        String username = userSearchForm.getFullName() != null ? userSearchForm.getFullName() : "";

        Page<Users> page = userRepository.findAllByEmailContainingIgnoreCaseAndFullNameContainingIgnoreCaseOrderByUpdatedAtDesc(
                email,
                username,
                pageable
        );

        List<Users> items = page.getContent().stream().map(entity -> {
            Users dto = new Users();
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
    public UserRegisterForm register(UserRegisterForm userRegisterForm) {
        Users users = new Users();
        BeanUtils.copyProperties(userRegisterForm, users);

        users.setPassword(passwordEncoder.encode(userRegisterForm.getPassword()));
        users.setCreatedAt(new Date());

        Role defaultRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Default role ROLE_USER not found"));

        users.setRoles(Set.of(defaultRole));

        userRepository.saveAndFlush(users);

        UserRegisterForm dto = new UserRegisterForm();
        BeanUtils.copyProperties(users, dto);
        return dto;
    }

    @Override
    @Transactional
    public UserRegisterForm update(UserRegisterForm userRegisterForm) {
        Users users = userRepository.findById(userRegisterForm.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        BeanUtils.copyProperties(userRegisterForm, users, "id", "password", "createdAt");
        users.setUpdatedAt(new Date());
        userRepository.save(users);

        UserRegisterForm dto = new UserRegisterForm();
        BeanUtils.copyProperties(users, dto);
        return dto;
    }

    @Override
    @Transactional
    public UserRegisterForm delete(Long id) {
        Users user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        userRepository.delete(user);

        UserRegisterForm form = new UserRegisterForm();
        BeanUtils.copyProperties(user, form);
        return form;
    }
}
