#!/bin/bash

# Start all services on EC2 Instance 2

cd /home/ec2-user/revtickets/microservices

echo "Starting Auth Service..."
cd auth-service
nohup java -jar target/auth-service-0.0.1-SNAPSHOT.jar > auth.log 2>&1 &
sleep 5

echo "Starting Catalog Service..."
cd ../catalog-service
nohup java -jar target/catalog-service-0.0.1-SNAPSHOT.jar > catalog.log 2>&1 &
sleep 5

echo "Starting Booking Service..."
cd ../booking-service
nohup java -jar target/booking-service-0.0.1-SNAPSHOT.jar > booking.log 2>&1 &
sleep 5

echo "Starting Payment Service..."
cd ../payment-service
nohup java -jar target/payment-service-0.0.1-SNAPSHOT.jar > payment.log 2>&1 &

echo "All services started!"
echo "Check status: ps aux | grep java"

