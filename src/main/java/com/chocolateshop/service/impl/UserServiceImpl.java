package com.chocolateshop.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chocolateshop.dto.request.AddressRequest;
import com.chocolateshop.dto.request.CreateStaffRequest;
import com.chocolateshop.dto.request.UpdateUserRequest;
import com.chocolateshop.dto.response.AddressResponse;
import com.chocolateshop.dto.response.UserResponse;
import com.chocolateshop.entity.Address;
import com.chocolateshop.entity.Role;
import com.chocolateshop.entity.ShippingZone;
import com.chocolateshop.entity.User;
import com.chocolateshop.enums.RoleName;
import com.chocolateshop.exception.AppException;
import com.chocolateshop.exception.ResourceNotFoundException;
import com.chocolateshop.repository.AddressRepository;
import com.chocolateshop.repository.RoleRepository;
import com.chocolateshop.repository.ShippingZoneRepository;
import com.chocolateshop.repository.UserRepository;
import com.chocolateshop.service.UserService;
import com.chocolateshop.util.SecurityUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AddressRepository addressRepository;
    private final ShippingZoneRepository shippingZoneRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUtils securityUtils;

    @Override
    public UserResponse getCurrentUserProfile() {
        User user = securityUtils.getCurrentUser();
        return toUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(UpdateUserRequest request) {
        User user = securityUtils.getCurrentUser();
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        userRepository.save(user);
        return toUserResponse(user);
    }

    @Override
    public List<AddressResponse> getMyAddresses() {
        User user = securityUtils.getCurrentUser();
        return addressRepository.findByUserId(user.getId()).stream()
                .map(this::toAddressResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AddressResponse addAddress(AddressRequest request) {
        User user = securityUtils.getCurrentUser();
        ShippingZone zone = shippingZoneRepository.findById(request.getShippingZoneId())
                .orElseThrow(() -> new ResourceNotFoundException("Khu vực giao hàng không hợp lệ"));

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            addressRepository.findByUserIdAndIsDefaultTrue(user.getId())
                    .forEach(a -> { a.setIsDefault(false); addressRepository.save(a); });
        }

        Address address = Address.builder()
                .user(user)
                .shippingZone(zone)
                .addressDetail(request.getAddressDetail())
                .isDefault(request.getIsDefault())
                .build();
        return toAddressResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(Integer addressId, AddressRequest request) {
        User user = securityUtils.getCurrentUser();
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ"));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new AppException("Không có quyền sửa địa chỉ này");
        }
        ShippingZone zone = shippingZoneRepository.findById(request.getShippingZoneId())
                .orElseThrow(() -> new ResourceNotFoundException("Khu vực giao hàng không hợp lệ"));

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            addressRepository.findByUserIdAndIsDefaultTrue(user.getId())
                    .forEach(a -> { a.setIsDefault(false); addressRepository.save(a); });
        }
        address.setShippingZone(zone);
        address.setAddressDetail(request.getAddressDetail());
        address.setIsDefault(request.getIsDefault());
        return toAddressResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public void deleteAddress(Integer addressId) {
        User user = securityUtils.getCurrentUser();
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ"));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new AppException("Không có quyền xóa địa chỉ này");
        }
        addressRepository.delete(address);
    }

    @Override
    @Transactional
    public void setDefaultAddress(Integer addressId) {
        User user = securityUtils.getCurrentUser();
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ"));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new AppException("Không có quyền thay đổi địa chỉ này");
        }
        addressRepository.findByUserIdAndIsDefaultTrue(user.getId())
                .forEach(a -> { a.setIsDefault(false); addressRepository.save(a); });
        address.setIsDefault(true);
        addressRepository.save(address);
    }

    @Override
    @Transactional
    public UserResponse createStaff(CreateStaffRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) throw new AppException("Email đã tồn tại");
        if (userRepository.existsByUsername(request.getUsername())) throw new AppException("Tên đăng nhập đã tồn tại");

        Role staffRole = roleRepository.findByRoleName(RoleName.STAFF)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò STAFF"));

        User staff = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(staffRole)
                .isActive(true)
                .build();
        return toUserResponse(userRepository.save(staff));
    }

    @Override
    public List<UserResponse> getAllStaff() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().getRoleName() == RoleName.STAFF)
                .map(this::toUserResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void toggleUserActive(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
        user.setIsActive(!Boolean.TRUE.equals(user.getIsActive()));
        userRepository.save(user);
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId()).username(user.getUsername()).fullName(user.getFullName())
                .phone(user.getPhone()).email(user.getEmail())
                .roleName(user.getRole().getRoleName().name()).isActive(user.getIsActive())
                .build();
    }

    private AddressResponse toAddressResponse(Address address) {
        return AddressResponse.builder()
                .id(address.getId())
                .shippingZoneId(address.getShippingZone().getId())
                .cityName(address.getShippingZone().getCityName())
                .shippingFee(address.getShippingZone().getFee())
                .addressDetail(address.getAddressDetail())
                .isDefault(address.getIsDefault())
                .build();
    }
}