package com.discount.campaign.utils;

public class CalculateUtils {

    public static double calculatePercentage(double total, int percentDiscount){
        return total - (total * percentDiscount / 100.0);
    }
}
