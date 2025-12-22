#!/bin/bash

# Start all services on EC2 Instance 1

cd /home/ec2-user/revtickets/microservices

echo "Starting Discovery Server..."
cd discovery-server
nohup java -jar target/discovery-server-0.0.1-SNAPSHOT.jar > eureka.log 2>&1 &
sleep 10

echo "Starting Config Server..."
cd ../config-server
nohup java -jar target/config-server-0.0.1-SNAPSHOT.jar > config.log 2>&1 &
sleep 5

echo "Starting API Gateway..."
cd ../api-gateway
nohup java -jar target/api-gateway-0.0.1-SNAPSHOT.jar > gateway.log 2>&1 &

echo "All services started!"
echo "Check status: ps aux | grep java"

