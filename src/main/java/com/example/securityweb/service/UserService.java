package com.example.securityweb.service;

import com.example.securityweb.entity.Users;
import com.example.securityweb.form.PageData;
import com.example.securityweb.form.UserRegisterForm;
import com.example.securityweb.form.UserSearchForm;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    PageData<Users> search(UserSearchForm userSearchForm);
    UserRegisterForm register(UserRegisterForm userRegisterForm);

    UserRegisterForm update(UserRegisterForm userRegisterForm);

    UserRegisterForm delete(Long id);
}
