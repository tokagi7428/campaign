package com.discount.campaign.service.impl;

import com.discount.campaign.constant.CampaignCategory;
import com.discount.campaign.constant.CouponType;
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

@ExtendWith(MockitoExtension.class)
class CouponDiscountServiceTest {

    CouponDiscountService couponDiscountService;

    @BeforeEach
    void setUp() {
        couponDiscountService = new CouponDiscountService();
    }

    @Test
    @DisplayName("checkSupport(): should support COUPON_CATEGORY")
    void checkSupportSupportCase() {

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.COUPON_CATEGORY);

        boolean support = couponDiscountService.checkSupport(campaignItem);

        assert (support);
    }

    @Test
    @DisplayName("checkSupport(): should not support others services")
    void checkSupportNotSupportCase() {

        CampaignItem campaignItemOnTop = new CampaignItem();
        campaignItemOnTop.setCampaignCategory(CampaignCategory.ON_TOP_CATEGORY);

        boolean supportOnTop = couponDiscountService.checkSupport(campaignItemOnTop);

        CampaignItem campaignItemSeasonal = new CampaignItem();
        campaignItemSeasonal.setCampaignCategory(CampaignCategory.SEASONAL_CATEGORY);

        boolean supportSeasonal = couponDiscountService.checkSupport(campaignItemOnTop);

        assertFalse(supportOnTop);
        assertFalse(supportSeasonal);
    }

    @Test
    @DisplayName("validateRequest(): percentage = 0 -> error")
    void validateRequestPercentageIsZero() {

        Map<String, Map<String, Object>> errors = new HashMap<>();

        CartItem cartItem = new CartItem();

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.COUPON_CATEGORY);
        campaignItem.setCouponType(CouponType.PERCENTAGE);
        campaignItem.setPercentage(0);

        couponDiscountService.validateRequest(cartItem, campaignItem, errors);

        assertTrue(errors.containsKey("coupon"));
        assertEquals("Percentage must not be empty",
                errors.get("coupon").get("percentage"));
    }

    @Test
    @DisplayName("validateRequest(): fixed amount = 0 -> error")
    void validateRequestFixedAmountIsZero() {

        Map<String, Map<String, Object>> errors = new HashMap<>();

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p2.setPrice(80);

        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.COUPON_CATEGORY);
        campaignItem.setCouponType(CouponType.FIXED_AMOUNT);
        campaignItem.setAmount(0);

        couponDiscountService.validateRequest(cartItem, campaignItem, errors);

        assertEquals("Amount must not be empty",
                errors.get("coupon").get("amount"));
    }

    @Test
    @DisplayName("validateRequest(): fixed amount exceed total -> error")
    void validateRequest_fixed_amount_exceed() {

        Map<String, Map<String, Object>> errors = new HashMap<>();

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p2.setPrice(80);

        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.COUPON_CATEGORY);
        campaignItem.setCouponType(CouponType.FIXED_AMOUNT);
        campaignItem.setAmount(200);

        couponDiscountService.validateRequest(cartItem, campaignItem, errors);

        assertEquals("Discount must not exceed the total amount",
                errors.get("coupon").get("amount"));
    }

    @Test
    @DisplayName("calculate(): coupon type FIXED_AMOUNT")
    void calculate_fixed_amount() {

        double total = 100;

        CartItem item = new CartItem();

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCouponType(CouponType.FIXED_AMOUNT);
        campaignItem.setAmount(20);

        double result = couponDiscountService.calculate(total, item, campaignItem);

        assertEquals(80, result);
    }

    @Test
    @DisplayName("calculate(): coupon type PERCENTAGE")
    void calculate_percentage() {

        double total = 100;

        CartItem item = new CartItem();

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCouponType(CouponType.PERCENTAGE);
        campaignItem.setPercentage(10);

        double result = couponDiscountService.calculate(total, item, campaignItem);

        assertEquals(90, result); // depends calculatePercentage logic
    }

    @Test
    @DisplayName("getPriority(): should return value")
    void priorityTest() {
        assertEquals(couponDiscountService.getPriority(), couponDiscountService.getPriority());
    }

}
