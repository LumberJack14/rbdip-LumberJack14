package com.rbdip.bookstore.order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PricingCalculator {

    private static final int BULK_QUANTITY_THRESHOLD = 10;
    private static final BigDecimal BULK_LINE_FACTOR = BigDecimal.valueOf(0.95);
    private static final String VIP_CUSTOMER = "vip";
    private static final BigDecimal VIP_FACTOR = BigDecimal.valueOf(0.9);
    private static final String WHOLESALE_CUSTOMER = "wholesale";
    private static final BigDecimal WHOLESALE_FACTOR = BigDecimal.valueOf(0.85);
    private static final String COUPON_SAVE_TEN = "SAVE10";
    private static final String COUPON_SAVE_TWENTY_PERCENT = "SAVE20PERCENT";
    private static final BigDecimal COUPON_PERCENT_FACTOR = BigDecimal.valueOf(0.8);
    private static final BigDecimal LARGE_ORDER_THRESHOLD = BigDecimal.valueOf(1000);
    private static final BigDecimal LARGE_ORDER_FACTOR = BigDecimal.valueOf(0.98);
    private static final int RESULT_SCALE = 2;

    public record LineItem(BigDecimal price, int quantity) {
    }

    public BigDecimal calculateOrderTotal(List<LineItem> items, String customerType, String couponCode) {
        BigDecimal total = sumLines(items);
        total = applyCustomerDiscount(total, customerType);
        total = applyCoupon(total, couponCode);
        total = nonNegative(total);
        total = applyLargeOrderDiscount(total);
        return total.setScale(RESULT_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal sumLines(List<LineItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (LineItem item : items) {
            total = total.add(linePrice(item));
        }
        return total;
    }

    private BigDecimal linePrice(LineItem item) {
        BigDecimal price = item.price().multiply(BigDecimal.valueOf(item.quantity()));
        if (item.quantity() > BULK_QUANTITY_THRESHOLD) {
            return price.multiply(BULK_LINE_FACTOR);
        }
        return price;
    }

    private BigDecimal applyCustomerDiscount(BigDecimal total, String customerType) {
        if (VIP_CUSTOMER.equals(customerType)) {
            return total.multiply(VIP_FACTOR);
        }
        if (WHOLESALE_CUSTOMER.equals(customerType)) {
            return total.multiply(WHOLESALE_FACTOR);
        }
        return total;
    }

    private BigDecimal applyCoupon(BigDecimal total, String couponCode) {
        if (COUPON_SAVE_TEN.equals(couponCode)) {
            return total.subtract(BigDecimal.TEN);
        }
        if (COUPON_SAVE_TWENTY_PERCENT.equals(couponCode)) {
            return total.multiply(COUPON_PERCENT_FACTOR);
        }
        return total;
    }

    private BigDecimal nonNegative(BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return total;
    }

    private BigDecimal applyLargeOrderDiscount(BigDecimal total) {
        if (total.compareTo(LARGE_ORDER_THRESHOLD) > 0) {
            return total.multiply(LARGE_ORDER_FACTOR);
        }
        return total;
    }
}
