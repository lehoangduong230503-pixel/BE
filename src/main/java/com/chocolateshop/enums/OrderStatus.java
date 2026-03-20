package com.chocolateshop.enums;

public enum OrderStatus {
    CHO_XU_LY("Chờ xử lý"),
    DANG_DONG_GOI("Đang đóng gói"),
    DANG_GIAO("Đang giao"),
    DA_GIAO("Đã giao"),
    DA_HUY("Đã hủy");

    private final String displayName;
    OrderStatus(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
