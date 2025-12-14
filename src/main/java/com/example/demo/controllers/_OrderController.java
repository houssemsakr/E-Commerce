package com.example.demo.controllers;

import com.example.demo.models.Client;
import com.example.demo.models.Products;
import com.example.demo.models._Order;
import com.example.demo.services._OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class _OrderController {

    @Autowired
    private _OrderService orderService;

    @PostMapping
    public ResponseEntity<_Order> createOrder(@RequestBody _Order order) {
        try {
            _Order newOrder = orderService.createOrder(order);
            return new ResponseEntity<>(newOrder, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/Allorder")
    public ResponseEntity<List<_Order>> getAllOrders() {
        List<_Order> orders = orderService.getAllOrders();
        return new ResponseEntity<>(orders, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<_Order> getOrderById(@PathVariable Long id) {
        try {
            _Order order = orderService.getOrderById(id);
            return new ResponseEntity<>(order, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<_Order> updateOrder(@PathVariable Long id, @RequestBody _Order orderDetails) {
        try {
            _Order updatedOrder = orderService.updateOrder(id, orderDetails);
            return new ResponseEntity<>(updatedOrder, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }
    @PostMapping("/addorderbyclient/{idclient}/{idproducts}")
    public _Order addOrderByClient(@PathVariable Long idclient,@PathVariable Long idproducts, @RequestBody _Order order) {
        return orderService.ajouterOrder(idclient,idproducts, order);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        try {
            orderService.deleteOrder(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

}