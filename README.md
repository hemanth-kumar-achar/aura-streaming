# Aura Streaming: Real-Time Financial Data Pipeline 📈

**Aura Streaming** is a high-performance, event-driven backend system designed to track and serve real-time gold market prices. Leveraging a microservices-ready architecture, the system ingests live data from global market APIs, processes it through a distributed message broker, and serves it with sub-millisecond latency via an optimized caching layer.

## 🚀 Engineering Highlights

* **Event-Driven Architecture:** Decoupled data ingestion and processing using **Apache Kafka**, ensuring the system remains resilient and scalable under high load.
* **Low-Latency Performance:** Implemented **Redis** as an in-memory data store to serve the "Current Price" endpoint, reducing database overhead and ensuring lightning-fast response times.
* **Automated Data Ingestion:** Developed a scheduled producer service that interfaces with external financial REST APIs to maintain up-to-the-minute market accuracy.
* **Reliable Persistence:** Integrated **MySQL** to archive historical price data, enabling future time-series analysis and trend reporting.
* **Containerized Infrastructure:** Fully orchestrated using **Docker Compose** for seamless local development and deployment.

## 🛠️ Tech Stack

* **Language:** Java 17
* **Framework:** Spring Boot 3.x (Web, Data JPA, Data Redis)
* **Messaging:** Apache Kafka
* **Caching:** Redis
* **Database:** MySQL 8.0
* **External API:** GoldAPI.io
* **Tooling:** Docker, Maven

## 🧠 System Workflow

1. **Producer Service:** Fetches raw market data from GoldAPI.io via a scheduled job every 5 minutes.
2. **Kafka Broker:** The producer publishes the data to the `live-gold-prices` topic.
3. **Consumer Service:** Listens to the Kafka topic, parses the JSON payload, and updates the Redis cache immediately.
4. **Database Sync:** The consumer also persists the data to MySQL for historical record-keeping.
5. **REST API:** Provides high-speed endpoints for client applications to fetch data.

## 📡 API Reference

| Endpoint | Method | Description | Source |
| :--- | :--- | :--- | :--- |
| `/api/v1/gold/current` | `GET` | Returns the latest live gold price in INR | **Redis (Cache)** |
| `/api/v1/gold/history` | `GET` | Returns a list of all historical price records | **MySQL (DB)** |

## ⚙️ Local Setup

### 1. Prerequisites
* Docker & Docker Compose
* Java 17 & Maven
* GoldAPI.io API Key

### 2. Infrastructure Setup
Spin up the required containers (Kafka, Zookeeper, Redis, MySQL) using Docker:
```bash
docker-compose up -d
```

## Configuration
Update src/main/resources/application.yml with your API key:
goldapi:
  key: YOUR_API_KEY_HERE

## Run the Application
```bash
mvn spring-boot:run
```

## 📈 Future Enhancements
* WebSockets: Implement real-time "push" updates to front-end clients to eliminate API polling.
* Prometheus/Grafana: Add monitoring to track Kafka throughput and API latency.
* Multi-Asset Support: Expand the pipeline to handle Silver and Stock market tickers.

**Author:** Hemanth Kumar M C

**Role:** Software Engineer

**GitHub:** hemanth-kumar-achar
