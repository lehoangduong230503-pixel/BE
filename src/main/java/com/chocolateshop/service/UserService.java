package com.chocolateshop.service;

import com.chocolateshop.dto.request.*;
import com.chocolateshop.dto.response.*;
import java.util.List;

public interface UserService {
    UserResponse getCurrentUserProfile();
    UserResponse updateProfile(UpdateUserRequest request);
    List<AddressResponse> getMyAddresses();
    AddressResponse addAddress(AddressRequest request);
    AddressResponse updateAddress(Integer addressId, AddressRequest request);
    void deleteAddress(Integer addressId);
    void setDefaultAddress(Integer addressId);

    // Admin only
    UserResponse createStaff(CreateStaffRequest request);
    List<UserResponse> getAllStaff();
    void toggleUserActive(Integer userId);
}
