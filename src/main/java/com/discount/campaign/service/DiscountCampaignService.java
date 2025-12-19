package com.discount.campaign.service;

import com.discount.campaign.model.dto.CampaignItem;
import com.discount.campaign.model.dto.CartItem;

import java.util.Map;

public interface DiscountCampaignService {
    public int getPriority();
    public boolean checkSupport(CampaignItem campaignItem);

    public double calculate(double currentTotal, CartItem cartItem, CampaignItem campaignItem);

    public String getCampaignCategory();

    public void validateRequest(CartItem cartItem, CampaignItem campaignItem, Map<String,Map<String,Object>> errors);
}
