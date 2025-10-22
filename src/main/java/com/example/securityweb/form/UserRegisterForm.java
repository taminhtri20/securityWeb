package com.example.securityweb.form;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserRegisterForm extends BaseFormDTO {
    String email;

    String fullName;

    String password;
}
