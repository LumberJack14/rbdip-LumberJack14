package com.rbdip.bookstore.order;

import com.rbdip.bookstore.product.Product;
import com.rbdip.bookstore.product.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderWriter {

    private static final String STATUS_NEW = "new";

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public OrderWriter(
            CustomerRepository customerRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
    }

    public Order save(CreateOrderRequest request, List<OrderLine> lines) {
        Customer customer = customerRepository.save(new Customer(
                request.customerFullName(),
                request.customerAddress(),
                request.customerPhone()));
        Order order = orderRepository.save(new Order(customer, STATUS_NEW));
        saveItems(order.getId(), lines);
        return order;
    }

    private void saveItems(Long orderId, List<OrderLine> lines) {
        for (OrderLine line : lines) {
            Product product = productRepository.getReferenceById(line.productId());
            orderItemRepository.save(new OrderItem(orderId, product, line.quantity()));
        }
    }
}
