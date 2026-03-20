package com.chocolateshop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Shipping_Zones")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ShippingZone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "city_name", unique = true, nullable = false, length = 100)
    private String cityName;

    @Column(name = "fee", nullable = false, precision = 18, scale = 2)
    private BigDecimal fee;

    @Column(name = "distance_group", length = 50)
    private String distanceGroup;
}
