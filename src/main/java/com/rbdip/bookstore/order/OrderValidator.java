package com.rbdip.bookstore.order;

import com.rbdip.bookstore.product.Product;
import com.rbdip.bookstore.product.ProductRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderValidator {

    private final ProductRepository productRepository;

    public OrderValidator(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<OrderLine> validatedLines(CreateOrderRequest request) {
        requireText(request.customerFullName(), "customerFullName is required");
        requireText(request.customerAddress(), "customerAddress is required");
        requireItems(request.items());
        return resolveLines(request.items());
    }

    private void requireItems(List<CreateOrderRequest.Item> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("order must contain at least one item");
        }
    }

    private List<OrderLine> resolveLines(List<CreateOrderRequest.Item> items) {
        List<OrderLine> lines = new ArrayList<>();
        for (CreateOrderRequest.Item raw : items) {
            lines.add(resolveLine(raw));
        }
        return lines;
    }

    private OrderLine resolveLine(CreateOrderRequest.Item raw) {
        Product product = productRepository.findById(raw.productId())
                .orElseThrow(() -> new IllegalArgumentException("product " + raw.productId() + " not found"));
        int quantity = normalizeQuantity(raw.quantity());
        return new OrderLine(product.getName(), product.getPrice(), quantity);
    }

    private int normalizeQuantity(Integer quantity) {
        int normalized = quantity == null ? 1 : quantity;
        if (normalized <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        return normalized;
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
