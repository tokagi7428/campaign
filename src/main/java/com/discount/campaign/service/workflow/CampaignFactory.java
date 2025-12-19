package com.discount.campaign.service.workflow;

import com.discount.campaign.model.dto.CampaignItem;
import com.discount.campaign.service.DiscountCampaignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class CampaignFactory {

    public List<DiscountCampaignService> services;

    @Autowired
    public CampaignFactory(List<DiscountCampaignService> services){
        this.services = services;
    }

    public DiscountCampaignService getService(CampaignItem req) {

        return this.services.stream()
                .sorted(Comparator.comparingInt(DiscountCampaignService::getPriority))
                .filter(s -> s.checkSupport(req)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Not Found Campaign Type"));
    }
}
