package com.mycompany.orderService.dao;

import com.mycompany.orderService.entity.OrderLine;
import java.util.List;
import java.util.Optional;

public interface IOrderLineDAO {
    OrderLine save(OrderLine orderLine);
    Optional<OrderLine> findById(Long id);
    List<OrderLine> findAll();
    List<OrderLine> findAllByOrderId(Long orderId);
    void deleteById(Long id);
}
