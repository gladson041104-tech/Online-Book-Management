package com.online.bookmanagement.Repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.online.bookmanagement.entity.Order;

public interface OrderRepository
        extends JpaRepository<Order, Long> {
}

