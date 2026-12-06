package com.rbdip.bookstore.order;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class PricingCalculatorCharacterizationTest {

    private final PricingCalculator calculator = new PricingCalculator();

    @Test
    void regularCustomerWithoutCouponPaysSumOfLines() {
        assertThat(total(List.of(line("10.00", 2)), "regular", null)).isEqualByComparingTo("20.00");
    }

    @Test
    void vipCustomerGetsTenPercentOff() {
        assertThat(total(List.of(line("10.00", 2)), "vip", null)).isEqualByComparingTo("18.00");
    }

    @Test
    void wholesaleCustomerGetsFifteenPercentOff() {
        assertThat(total(List.of(line("100.00", 1)), "wholesale", null)).isEqualByComparingTo("85.00");
    }

    @Test
    void unknownAndNullCustomerTypesGetNoDiscount() {
        assertThat(total(List.of(line("10.00", 2)), "regular", null)).isEqualByComparingTo("20.00");
        assertThat(total(List.of(line("10.00", 2)), null, null)).isEqualByComparingTo("20.00");
    }

    @Test
    void bulkDiscountStartsAboveTenUnits() {
        assertThat(total(List.of(line("10.00", 10)), "regular", null)).isEqualByComparingTo("100.00");
        assertThat(total(List.of(line("10.00", 11)), "regular", null)).isEqualByComparingTo("104.50");
    }

    @Test
    void bulkDiscountAppliesOnlyToTheLineThatExceedsTenUnits() {
        assertThat(total(List.of(line("10.00", 11), line("10.00", 1)), "regular", null))
                .isEqualByComparingTo("114.50");
    }

    @Test
    void saveTenCouponSubtractsTen() {
        assertThat(total(List.of(line("10.00", 2)), "regular", "SAVE10")).isEqualByComparingTo("10.00");
    }

    @Test
    void saveTwentyPercentCouponKeepsEightyPercent() {
        assertThat(total(List.of(line("10.00", 2)), "regular", "SAVE20PERCENT")).isEqualByComparingTo("16.00");
    }

    @Test
    void unknownCouponIsIgnored() {
        assertThat(total(List.of(line("10.00", 2)), "regular", "OTHER")).isEqualByComparingTo("20.00");
    }

    @Test
    void negativeTotalIsClampedToZero() {
        assertThat(total(List.of(line("5.00", 1)), "regular", "SAVE10")).isEqualByComparingTo("0.00");
        assertThat(total(List.of(line("-5.00", 1)), "regular", null)).isEqualByComparingTo("0.00");
    }

    @Test
    void largeOrderDiscountAppliesOnlyAboveOneThousand() {
        assertThat(total(List.of(line("1000.00", 1)), "regular", null)).isEqualByComparingTo("1000.00");
        assertThat(total(List.of(line("1000.01", 1)), "regular", null)).isEqualByComparingTo("980.01");
    }

    @Test
    void discountsApplyInOrderLineThenCustomerThenCouponThenFloorThenLargeOrder() {
        assertThat(total(List.of(line("100.00", 11)), "vip", "SAVE10")).isEqualByComparingTo("930.50");
        assertThat(total(List.of(line("2000.00", 1)), "regular", "SAVE10")).isEqualByComparingTo("1950.20");
        assertThat(total(List.of(line("2000.00", 1)), "wholesale", null)).isEqualByComparingTo("1666.00");
    }

    @Test
    void emptyOrderTotalsToZero() {
        assertThat(total(List.of(), "vip", "SAVE20PERCENT")).isEqualByComparingTo("0.00");
    }

    private BigDecimal total(List<PricingCalculator.LineItem> items, String customerType, String couponCode) {
        return calculator.calculateOrderTotal(items, customerType, couponCode);
    }

    private static PricingCalculator.LineItem line(String price, int quantity) {
        return new PricingCalculator.LineItem(new BigDecimal(price), quantity);
    }
}
