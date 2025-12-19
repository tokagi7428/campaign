package com.discount.campaign.model.dto;

import com.discount.campaign.constant.ProductCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductOrderItem {
    @NotEmpty(message = "name must not be empty")
    private String name;

    @NotNull(message = "category must not be empty")
    private ProductCategory category;

    @Min(value = 1,message = "price must be > 0")
    private double price;

    @Min(value = 1,message = "price must be > 0")
    private int quantity;

    public double subtotal() {
        return price * quantity;
    }

}
