package com.rbdip.bookstore.order;

import com.rbdip.bookstore.review.PurchaseLookup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long>, PurchaseLookup {

    @Override
    @Query("""
            select exists (select 1 from Order o join o.items i
                where i.product.id = :productId
                and (case when o.customer.lastName = '' then o.customer.firstName
                     else concat(o.customer.firstName, ' ', o.customer.lastName) end) = :authorName)
            """)
    boolean hasPurchased(Long productId, String authorName);
}
