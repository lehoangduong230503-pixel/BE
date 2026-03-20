package com.chocolateshop.enums;

public enum RefundStatus {
    CHO_XU_LY("Chờ xử lý"),
    DANG_XU_LY("Đang xử lý"),
    DA_HOAN_TIEN("Đã hoàn tiền");

    private final String displayName;
    RefundStatus(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
