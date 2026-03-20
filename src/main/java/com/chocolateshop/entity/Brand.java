package com.chocolateshop.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Brands")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Brand {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "brand_name", unique = true, nullable = false, length = 100)
    private String brandName;
}
