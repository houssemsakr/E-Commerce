package com.example.demo.repositories;

import com.example.demo.models._Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface _OrderRepository extends JpaRepository<_Order, Long> {
}
