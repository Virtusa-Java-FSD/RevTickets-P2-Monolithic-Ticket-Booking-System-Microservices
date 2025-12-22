#!/bin/bash

# EC2 Instance 1 Setup Script
# Frontend + Infrastructure Services (API Gateway, Config Server, Discovery Server)

set -e

echo "=========================================="
echo "EC2 Instance 1 Setup - Starting..."
echo "=========================================="

# Update system
echo "Step 1: Updating system..."
sudo yum update -y

# Install Java 17
echo "Step 2: Installing Java 17..."
sudo yum install java-17-amazon-corretto -y
java -version

# Install Node.js 18
echo "Step 3: Installing Node.js 18..."
curl -fsSL https://rpm.nodesource.com/setup_18.x | sudo bash -
sudo yum install -y nodejs
node --version
npm --version

# Install Nginx
echo "Step 4: Installing Nginx..."
sudo yum install nginx -y
sudo systemctl start nginx
sudo systemctl enable nginx

# Install Git
echo "Step 5: Installing Git..."
sudo yum install git -y

# Install Maven
echo "Step 6: Installing Maven..."
sudo yum install maven -y
mvn --version

# Create application directory
echo "Step 7: Creating application directory..."
mkdir -p /home/ec2-user/revtickets
cd /home/ec2-user/revtickets

echo "=========================================="
echo "Setup completed!"
echo "Next steps:"
echo "1. Clone your repository: git clone <your-repo-url>"
echo "2. Run: ./deploy-instance-1.sh"
echo "=========================================="

