package com.discount.campaign.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class CartItem {
    private List<ProductOrderItem> productOrderItemList;

    public double getTotal() {
        return productOrderItemList.stream()
                .mapToDouble(ProductOrderItem::subtotal)
                .sum();
    }

    public double getSubtotalByCategory(String category) {
        return productOrderItemList.stream()
                .filter(i -> i.getCategory().getValue().equals(category))
                .mapToDouble(ProductOrderItem::subtotal)
                .sum();
    }
}
