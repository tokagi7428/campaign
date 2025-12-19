package com.discount.campaign.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CampaignCategory {

    COUPON_CATEGORY("COUPON"),
    ON_TOP_CATEGORY("ON_TOP"),
    SEASONAL_CATEGORY("SEASONAL");

    private final String value;

    CampaignCategory(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static CampaignCategory fromValue(String value) {
        for (CampaignCategory c : values()) {
            if (c.value.equalsIgnoreCase(value)) {
                return c;
            }
        }

        throw new IllegalArgumentException(
                "Invalid campaignCategory. Allowed values: COUPON, ON_TOP, SEASONAL"
        );
    }
}
