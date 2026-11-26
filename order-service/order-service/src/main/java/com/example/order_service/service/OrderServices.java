package com.example.order.service;

import com.example.order.model.CustomerResponse;
import com.example.order.model.Order;
import com.example.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final RestClient restClient;

    public OrderService(
            OrderRepository repository,
            RestClient restClient) {

        this.repository = repository;
        this.restClient = restClient;
    }

    public Order createOrder(Order order) {

        if (repository.existsByCustomerId(order.getCustomerId())) {
            throw new RuntimeException(
                    "Customer already has an order");
        }

        return repository.save(order);
    }

    public List<Order> getAllOrders() {
        return repository.findAll();
    }

    public Order getOrderById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));
    }

    public void deleteOrder(Long id) {
        repository.deleteById(id);
    }

    public CustomerResponse getCustomerForOrder(Long orderId) {

        Order order = getOrderById(orderId);

        return restClient
                .get()
                .uri("/customers/{id}", order.getCustomerId())
                .retrieve()
                .body(CustomerResponse.class);
    }
}