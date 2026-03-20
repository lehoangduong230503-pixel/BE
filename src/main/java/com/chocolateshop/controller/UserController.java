package com.chocolateshop.controller;

import com.chocolateshop.dto.request.*;
import com.chocolateshop.dto.response.*;
import com.chocolateshop.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile() {
        return ResponseEntity.ok(ApiResponse.success(userService.getCurrentUserProfile()));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(@RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", userService.updateProfile(request)));
    }

    @GetMapping("/me/addresses")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAddresses() {
        return ResponseEntity.ok(ApiResponse.success(userService.getMyAddresses()));
    }

    @PostMapping("/me/addresses")
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(@Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Thêm địa chỉ thành công", userService.addAddress(request)));
    }

    @PutMapping("/me/addresses/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(@PathVariable Integer id, @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật địa chỉ thành công", userService.updateAddress(id, request)));
    }

    @DeleteMapping("/me/addresses/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable Integer id) {
        userService.deleteAddress(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa địa chỉ thành công", null));
    }

    @PatchMapping("/me/addresses/{id}/default")
    public ResponseEntity<ApiResponse<Void>> setDefault(@PathVariable Integer id) {
        userService.setDefaultAddress(id);
        return ResponseEntity.ok(ApiResponse.success("Đặt địa chỉ mặc định thành công", null));
    }

    // Admin only
    @PostMapping("/admin/users/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> createStaff(@Valid @RequestBody CreateStaffRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Tạo tài khoản nhân viên thành công", userService.createStaff(request)));
    }

    @GetMapping("/admin/users/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllStaff() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllStaff()));
    }

    @PatchMapping("/admin/users/{id}/toggle-active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> toggleActive(@PathVariable Integer id) {
        userService.toggleUserActive(id);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái tài khoản thành công", null));
    }
}
