package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
