package com.chocolateshop.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Origins")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Origin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "country_name", unique = true, nullable = false, length = 100)
    private String countryName;
}
