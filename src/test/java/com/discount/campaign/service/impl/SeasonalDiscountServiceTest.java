package com.discount.campaign.service.impl;

import com.discount.campaign.constant.CampaignCategory;
import com.discount.campaign.constant.CouponType;
import com.discount.campaign.constant.ProductCategory;
import com.discount.campaign.model.dto.CampaignItem;
import com.discount.campaign.model.dto.CartItem;
import com.discount.campaign.model.dto.ProductOrderItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class SeasonalDiscountServiceTest {

    SeasonalDiscountService seasonalDiscountService;

    @BeforeEach
    void setUp() {
        seasonalDiscountService = new SeasonalDiscountService();
    }

    @Test
    @DisplayName("checkSupport(): should support SEASONAL_CATEGORY")
    void checkSupportSupportCase() {

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.SEASONAL_CATEGORY);

        boolean support = seasonalDiscountService.checkSupport(campaignItem);

        assert (support);
    }

    @Test
    @DisplayName("checkSupport(): should not support others services")
    void checkSupportNotSupportCase() {

        CampaignItem campaignItemOnTop = new CampaignItem();
        campaignItemOnTop.setCampaignCategory(CampaignCategory.ON_TOP_CATEGORY);

        boolean supportOnTop = seasonalDiscountService.checkSupport(campaignItemOnTop);

        CampaignItem campaignItemCoupon = new CampaignItem();
        campaignItemCoupon.setCampaignCategory(CampaignCategory.COUPON_CATEGORY);

        boolean supportCoupon = seasonalDiscountService.checkSupport(campaignItemCoupon);

        assertFalse(supportOnTop);
        assertFalse(supportCoupon);
    }

    @Test
    @DisplayName("validateRequest(): everyX = 0 -> error")
    void validateRequestEveryXIsZero() {

        Map<String, Map<String, Object>> errors = new HashMap<>();

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p2.setPrice(80);
        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.SEASONAL_CATEGORY);
        campaignItem.setCouponType(CouponType.SPECIAL);
        campaignItem.setEveryX(0);
        campaignItem.setDiscountY(40);

        seasonalDiscountService.validateRequest(cartItem, campaignItem, errors);

        assertEquals("EveryX must not be 0",
                errors.get("seasonal").get("everyX"));
    }

    @Test
    @DisplayName("validateRequest(): everyX = 0 -> error")
    void validateRequestDiscountYIsZero() {

        Map<String, Map<String, Object>> errors = new HashMap<>();

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p2.setPrice(80);

        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.SEASONAL_CATEGORY);
        campaignItem.setCouponType(CouponType.SPECIAL);
        campaignItem.setEveryX(300);

        seasonalDiscountService.validateRequest(cartItem, campaignItem, errors);

        assertEquals("DiscountY must not be 0",
                errors.get("seasonal").get("discountY"));
    }

    @Test
    @DisplayName("validateRequest(): everyX = 0 & discountY -> error")
    void validateRequestEveryXAndDiscountYIsZero() {

        Map<String, Map<String, Object>> errors = new HashMap<>();

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p2.setPrice(80);

        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.SEASONAL_CATEGORY);
        campaignItem.setCouponType(CouponType.SPECIAL);

        seasonalDiscountService.validateRequest(cartItem, campaignItem, errors);

        assertEquals("EveryX must not be 0",
                errors.get("seasonal").get("everyX"));
        assertEquals("DiscountY must not be 0",
                errors.get("seasonal").get("discountY"));
    }

    @Test
    @DisplayName("calculate(): SEASONAL_CATEGORY")
    void calculate() {

        double total = 100;

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setCategory(ProductCategory.CLOTHING);
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p.setCategory(ProductCategory.CLOTHING);
        p2.setPrice(80);

        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.SEASONAL_CATEGORY);
        campaignItem.setCouponType(CouponType.SPECIAL);
        campaignItem.setEveryX(40);
        campaignItem.setDiscountY(10);

        double result = seasonalDiscountService.calculate(total, cartItem, campaignItem);

        assertEquals(80, result);
    }

    @Test
    @DisplayName("getPriority(): should return value")
    void priorityTest() {
        assertEquals(seasonalDiscountService.getPriority(), seasonalDiscountService.getPriority());
    }
}
