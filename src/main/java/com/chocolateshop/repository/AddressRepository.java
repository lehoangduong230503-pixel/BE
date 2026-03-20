package com.chocolateshop.repository;

import com.chocolateshop.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Integer> {
    List<Address> findByUserId(Integer userId);
    List<Address> findByUserIdAndIsDefaultTrue(Integer userId);
}
