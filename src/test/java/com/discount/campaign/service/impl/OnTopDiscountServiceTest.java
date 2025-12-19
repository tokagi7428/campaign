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
public class OnTopDiscountServiceTest {

    OnTopDiscountService onTopDiscountService;

    @BeforeEach
    void setUp() {
        onTopDiscountService = new OnTopDiscountService();
    }

    @Test
    @DisplayName("checkSupport(): should support ON_TOP_CATEGORY")
    void checkSupportSupportCase() {

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.ON_TOP_CATEGORY);

        boolean support = onTopDiscountService.checkSupport(campaignItem);

        assert (support);
    }

    @Test
    @DisplayName("checkSupport(): should not support others services")
    void checkSupportNotSupportCase() {

        CampaignItem campaignItemOnTop = new CampaignItem();
        campaignItemOnTop.setCampaignCategory(CampaignCategory.COUPON_CATEGORY);

        boolean supportOnTop = onTopDiscountService.checkSupport(campaignItemOnTop);

        CampaignItem campaignItemSeasonal = new CampaignItem();
        campaignItemSeasonal.setCampaignCategory(CampaignCategory.SEASONAL_CATEGORY);

        boolean supportSeasonal = onTopDiscountService.checkSupport(campaignItemOnTop);

        assertFalse(supportOnTop);
        assertFalse(supportSeasonal);
    }

    @Test
    @DisplayName("validateRequest(): percentage = 0 -> error")
    void validateRequestPercentageIsZero() {

        Map<String, Map<String, Object>> errors = new HashMap<>();

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p2.setPrice(80);

        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.ON_TOP_CATEGORY);
        campaignItem.setCouponType(CouponType.PERCENTAGE);
        campaignItem.setCategory(ProductCategory.CLOTHING.getValue());
        campaignItem.setPercentage(0);

        onTopDiscountService.validateRequest(cartItem, campaignItem, errors);

        assertTrue(errors.containsKey("on_top"));
        assertEquals("Percentage must not be 0",
                errors.get("on_top").get("percentage"));
    }

    @Test
    @DisplayName("validateRequest(): productCategory must not be empty -> error")
    void validateRequestPercentageProductCateNotEmpty() {

        Map<String, Map<String, Object>> errors = new HashMap<>();

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p2.setPrice(80);

        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.ON_TOP_CATEGORY);
        campaignItem.setCouponType(CouponType.PERCENTAGE);
        campaignItem.setPercentage(0);

        onTopDiscountService.validateRequest(cartItem, campaignItem, errors);

        assertTrue(errors.containsKey("on_top"));
        assertEquals("productCategory must not be empty",
                errors.get("on_top").get("productCategory"));
    }

    @Test
    @DisplayName("validateRequest(): point = 0 -> error")
    void validateRequestFixedAmountIsZero() {

        Map<String, Map<String, Object>> errors = new HashMap<>();

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p2.setPrice(80);

        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.ON_TOP_CATEGORY);
        campaignItem.setCouponType(CouponType.POINTS);
        campaignItem.setPoint(0);

        onTopDiscountService.validateRequest(cartItem, campaignItem, errors);

        assertEquals("Point must not be 0",
                errors.get("on_top").get("point"));
    }

    @Test
    @DisplayName("validateRequest(): point exceed total -> error")
    void validateRequest_fixed_amount_exceed() {

        Map<String, Map<String, Object>> errors = new HashMap<>();

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p2.setPrice(80);

        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.ON_TOP_CATEGORY);
        campaignItem.setCouponType(CouponType.POINTS);
        campaignItem.setPoint(200);

        onTopDiscountService.validateRequest(cartItem, campaignItem, errors);

        assertEquals("Point value must not exceed the total amount",
                errors.get("on_top").get("point"));
    }

    @Test
    @DisplayName("calculate(): on_top type POINTS")
    void calculatePoint() {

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
        campaignItem.setCouponType(CouponType.POINTS);
        campaignItem.setPoint(20);

        double result = onTopDiscountService.calculate(total, cartItem, campaignItem);

        assertEquals(80, result);
    }


    @Test
    @DisplayName("calculate(): on_top type PERCENTAGE")
    void calculate_percentage() {

        double total = 100;

        CartItem cartItem = new CartItem();
        ProductOrderItem p = new ProductOrderItem();
        p.setCategory(ProductCategory.CLOTHING);
        p.setQuantity(1);
        p.setPrice(20);
        ProductOrderItem p2 = new ProductOrderItem();
        p2.setCategory(ProductCategory.CLOTHING);
        p2.setPrice(80);
        p2.setQuantity(1);

        cartItem.setProductOrderItemList(List.of(p,p2));

        CampaignItem campaignItem = new CampaignItem();
        campaignItem.setCampaignCategory(CampaignCategory.ON_TOP_CATEGORY);
        campaignItem.setCouponType(CouponType.PERCENTAGE);
        campaignItem.setPercentage(10);
        campaignItem.setCategory(ProductCategory.CLOTHING.getValue());

        double result = onTopDiscountService.calculate(total, cartItem, campaignItem);

        assertEquals(90, result);
    }

    @Test
    @DisplayName("getPriority(): should return value")
    void priorityTest() {
        assertEquals(onTopDiscountService.getPriority(), onTopDiscountService.getPriority());
    }

}
