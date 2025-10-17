package com.codegym.model;

public enum Status {
    PENDING("Chờ duyệt"),
    BIDDING("Đang đấu giá"),
    SOLD("Đã bán");

    private final String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
