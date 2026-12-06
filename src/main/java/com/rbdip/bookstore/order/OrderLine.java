package com.rbdip.bookstore.order;

import java.math.BigDecimal;

public record OrderLine(Long productId, BigDecimal unitPrice, int quantity) {
}
