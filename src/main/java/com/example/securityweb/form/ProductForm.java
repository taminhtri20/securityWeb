package com.example.securityweb.form;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.Date;

@Data
public class ProductForm extends BaseFormDTO {

    private String title;

    private String description;

    private Long ownerId;
}
