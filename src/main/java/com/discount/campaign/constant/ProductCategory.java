package com.discount.campaign.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ProductCategory {
    CLOTHING("CLOTHING"),
    ACCESSORIES("ACCESSORIES"),
    ELECTRONICS("ELECTRONICS");

    private final String value;

    ProductCategory(String value) {this.value = value;}

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ProductCategory fromValue(String value) {
        for (ProductCategory c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }
        throw new IllegalArgumentException(
                "Invalid couponType. Allowed values: FIXED_AMOUNT, PERCENTAGE, POINTS,SPECIAL"
        );
    }
}
