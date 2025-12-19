package com.discount.campaign.service.impl;

import com.discount.campaign.constant.CampaignCategory;
import com.discount.campaign.constant.CouponType;
import com.discount.campaign.model.dto.CampaignItem;
import com.discount.campaign.model.dto.CartItem;
import com.discount.campaign.service.DiscountCampaignService;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.Map;

@Service
public class OnTopDiscountService implements DiscountCampaignService {
    private static final int priority = 2;

    @Override
    public int getPriority(){
        return priority;
    }

    @Override
    public boolean checkSupport(CampaignItem campaignItem) {
        return CampaignCategory.ON_TOP_CATEGORY.getValue().equalsIgnoreCase(campaignItem.getCampaignCategory().getValue());
    }
    @Override
    public String getCampaignCategory() {
        return CampaignCategory.ON_TOP_CATEGORY.getValue();
    }

    @Override
    public void validateRequest(CartItem cartItem, CampaignItem campaignItem, Map<String,Map<String,Object>> errors) {
        Map<String,Object> error = new HashMap<>();
        if(campaignItem.getCouponType().getValue().equals(CouponType.PERCENTAGE.getValue())){
            if(campaignItem.getPercentage() == 0){
                error.put("percentage","Percentage must not be 0");
            }
            if(ObjectUtils.isEmpty(campaignItem.getCategory())){
                error.put("productCategory","productCategory must not be empty");
            }
        }else if(campaignItem.getCouponType().getValue().equals(CouponType.POINTS.getValue())){
            if(campaignItem.getPoint() == 0){
                error.put("point","Point must not be 0");
            }
            if(campaignItem.getPoint() > cartItem.getTotal()){
                error.put("point","Point value must not exceed the total amount");
            }
        }

        if(!error.isEmpty()) errors.put(campaignItem.getCampaignCategory().getValue().toLowerCase(), error);
    }

    @Override
    public double calculate(double currentTotal, CartItem cartItem, CampaignItem campaignItem) {
        if(campaignItem.getCouponType().getValue().equals(CouponType.POINTS.getValue())){
            currentTotal = currentTotal - campaignItem.getPoint();
        }else if(campaignItem.getCouponType().getValue().equals(CouponType.PERCENTAGE.getValue())){
            double categorySubtotal = cartItem.getSubtotalByCategory(campaignItem.getCategory().getValue());
            double discount = categorySubtotal * campaignItem.getPercentage() / 100.0;

            currentTotal = Math.max(0, currentTotal - discount);
        }
        return currentTotal;
    }

}
