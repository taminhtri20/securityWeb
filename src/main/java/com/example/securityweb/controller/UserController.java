package com.example.securityweb.controller;

import com.example.securityweb.entity.UserPrincipal;
import com.example.securityweb.entity.Users;
import com.example.securityweb.form.PageData;
import com.example.securityweb.form.UserRegisterForm;
import com.example.securityweb.form.UserSearchForm;
import com.example.securityweb.repository.UserRepository;
import com.example.securityweb.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    private final UserRepository userRepository;

    @GetMapping("/search")
    public ResponseEntity<PageData<Users>> search(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                  @RequestParam(value = "email", required = false) String email,
                                                  @RequestParam(value = "fullName", required = false) String fullName,
                                                  @RequestParam(value = "pageNo", required = false) String pageNo,
                                                  @RequestParam(value = "pageSize", required = false) String pageSize) {
        UserSearchForm userSearchForm = UserSearchForm.builder()
                .email(email)
                .fullName(fullName)
                .pageNo(pageNo)
                .pageSize(pageSize)
                .build();
        return ResponseEntity.ok(userService.search(userSearchForm));
    }

    @PostMapping("/register")
    public ResponseEntity<UserRegisterForm> register(@RequestBody UserRegisterForm userRegisterForm) {
        return ResponseEntity.ok(userService.register(userRegisterForm));
    }

    @PutMapping("/update")
    public ResponseEntity<?> update(@RequestBody UserRegisterForm userRegisterForm) {
        return ResponseEntity.ok(userService.update(userRegisterForm));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Users> findById(@PathVariable Long id) {
        return ResponseEntity.ok(userRepository.findById(id).get());
    }

}
