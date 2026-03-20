package com.chocolateshop.enums;

public enum PaymentMethod {
    COD("Thanh toán khi nhận hàng"),
    CHUYEN_KHOAN("Chuyển khoản");

    private final String displayName;
    PaymentMethod(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
