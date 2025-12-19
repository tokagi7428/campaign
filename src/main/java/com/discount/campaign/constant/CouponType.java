package com.discount.campaign.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CouponType {
    FIXED_AMOUNT("FIXED_AMOUNT"),
    PERCENTAGE("PERCENTAGE"),
    POINTS("POINTS"),
    SPECIAL("SPECIAL");

    private final String value;

    CouponType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static CouponType fromValue(String value) {
        for (CouponType c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        throw new IllegalArgumentException(
                "Invalid couponType. Allowed values: FIXED_AMOUNT, PERCENTAGE, POINTS,SPECIAL"
        );
    }
}
