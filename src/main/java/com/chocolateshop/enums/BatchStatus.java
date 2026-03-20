package com.chocolateshop.enums;

public enum BatchStatus {
    DANG_DUNG("Đang dùng"),
    HET_HAN("Hết hạn"),
    DA_HUY("Đã hủy"),
    HET_HANG("Hết hàng");

    private final String displayName;
    BatchStatus(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
