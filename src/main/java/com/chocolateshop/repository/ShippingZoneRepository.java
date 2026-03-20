package com.chocolateshop.repository;

import com.chocolateshop.entity.ShippingZone;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ShippingZoneRepository extends JpaRepository<ShippingZone, Integer> {
    Optional<ShippingZone> findByCityName(String cityName);
}
