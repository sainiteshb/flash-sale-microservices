package com.example.flash.service;

import com.example.flash.entity.Product;
import com.example.flash.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
    private final ProductRepository productRepository;

    public InventoryService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    @Transactional
    public String buyProduct(Long productId, int quantityTobuy){
Product product  = productRepository.findIdWithLock(productId)
        .orElseThrow(() -> new RuntimeException("Product not found"));

if(product.getStockQuantity()>= quantityTobuy){

    product.setStockQuantity(product.getStockQuantity()- quantityTobuy);

    productRepository.save(product);

    return "Successfully bought:"+ quantityTobuy+" item(s). Remaining stock:"+ product.getStockQuantity();

}else{
    throw new RuntimeException("Sorry! We are out of stock. Only "+ product.getStockQuantity()+"left");
}

    }
}
