package com.example.securityweb.form;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
@Getter
@Setter
@NoArgsConstructor
public class ProductFormResponse extends BaseFormDTO {

    private String title;

    private Long ownerId;

    private String description;
}
