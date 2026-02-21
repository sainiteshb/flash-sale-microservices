package com.example.flash;

import com.example.flash.entity.Product;
import com.example.flash.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class FlashApplication {

	public static void main(String[] args) {
		SpringApplication.run(FlashApplication.class, args);
	}
	@Bean
	public CommandLineRunner loadData(ProductRepository productRepository){
		return args -> {
			productRepository.deleteAll();

			Product iphone = new Product("Iphone 15 pro", 50);
			Product savedIphone = productRepository.save(iphone);

			System.out.println("====== Restocked! New iphone ID is: " + savedIphone.getId()+"======");
		};
	}

}
