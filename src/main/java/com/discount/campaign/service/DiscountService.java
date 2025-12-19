package com.discount.campaign.service;

import com.discount.campaign.model.dto.CampaignItem;
import com.discount.campaign.model.request.CartRequestDto;
import com.discount.campaign.model.dto.CartItem;
import com.discount.campaign.service.workflow.CampaignFactory;
import jakarta.validation.ValidationException;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DiscountService {

    @Autowired
    private CampaignFactory campaignFactory;

    public double calculate(CartRequestDto requestDto) throws Exception {
        List<DiscountCampaignService> discountCampaignServiceList = new ArrayList<>();
        Map<String,Map<String,Object>> errors = new HashMap<>();

        CartItem cart = new CartItem();
        cart.setProductOrderItemList(requestDto.getProductOrderItems());
        double total = cart.getTotal();

        try{
            for (CampaignItem campaign : requestDto.getCampaigns()) {
                DiscountCampaignService service = campaignFactory.getService(campaign);

                service.validateRequest(cart,campaign,errors);
                discountCampaignServiceList.add(service);
            }

            if(!errors.isEmpty()){
                throw new ValidationException(errors.toString());
            }

            this.validateCampaigns(discountCampaignServiceList);

            for(DiscountCampaignService service : discountCampaignServiceList){
                Optional<CampaignItem> campaignItem = requestDto.getCampaigns().stream()
                        .filter(camp -> camp.getCampaignCategory().getValue().equals(service.getCampaignCategory()))
                        .findFirst();

                total = service.calculate(total, cart,campaignItem.get());

                if(total < 0){
                    throw new BadRequestException("Discount value must not exceed the total amount");
                }
            }
        }catch (Exception e){
            System.out.println("calculate : " + e.getMessage());
            throw e;
        }


        return Math.max(0, total);
    }

    private void validateCampaigns(List<DiscountCampaignService> campaigns) {
        Set<String> checkServiceDuplicate = new HashSet<>();
        for (DiscountCampaignService c : campaigns) {
            if(!checkServiceDuplicate.add(c.getCampaignCategory())){
                throw new ValidationException("Only one campaign per category is allowed");
            }
        }
    }
}
