package com.example.flash;


import com.example.flash.entity.Product;
import com.example.flash.repository.ProductRepository;
import com.example.flash.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class InventoryConcurrencyTest {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private ProductRepository productRepository;

    private Long testProductId;

    @BeforeEach
    public void setup(){
        productRepository.deleteAll();
        Product product = new Product("Iphone 15 Pro Test",50);
        product = productRepository.save(product);
        testProductId = product.getId();
    }

    @Test
    public void testConcurrentPurchases_PessimisticLock() throws InterruptedException{
       int numberOfThreads = 200;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);

        CountDownLatch startingPistol = new CountDownLatch(1);
        CountDownLatch finishLine = new CountDownLatch(numberOfThreads);

        AtomicInteger successfulPurchases = new AtomicInteger(0);
        AtomicInteger failedPurchases = new AtomicInteger(0);

        for (int i = 0; i < numberOfThreads; i++) {
            executorService.execute(() -> {
                try {
                    // All threads wait here until the starting pistol fires
                    startingPistol.await();

                    // Try to buy exactly 1 iPhone
                    inventoryService.buyProduct(testProductId, 1);
                    successfulPurchases.incrementAndGet();
                } catch (Exception e) {
                    failedPurchases.incrementAndGet();
                } finally {
                    finishLine.countDown(); // Thread crosses the finish line
                }
            });
        }

        // FIRE THE STARTING PISTOL! All 200 threads hit the database NOW.
        startingPistol.countDown();

        // Wait for all threads to cross the finish line
        finishLine.await();
        executorService.shutdown();

        // Let's see the results!
        System.out.println("Successful Purchases: " + successfulPurchases.get());
        System.out.println("Failed Purchases (Out of Stock): " + failedPurchases.get());

        // Assertions (The proof)
        Product finalProduct = productRepository.findById(testProductId).get();
        System.out.println("Final Database Stock: " + finalProduct.getStockQuantity());

        // We should have EXACTLY 50 successes, 150 failures, and 0 stock.
        assertEquals(50, successfulPurchases.get());
        assertEquals(150, failedPurchases.get());
        assertEquals(0, finalProduct.getStockQuantity());
    }
}