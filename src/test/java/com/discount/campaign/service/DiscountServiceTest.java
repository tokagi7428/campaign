package com.discount.campaign.service;

import com.discount.campaign.constant.CampaignCategory;
import com.discount.campaign.constant.CouponType;
import com.discount.campaign.constant.ProductCategory;
import com.discount.campaign.model.dto.CampaignItem;
import com.discount.campaign.model.dto.ProductOrderItem;
import com.discount.campaign.model.request.CartRequestDto;
import com.discount.campaign.service.impl.CouponDiscountService;
import com.discount.campaign.service.impl.OnTopDiscountService;
import com.discount.campaign.service.impl.SeasonalDiscountService;
import com.discount.campaign.service.workflow.CampaignFactory;
import jakarta.validation.ValidationException;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DiscountServiceTest {

    @Mock
    CampaignFactory campaignFactory;

    @InjectMocks
    SeasonalDiscountService seasonalService;

    @InjectMocks
    CouponDiscountService couponService;

    @InjectMocks
    OnTopDiscountService onTopDiscountService;

    @InjectMocks
    DiscountService discountService;

    @Test
    void calculate() throws Exception {

        var campaigns = mockCampaignItem();

        when(campaignFactory.getService(eq(campaigns.get(0))))
                .thenReturn(couponService);

        when(campaignFactory.getService(eq(campaigns.get(1))))
                .thenReturn(onTopDiscountService);

        when(campaignFactory.getService(eq(campaigns.get(2))))
                .thenReturn(seasonalService);

        CartRequestDto dto = new CartRequestDto();
        dto.setProductOrderItems(mockProductList());
        dto.setCampaigns(campaigns);

        double result = discountService.calculate(dto);

        assertEquals(795.0, result);
    }

    @Test
    void calculateDiscountMoreThanTotal() throws Exception {
        List<CampaignItem> campaigns = mockCampaignItem();

        when(campaignFactory.getService(eq(campaigns.get(0))))
                .thenReturn(couponService);
        when(campaignFactory.getService(eq(campaigns.get(1))))
                .thenReturn(onTopDiscountService);
        campaigns.get(2).setDiscountY(1000);
        when(campaignFactory.getService(eq(campaigns.get(2))))
                .thenReturn(seasonalService);

        CartRequestDto dto = new CartRequestDto();
        dto.setProductOrderItems(mockProductList());
        dto.setCampaigns(campaigns);

        BadRequestException ex = assertThrows(BadRequestException.class,() -> discountService.calculate(dto));
        assertEquals("Discount value must not exceed the total amount", ex.getMessage());
    }

    @Test
    void calculateDuplicateCampaign() throws Exception {
        List<CampaignItem> campaigns = mockCampaignItem();
        CartRequestDto dto = new CartRequestDto();
        dto.setProductOrderItems(mockProductList());
        dto.setCampaigns(campaigns);

        when(campaignFactory.getService(eq(campaigns.get(0))))
                .thenReturn(couponService);
        when(campaignFactory.getService(eq(campaigns.get(1))))
                .thenReturn(onTopDiscountService);
        when(campaignFactory.getService(eq(campaigns.get(2))))
                .thenReturn(couponService);

        ValidationException ex = assertThrows(ValidationException.class,() -> discountService.calculate(dto));
        assertEquals("Only one campaign per category is allowed", ex.getMessage());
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
        productOrderItem2.setName("Watch");
        productOrderItem2.setCategory(ProductCategory.ELECTRONICS);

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
        campaignItem2.setPercentage(10);
        campaignItem2.setCategory(ProductCategory.CLOTHING.getValue());

        CampaignItem campaignItem3 = new CampaignItem();
        campaignItem3.setCampaignCategory(CampaignCategory.SEASONAL_CATEGORY);
        campaignItem3.setCouponType(CouponType.SPECIAL);
        campaignItem3.setEveryX(300);
        campaignItem3.setDiscountY(40);

        return List.of(campaignItem1,campaignItem2,campaignItem3);
    }
}
