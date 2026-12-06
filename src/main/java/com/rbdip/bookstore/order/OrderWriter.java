package com.rbdip.bookstore.order;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderWriter {

    private static final String STATUS_NEW = "new";

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderWriter(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    public Order save(CreateOrderRequest request, List<OrderLine> lines) {
        Order order = orderRepository.save(new Order(
                request.customerFullName(),
                request.customerAddress(),
                request.customerPhone(),
                STATUS_NEW));
        saveItems(order.getId(), lines);
        return order;
    }

    private void saveItems(Long orderId, List<OrderLine> lines) {
        for (OrderLine line : lines) {
            orderItemRepository.save(new OrderItem(
                    orderId, line.productName(), line.unitPrice(), line.quantity()));
        }
    }
}
