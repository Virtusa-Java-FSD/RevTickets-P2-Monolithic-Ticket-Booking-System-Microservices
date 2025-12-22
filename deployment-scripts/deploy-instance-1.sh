#!/bin/bash

# Deploy Services on EC2 Instance 1
# Frontend, API Gateway, Config Server, Discovery Server

set -e

# Configuration - UPDATE THESE VALUES
EC2_2_PRIVATE_IP="<EC2-2-PRIVATE-IP>"
RDS_ENDPOINT="<RDS-ENDPOINT>"
RDS_PASSWORD="<RDS-PASSWORD>"

echo "=========================================="
echo "Deploying Services on EC2 Instance 1"
echo "=========================================="

cd /home/ec2-user/revtickets

# 1. Build Frontend
echo "Step 1: Building Frontend..."
cd RevTickets-P1-Monolithic-Ticket-Booking-System
npm install
npm run build
sudo cp -r dist/* /usr/share/nginx/html/
echo "Frontend deployed to Nginx"

# 2. Configure Nginx
echo "Step 2: Configuring Nginx..."
sudo tee /etc/nginx/conf.d/revtickets.conf <<EOF
server {
    listen 80;
    server_name _;
    root /usr/share/nginx/html;
    index index.html;

    location / {
        try_files \$uri \$uri/ /index.html;
    }

    location /api {
        proxy_pass http://localhost:8080;
        proxy_http_version 1.1;
        proxy_set_header Upgrade \$http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host \$host;
        proxy_cache_bypass \$http_upgrade;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
    }
}
EOF

sudo nginx -t
sudo systemctl restart nginx
echo "Nginx configured and restarted"

# 3. Build and Start Discovery Server
echo "Step 3: Building Discovery Server..."
cd ../microservices/discovery-server
mvn clean package -DskipTests
nohup java -jar target/discovery-server-0.0.1-SNAPSHOT.jar > eureka.log 2>&1 &
echo "Discovery Server started on port 8761"
sleep 15

# 4. Build and Start Config Server
echo "Step 4: Building Config Server..."
cd ../config-server
mvn clean package -DskipTests
nohup java -jar target/config-server-0.0.1-SNAPSHOT.jar > config.log 2>&1 &
echo "Config Server started on port 8888"
sleep 10

# 5. Build and Start API Gateway
echo "Step 5: Building API Gateway..."
cd ../api-gateway

# Update application.yml with EC2-2 IP
sed -i "s/<EC2-2-PRIVATE-IP>/$EC2_2_PRIVATE_IP/g" src/main/resources/application.yml

mvn clean package -DskipTests
nohup java -jar target/api-gateway-0.0.1-SNAPSHOT.jar > gateway.log 2>&1 &
echo "API Gateway started on port 8080"

echo "=========================================="
echo "Deployment completed!"
echo "Check services:"
echo "- Frontend: http://$(curl -s http://169.254.169.254/latest/meta-data/public-ipv4)"
echo "- Eureka: http://localhost:8761"
echo "- API Gateway: http://localhost:8080"
echo "=========================================="

