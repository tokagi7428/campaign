package com.discount.campaign.service.impl;

import com.discount.campaign.constant.CampaignCategory;
import com.discount.campaign.constant.CouponType;
import com.discount.campaign.model.dto.CampaignItem;
import com.discount.campaign.model.dto.CartItem;
import com.discount.campaign.service.DiscountCampaignService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SeasonalDiscountService implements DiscountCampaignService {
    private static final int priority = 3;

    @Override
    public int getPriority(){
        return priority;
    }

    @Override
    public boolean checkSupport(CampaignItem campaignItem) {
        return CampaignCategory.SEASONAL_CATEGORY.getValue().equalsIgnoreCase(campaignItem.getCampaignCategory().getValue());
    }
    @Override
    public String getCampaignCategory() {
        return CampaignCategory.SEASONAL_CATEGORY.getValue();
    }

    @Override
    public void validateRequest(CartItem cartItem,CampaignItem campaignItem, Map<String, Map<String, Object>> errors) {
        Map<String,Object> error = new HashMap<>();
        if(campaignItem.getCouponType().getValue().equals(CouponType.SPECIAL.getValue())){
            if(campaignItem.getEveryX() == 0){
                error.put("everyX","EveryX must not be 0");
            }
            if(campaignItem.getDiscountY() == 0){
                error.put("discountY","DiscountY must not be 0");
            }
            if(campaignItem.getDiscountY() > cartItem.getTotal()){
                error.put("discountY","Discount value must not exceed the total amount");
            }
        }

        if(!error.isEmpty()) errors.put(campaignItem.getCampaignCategory().getValue().toLowerCase(), error);
    }

    @Override
    public double calculate(double currentTotal, CartItem cartItem, CampaignItem campaignItem) {
        if(campaignItem.getCouponType().getValue().equals(CouponType.SPECIAL.getValue())){
            int times = (int) (currentTotal / campaignItem.getEveryX());
            currentTotal = currentTotal - (times * campaignItem.getDiscountY());
        }

        return currentTotal;
    }

}
