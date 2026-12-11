package com.angga.order.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.angga.order.entity.Order;
import com.angga.order.service.OrderService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/order")
@Slf4j
public class OrderController {

  @Autowired
  private OrderService orderService;

  @PostMapping
  public ResponseEntity<Order> createOrder(@RequestBody Order order) {
    return ResponseEntity.ok(orderService.saveOrder(order));
  }

  @PutMapping("/{id}")
  public ResponseEntity<Order> updateOrder(@PathVariable("id") Long id, @RequestBody Order order) {
    return ResponseEntity.ok(orderService.updateOrder(id, order));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteOrder(@PathVariable("id") Long id) {
    orderService.deleteOrder(id);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/tambah")
  public ResponseEntity<Long> tambah(@RequestBody Map<String, Long> request) {
    Long x1 = request.get("x1");
    Long x2 = request.get("x2");
    Long x3 = request.get("x3");
    log.info("Tambah: x1={}, x2={}, x3={}", x1, x2, x3);
    Long result = orderService.Tambah(x1, x2, x3);
    return ResponseEntity.ok(result);
  }
}
