package com.example.securityweb.form;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
@Getter
@Setter
@NoArgsConstructor
public class BaseFormDTO {

    private Long id;

    private String username;

    private Date updatedAt;

    private Date createdAt;
}
