package com.chocolateshop.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chocolateshop.dto.request.AddressRequest;
import com.chocolateshop.dto.request.ForgotPasswordRequest;
import com.chocolateshop.dto.request.LoginRequest;
import com.chocolateshop.dto.request.RegisterRequest;
import com.chocolateshop.dto.request.ResetPasswordRequest;
import com.chocolateshop.dto.response.AuthResponse;
import com.chocolateshop.dto.response.UserResponse;
import com.chocolateshop.entity.Address;
import com.chocolateshop.entity.Role;
import com.chocolateshop.entity.ShippingZone;
import com.chocolateshop.entity.User;
import com.chocolateshop.enums.RoleName;
import com.chocolateshop.exception.AppException;
import com.chocolateshop.repository.AddressRepository;
import com.chocolateshop.repository.RoleRepository;
import com.chocolateshop.repository.ShippingZoneRepository;
import com.chocolateshop.repository.UserRepository;
import com.chocolateshop.security.JwtTokenProvider;
import com.chocolateshop.service.AuthService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AddressRepository addressRepository;
    private final ShippingZoneRepository shippingZoneRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Đăng ký bằng: họ tên, sđt, email, mật khẩu (không có username)
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException("Email đã được sử dụng");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException("Tên đăng nhập đã được sử dụng");
        }

        Role customerRole = roleRepository.findByRoleName(RoleName.CUSTOMER)
                .orElseThrow(() -> new AppException("Không tìm thấy vai trò CUSTOMER"));

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(customerRole)
                .isActive(true)
                .build();
        userRepository.save(user);

        // Lưu địa chỉ đầu tiên nếu có
        if (request.getInitialAddress() != null) {
            AddressRequest addrReq = request.getInitialAddress();
            ShippingZone zone = shippingZoneRepository.findById(addrReq.getShippingZoneId())
                    .orElseThrow(() -> new AppException("Khu vực giao hàng không hợp lệ"));
            Address address = Address.builder()
                    .user(user)
                    .shippingZone(zone)
                    .addressDetail(addrReq.getAddressDetail())
                    .isDefault(true)
                    .build();
            addressRepository.save(address);
        }

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().getRoleName().name());
        return buildAuthResponse(token, user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        // Đăng nhập bằng email + mật khẩu
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new AppException("Email hoặc mật khẩu không đúng", HttpStatus.UNAUTHORIZED);
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException("Không tìm thấy tài khoản", HttpStatus.UNAUTHORIZED));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new AppException("Tài khoản đã bị khóa", HttpStatus.FORBIDDEN);
        }

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().getRoleName().name());
        return buildAuthResponse(token, user);
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        // Kiểm tra email có tồn tại trong hệ thống không
        boolean exists = userRepository.existsByEmail(request.getEmail());
        if (!exists) {
            throw new AppException("Email không tồn tại trong hệ thống");
        }
        // Email hợp lệ -> FE cho phép chuyển sang màn hình đặt mật khẩu mới
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException("Email không tồn tại"));
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private AuthResponse buildAuthResponse(String token, User user) {
        UserResponse userResp = UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .email(user.getEmail())
                .roleName(user.getRole().getRoleName().name())
                .isActive(user.getIsActive())
                .build();
        return AuthResponse.builder().token(token).tokenType("Bearer").user(userResp).build();
    }
}