@echo off
echo Starting all microservices...

echo Starting Config Server...
start "Config Server" /D "config-server" mvn spring-boot:run
timeout /t 15

echo Starting Discovery Server...
start "Discovery Server" /D "discovery-server" mvn spring-boot:run
timeout /t 10

echo Starting API Gateway...
start "API Gateway" /D "api-gateway" mvn spring-boot:run

echo Starting Auth Service...
start "Auth Service" /D "auth-service" mvn spring-boot:run

echo Starting Catalog Service...
start "Catalog Service" /D "catalog-service" mvn spring-boot:run

echo Starting Booking Service...
start "Booking Service" /D "booking-service" mvn spring-boot:run

echo Starting Payment Service...
start "Payment Service" /D "payment-service" mvn spring-boot:run

echo All services startup initiated.
pound
