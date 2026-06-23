package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/my")
    public ResponseEntity<List<OrderDTO>> getMyOrders(Principal principal) {
        return ResponseEntity.ok(orderService.getOrdersByClient(principal.getName()));
    }

    @GetMapping
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/unconfirmed")
    public ResponseEntity<List<OrderDTO>> getUnconfirmedOrders() {
        return ResponseEntity.ok(orderService.getUnconfirmedOrders());
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<OrderDTO> confirmOrder(@PathVariable Long id, Principal principal) {
        return ResponseEntity.ok(orderService.confirmOrder(id, principal.getName()));
    }

    @PostMapping
    public ResponseEntity<OrderDTO> addOrder(@RequestBody @Valid OrderDTO order, Principal principal) {
        order.setClientEmail(principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.addOrder(order));
    }
}
