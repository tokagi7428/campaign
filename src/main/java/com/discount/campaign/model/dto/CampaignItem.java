package com.discount.campaign.model.dto;

import com.discount.campaign.constant.CampaignCategory;
import com.discount.campaign.constant.CouponType;
import com.discount.campaign.constant.ProductCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CampaignItem {

    @NotNull(message = "campaignCategory must not be null")
    private CampaignCategory campaignCategory;

    @NotNull(message = "couponType must not be null")
    private CouponType couponType;

    @Min(value = 0,message = "Amount must be >= 0")
    private int amount;

    @Min(value = 0,message = "percentage must be >= 0")
    @Max(value = 100, message = "percentage must be <= 100")
    private int percentage;

    @Min(value = 0,message = "Point must be >= 0")
    private int point;

    @Min(value = 0,message = "EveryX must be > 0")
    private int everyX;

    @Min(value = 0,message = "DiscountY must be >= 0")
    private int discountY;

    private ProductCategory category;;
}
