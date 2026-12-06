package com.rbdip.bookstore.order;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final String DEFAULT_CUSTOMER_TYPE = "regular";

    private final OrderValidator orderValidator;
    private final PricingCalculator pricingCalculator;
    private final OrderWriter orderWriter;
    private final OrderConfirmationMailer orderConfirmationMailer;

    public OrderService(
            OrderValidator orderValidator,
            PricingCalculator pricingCalculator,
            OrderWriter orderWriter,
            OrderConfirmationMailer orderConfirmationMailer) {
        this.orderValidator = orderValidator;
        this.pricingCalculator = pricingCalculator;
        this.orderWriter = orderWriter;
        this.orderConfirmationMailer = orderConfirmationMailer;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        List<OrderLine> lines = orderValidator.validatedLines(request);
        BigDecimal total = pricingCalculator.calculateOrderTotal(
                toPricingItems(lines), customerType(request), request.couponCode());
        Order order = orderWriter.save(request, lines);
        orderConfirmationMailer.send(request.customerFullName(), order.getId(), total);
        return order;
    }

    private List<PricingCalculator.LineItem> toPricingItems(List<OrderLine> lines) {
        List<PricingCalculator.LineItem> items = new ArrayList<>();
        for (OrderLine line : lines) {
            items.add(new PricingCalculator.LineItem(line.unitPrice(), line.quantity()));
        }
        return items;
    }

    private String customerType(CreateOrderRequest request) {
        if (request.customerType() == null) {
            return DEFAULT_CUSTOMER_TYPE;
        }
        return request.customerType();
    }
}
