#!/bin/bash

# Deploy Services on EC2 Instance 2
# Auth, Catalog, Booking, Payment Services

set -e

# Configuration - UPDATE THESE VALUES
EC2_1_PRIVATE_IP="<EC2-1-PRIVATE-IP>"
RDS_ENDPOINT="<RDS-ENDPOINT>"
RDS_PASSWORD="<RDS-PASSWORD>"

echo "=========================================="
echo "Deploying Services on EC2 Instance 2"
echo "=========================================="

cd /home/ec2-user/revtickets/microservices

# Function to update and deploy service
deploy_service() {
    local service_name=$1
    local port=$2
    
    echo "Building $service_name..."
    cd $service_name
    
    # Update application.yml
    sed -i "s/<EC2-1-PRIVATE-IP>/$EC2_1_PRIVATE_IP/g" src/main/resources/application.yml
    sed -i "s/<RDS-ENDPOINT>/$RDS_ENDPOINT/g" src/main/resources/application.yml
    sed -i "s/<RDS-PASSWORD>/$RDS_PASSWORD/g" src/main/resources/application.yml
    
    # Build
    mvn clean package -DskipTests
    
    # Start service
    nohup java -jar target/$service_name-0.0.1-SNAPSHOT.jar > $service_name.log 2>&1 &
    echo "$service_name started on port $port"
    
    sleep 10
    cd ..
}

# Deploy Auth Service
deploy_service "auth-service" "8081"

# Deploy Catalog Service
deploy_service "catalog-service" "8082"

# Deploy Booking Service
deploy_service "booking-service" "8083"

# Deploy Payment Service
deploy_service "payment-service" "8084"

echo "=========================================="
echo "All services deployed!"
echo "Check logs: tail -f microservices/*/service.log"
echo "=========================================="

