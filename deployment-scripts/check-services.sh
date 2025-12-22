#!/bin/bash

# Health Check Script

echo "=========================================="
echo "Service Health Check"
echo "=========================================="

# Get EC2 Instance 1 Public IP
EC2_1_IP=$(curl -s http://169.254.169.254/latest/meta-data/public-ipv4 2>/dev/null || echo "N/A")

echo ""
echo "Java Processes:"
ps aux | grep java | grep -v grep

echo ""
echo "Port Status:"
echo "Port 80 (Nginx): $(sudo netstat -tlnp | grep :80 | wc -l) listener(s)"
echo "Port 8080 (API Gateway): $(sudo netstat -tlnp | grep :8080 | wc -l) listener(s)"
echo "Port 8761 (Eureka): $(sudo netstat -tlnp | grep :8761 | wc -l) listener(s)"
echo "Port 8888 (Config): $(sudo netstat -tlnp | grep :8888 | wc -l) listener(s)"

echo ""
echo "Service URLs:"
echo "Frontend: http://$EC2_1_IP"
echo "Eureka Dashboard: http://$EC2_1_IP:8761"
echo "API Gateway: http://$EC2_1_IP:8080"

echo ""
echo "Testing Endpoints:"
echo "Testing API Gateway..."
curl -s http://localhost:8080/actuator/health || echo "API Gateway not responding"

echo ""
echo "Recent Logs (last 5 lines):"
echo "--- Eureka ---"
tail -n 5 microservices/discovery-server/eureka.log 2>/dev/null || echo "No log file"
echo "--- API Gateway ---"
tail -n 5 microservices/api-gateway/gateway.log 2>/dev/null || echo "No log file"

