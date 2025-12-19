package com.discount.campaign.controller;

import com.discount.campaign.constant.CampaignCategory;
import com.discount.campaign.constant.CouponType;
import com.discount.campaign.constant.ProductCategory;
import com.discount.campaign.model.dto.CampaignItem;
import com.discount.campaign.model.dto.ProductOrderItem;
import com.discount.campaign.model.request.CartRequestDto;
import com.discount.campaign.service.DiscountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class DiscountControllerTest {

    @Mock
    private DiscountService discountService;

    @InjectMocks
    private DiscountController discountController;

    MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(discountController)
                .alwaysDo(print()).build();
    }

    @Test
    @DisplayName("PostMapping: /api/discount/calculate")
    void getTotalPriceTest() throws Exception {
        CartRequestDto cartRequestDto = new CartRequestDto();
        cartRequestDto.setCampaigns(mockCampaignItem());
        cartRequestDto.setProductOrderItems(mockProductList());
        when(discountService.calculate(cartRequestDto)).thenReturn(1552.5);

        mockMvc.perform(post("/api/discount/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(cartRequestDto)))
                .andExpect(content().json("{\"total\":1552.5}"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Error productOrderItem not found")
    void getErrorNotSendProductOrderItemTest() throws Exception {

        CartRequestDto cartRequestDto = new CartRequestDto();

        mockMvc.perform(post("/api/discount/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(cartRequestDto)))
                .andExpect(status().isBadRequest());
    }


    private String asJsonString(Object obj) {
        try{
            return new ObjectMapper().writeValueAsString(obj);
        }catch(Exception e){
            throw new RuntimeException(e);
        }
    }

    private List<ProductOrderItem> mockProductList(){
        ProductOrderItem productOrderItem = new ProductOrderItem();
        productOrderItem.setPrice(350);
        productOrderItem.setQuantity(1);
        productOrderItem.setName("Shirt");
        productOrderItem.setCategory(ProductCategory.CLOTHING);

        ProductOrderItem productOrderItem2 = new ProductOrderItem();
        productOrderItem2.setPrice(700);
        productOrderItem2.setQuantity(1);
        productOrderItem2.setName("Slacks");
        productOrderItem2.setCategory(ProductCategory.CLOTHING);

        return List.of(productOrderItem,productOrderItem2);
    }

    private List<CampaignItem> mockCampaignItem(){
        CampaignItem campaignItem1 = new CampaignItem();
        campaignItem1.setCampaignCategory(CampaignCategory.COUPON_CATEGORY);
        campaignItem1.setCouponType(CouponType.FIXED_AMOUNT);
        campaignItem1.setAmount(100);
        campaignItem1.setCategory(ProductCategory.CLOTHING.getValue());

        CampaignItem campaignItem2 = new CampaignItem();
        campaignItem2.setCampaignCategory(CampaignCategory.ON_TOP_CATEGORY);
        campaignItem2.setCouponType(CouponType.PERCENTAGE);
        campaignItem2.setPercentage(15);
        campaignItem2.setCategory(ProductCategory.CLOTHING.getValue());

        CampaignItem campaignItem3 = new CampaignItem();
        campaignItem3.setCampaignCategory(CampaignCategory.SEASONAL_CATEGORY);
        campaignItem3.setCouponType(CouponType.FIXED_AMOUNT);
        campaignItem3.setEveryX(300);
        campaignItem3.setDiscountY(40);

        return List.of(campaignItem1,campaignItem2,campaignItem3);
    }
}
