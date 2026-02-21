# ⚡ Flash Sale Microservices Architecture

![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen.svg)
![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Resilience4j](https://img.shields.io/badge/Resilience4j-Circuit_Breaker-blue.svg)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue.svg)

A distributed e-commerce backend built with Spring Boot, demonstrating advanced fault tolerance and data integrity patterns. This project solves two major distributed system challenges: the **Thundering Herd/Double-Spend problem** and **Network Cascading Failures**.



## 🏗 Architecture Overview

The system consists of two decoupled microservices communicating synchronously via **Spring Cloud OpenFeign**:

1. **Order Service (Port 8081):** The API Gateway/Front-door. Handles user requests, maintains an H2 in-memory ledger of order statuses, and safely calls the Inventory Service.
2. **Inventory Service (Port 8080):** The Warehouse/Source of Truth. Backed by PostgreSQL, it manages exact product quantities and guarantees stock integrity under heavy concurrent load.

---

## 🚀 Key Engineering Challenges Solved

### 1. The Thundering Herd Problem (Data Integrity)
In a Flash Sale, thousands of users might attempt to buy the last remaining item at the exact same millisecond. 
* **The Solution:** Implemented **Pessimistic Write Locks** (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) at the JPA/Hibernate layer. This forces PostgreSQL to lock the specific row at the hardware level, queuing incoming requests and completely preventing race conditions and negative inventory anomalies.
* **The Proof:** Includes a multithreaded `CountDownLatch` integration test that fires 200 concurrent threads at a single inventory item, resulting in exactly 50 successes and 150 safe rejections.

### 2. Cascading Failures (Fault Tolerance)
If the Inventory Service crashes or experiences severe latency, the Order Service's thread pool would fill up waiting for responses, causing the entire platform to go offline.
* **The Solution:** Wrapped OpenFeign network calls in a **Resilience4j Circuit Breaker**. 
* **The Proof:** Conducted Chaos Engineering tests by physically terminating the Inventory Service under load. Resilience4j successfully intercepts the `Connection Refused` exceptions, "trips" the breaker, and instantly routes traffic to a fallback method, preserving critical uptime.

---

## 🛠 Tech Stack
* **Framework:** Java 17, Spring Boot 3.x / Spring Cloud
* **Database:** PostgreSQL (Inventory), H2 In-Memory (Orders)
* **ORM & Data Access:** Spring Data JPA, Hibernate
* **Microservice Communication:** Spring Cloud OpenFeign
* **Resilience:** Resilience4j (Circuit Breaker)

---

## 🚦 How to Run the Project Locally

### Prerequisites
* Java 17+
* Maven
* PostgreSQL running locally (Port 5432)

### Step 1: Start the Inventory Service
```bash
cd inventory-service
# Ensure PostgreSQL credentials in application.properties are correct
./mvnw spring-boot:run
```

*The database will auto-seed with a test product on startup and print the Product ID to the console.*

### Step 2: Start the Order Service
```bash
cd order-service
./mvnw spring-boot:run
```

---

## 🧪 Chaos Engineering & API Testing

Grab the auto-generated `productId` from the Inventory Service console logs, then use cURL or Postman to test the distributed system:

**1. The "Happy Path" (Stock Available):**
```bash
curl -X POST "http://localhost:8081/api/orders?productId=1&quantity=2"
# Response: Order saved locally! Remote response: Successfully bought 2 item(s).
```

**2. The "Out of Stock" Path (Data Integrity):**
*(Run the command until stock hits 0)*
```bash
curl -X POST "http://localhost:8081/api/orders?productId=1&quantity=2"
# Response: Order failed! Reason: Sorry! We are out of stock.
```

**3. The "Circuit Breaker" Path (Chaos Test):**
*Physically stop the Inventory Service in your terminal to simulate a server crash, then run the command again:*
```bash
curl -X POST "http://localhost:8081/api/orders?productId=1&quantity=2"
# Response: CRITICAL UPTIME PRESERVED: The Inventory Service is offline. Order for Product 1 has been placed in a queue and will be processed later.
```
