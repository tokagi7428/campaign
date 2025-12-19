package com.discount.campaign.service.impl;

import com.discount.campaign.constant.CampaignCategory;
import com.discount.campaign.constant.CouponType;
import com.discount.campaign.model.dto.CampaignItem;
import com.discount.campaign.model.dto.CartItem;
import com.discount.campaign.service.DiscountCampaignService;
import com.discount.campaign.utils.CalculateUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class CouponDiscountService implements DiscountCampaignService {

    private static final int priority = 1;

    @Override
    public int getPriority(){
        return priority;
    }

    @Override
    public boolean checkSupport(CampaignItem campaignItem) {
        return CampaignCategory.COUPON_CATEGORY.getValue().equalsIgnoreCase(campaignItem.getCampaignCategory().getValue());
    }

    @Override
    public String getCampaignCategory() {
        return CampaignCategory.COUPON_CATEGORY.getValue();
    }

    @Override
    public void validateRequest(CartItem cartItem, CampaignItem campaignItem, Map<String, Map<String, Object>> errors) {
        Map<String,Object> error = new HashMap<>();
        if(campaignItem.getCouponType().equals(CouponType.PERCENTAGE) && campaignItem.getPercentage() == 0){
            error.put("percentage","Percentage must not be empty");
        }
        if(campaignItem.getCouponType().equals(CouponType.FIXED_AMOUNT)){
            if(campaignItem.getAmount() == 0){
                error.put("amount","Amount must not be empty");
            }
            if(campaignItem.getAmount() > cartItem.getTotal()){
                error.put("amount","Discount must not exceed the total amount");
            }
        }
        if(!error.isEmpty()) errors.put(campaignItem.getCampaignCategory().getValue().toLowerCase(), error);
    }

    @Override
    public double calculate(double total, CartItem cartItem, CampaignItem campaignItem) {
        if(campaignItem.getCouponType().getValue().equals(CouponType.FIXED_AMOUNT.getValue())){
            total = total - campaignItem.getAmount();
        }else if(campaignItem.getCouponType().getValue().equals(CouponType.PERCENTAGE.getValue())){
            total = CalculateUtils.calculatePercentage(total, campaignItem.getPercentage());
        }
        return total;
    }

}
