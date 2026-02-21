package com.example.order_service.service;

import com.example.order_service.client.InventoryClient;
import com.example.order_service.entity.Order;
import com.example.order_service.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    public OrderService(OrderRepository orderRepository, InventoryClient inventoryClient) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
    }

    // --- THE ARMOR: CIRCUIT BREAKER ---
    @CircuitBreaker(name = "inventory", fallbackMethod = "inventoryFallback")
    public String placeOrder(Long productId, int quantity) {

        // Notice: NO try/catch block!
        // If the Inventory server is dead, this line throws an exception outwards.
        // Resilience4j intercepts that exception and instantly routes to the fallback.
        String inventoryResponse = inventoryClient.buyProduct(productId, quantity);

        // If we reach this line, the network call succeeded.
        Order order = new Order(productId, quantity, "COMPLETED");
        orderRepository.save(order);

        return "Order saved locally! Remote response: " + inventoryResponse;
    }

    // --- THE FALLBACK METHOD ---
    public String inventoryFallback(Long productId, int quantity, Throwable throwable) {

        Order queuedOrder = new Order(productId, quantity, "QUEUED_FOR_LATER");
        orderRepository.save(queuedOrder);

        return "CRITICAL UPTIME PRESERVED: The Inventory Service is offline. " +
                "Order for Product " + productId + " has been placed in a queue and will be processed later.";
    }
}