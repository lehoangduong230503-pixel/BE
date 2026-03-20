package com.chocolateshop.enums;

public enum PaymentStatus {
    CHO_XU_LY("Chờ xử lý"),
    CHO_XAC_NHAN("Chờ xác nhận"),
    DA_THANH_TOAN("Đã thanh toán"),
    DA_HOAN_TIEN("Đã hoàn tiền");

    private final String displayName;
    PaymentStatus(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}