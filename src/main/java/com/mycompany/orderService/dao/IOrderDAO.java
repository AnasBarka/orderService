package com.mycompany.orderService.dao;

import com.mycompany.orderService.entity.Order;
import java.util.List;
import java.util.Optional;

public interface IOrderDAO {
    Order save(Order order);
    Optional<Order> findById(Long id);
    List<Order> findAll();
    void deleteById(Long id);
}
