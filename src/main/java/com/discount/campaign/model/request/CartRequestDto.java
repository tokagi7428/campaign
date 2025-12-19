package com.discount.campaign.model.request;

import com.discount.campaign.model.dto.CampaignItem;
import com.discount.campaign.model.dto.ProductOrderItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CartRequestDto {

    @Valid
    @NotEmpty(message = "productOrderItems must not be empty")
    private List<ProductOrderItem> productOrderItems;

    @Valid
    private List<CampaignItem> campaigns = new ArrayList<>();
}
